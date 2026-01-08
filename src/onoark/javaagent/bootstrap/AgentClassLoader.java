package onoark.javaagent.bootstrap;

import java.io.*;
import java.lang.reflect.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.CodeSource;
import java.security.cert.Certificate;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

import onoark.javaagent.bootstarp.helpers.SamplingHelper;
import onoark.javaagent.requests.BlockRequestsHelper;
import onoark.javaagent.requests.DatabaseMetaDataDto;
import onoark.javaagent.requests.HttpBlockRequestsConfig;

public class AgentClassLoader extends URLClassLoader {

	private static final String META_INF = "META-INF/";
	private static final String META_INF_VERSIONS = "META-INF/versions/";
	private static final int MIN_MULTI_RELEASE_JAR_JAVA_VERSION = 9;
	private static final int JAVA_VERSION = getJavaVersion();
	private static final boolean MULTI_RELEASE_JAR_ENABLE = JAVA_VERSION >= 9;

	public static final List<String> providedOrHiddenClasses = Collections
			.unmodifiableList(Arrays.asList("jakarta.servlet.", "javax.servlet.", "com.rabbitmq", "org.apache",
					"org.springframework", "redis.clients", "okhttp3", "okio", "com.github.luben", "org.lz4",
					"org.xerial.snappy", "org.redisson", "io.netty.buffer.ByteBuf", "io.lettuce", "reactor.",
					"io.netty", "org.reactivestreams", "com.aerospike", OnoArkAgentConfig.class.getName(),
					OnoArkAgentConfig.DriverName.class.getName(), DatabaseMetaDataDto.class.getName(),
					BlockRequestsHelper.class.getName(), HttpBlockRequestsConfig.class.getName(),
					SamplingHelper.class.getName(), OnoArkAgentBuilder.class.getName()));

	public static volatile ClassLoader applicationClassLoader;
	private static volatile AgentClassLoader instance;

	private final JarFile jarFile;
	private final CodeSource codeSource;
	private final Manifest manifest;

	public AgentClassLoader(File javaagentFile) {
		this(javaagentFile, false);
	}

	private AgentClassLoader(File javaagentFile, boolean isSecurityManagerSupportEnabled) {
		super(new URL[0], getParentClassLoader());

		if (javaagentFile == null) {
			throw new IllegalArgumentException("Agent jar location should be set");
		}

		try {
			this.jarFile = new JarFile(javaagentFile, false);
			this.codeSource = new CodeSource(javaagentFile.toURI().toURL(), (Certificate[]) null);
			this.manifest = jarFile.getManifest();
		} catch (IOException e) {
			throw new IllegalStateException("Unable to open agent jar", e);
		}
	}

	public static synchronized AgentClassLoader getInstance(File javaagentFile, boolean isSecurityManagerSupportEnabled)
			throws IOException {

		if (instance == null) {
			instance = new AgentClassLoader(javaagentFile, isSecurityManagerSupportEnabled);
		}
		return instance;
	}

	private static ClassLoader getParentClassLoader() {
		return JAVA_VERSION > 8 ? new PlatformDelegatingClassLoader() : null;
	}

	private static int getJavaVersion() {
		String v = System.getProperty("java.specification.version");
		return "1.8".equals(v) ? 8 : Integer.parseInt(v);
	}

	private static String getPackageName(String className) {
		int idx = className.lastIndexOf('.');
		return idx < 0 ? null : className.substring(0, idx);
	}

	public static Class<?> loadApplicationClass(String name) throws ClassNotFoundException {

		try {
			return ClassLoader.getSystemClassLoader().loadClass(name);
		} catch (ClassNotFoundException e) {
			if (applicationClassLoader == null) {
				applicationClassLoader = Thread.currentThread().getContextClassLoader();
			}
			return applicationClassLoader.loadClass(name);
		}
	}

	@Override
	protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {

		if ("io.grpc.override.ContextStorageOverride".equals(name)) {
			throw new ClassNotFoundException(name);
		}

		synchronized (getClassLoadingLock(name)) {

			Class<?> clazz = findLoadedClass(name);
			if (clazz == null && shouldDelegateToApplication(name)) {
				try {
					clazz = loadApplicationClass(name);
				} catch (ClassNotFoundException ignored) {
				}
			}

			if (clazz == null) {
				clazz = findAgentClass(name);
			}

			if (clazz == null) {
				clazz = super.loadClass(name, false);
			}

			if (resolve) {
				resolveClass(clazz);
			}

			return clazz;
		}
	}

	private boolean shouldDelegateToApplication(String name) {
		for (String prefix : providedOrHiddenClasses) {
			if (name.startsWith(prefix)) {
				return true;
			}
		}
		return false;
	}

	private Class<?> findAgentClass(String name) throws ClassNotFoundException {

		if (name.startsWith("[L")) {
			String element = name.endsWith(";") ? name.substring(2, name.length() - 1) : name.substring(2);
			Class<?> elementClass = loadClass(element);
			return Array.newInstance(elementClass, 0).getClass();
		}

		JarEntry entry = findJarEntry(name.replace('.', '/') + ".class");
		if (entry == null) {
			return null;
		}

		byte[] bytes = null;
		try {
			bytes = getJarEntryBytes(entry);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		definePackageIfNeeded(name);
		return defineClass(name, bytes, 0, bytes.length, codeSource);
	}

	private byte[] getJarEntryBytes(JarEntry entry) throws IOException {

		try (InputStream in = jarFile.getInputStream(entry); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			byte[] buffer = new byte[8192];
			int read;
			while ((read = in.read(buffer)) != -1) {
				out.write(buffer, 0, read);
			}
			return out.toByteArray();
		}
	}

	private void definePackageIfNeeded(String className) {
		String pkg = getPackageName(className);
		if (pkg == null || getPackage(pkg) != null) {
			return;
		}

		try {
			definePackage(pkg, manifest, codeSource.getLocation());
		} catch (IllegalArgumentException e) {
			if (getPackage(pkg) == null) {
				throw new IllegalStateException("Failed to define package", e);
			}
		}
	}

	private JarEntry findJarEntry(String name) {

		JarEntry entry = jarFile.getJarEntry(name);
		if (!MULTI_RELEASE_JAR_ENABLE || entry != null) {
			return entry;
		}

		for (int v = JAVA_VERSION; v >= MIN_MULTI_RELEASE_JAR_JAVA_VERSION; v--) {
			JarEntry versioned = jarFile.getJarEntry(META_INF_VERSIONS + v + "/" + name);
			if (versioned != null) {
				return versioned;
			}
		}

		return null;
	}

	protected String getClassSuffix() {
		return "data";
	}

	static {
		ClassLoader.registerAsParallelCapable();
	}

	private static class PlatformDelegatingClassLoader extends ClassLoader {

		private final ClassLoader platformClassLoader = getPlatformLoader();

		PlatformDelegatingClassLoader() {
			super(null);
		}

		private static ClassLoader getPlatformLoader() {
			try {
				Method m = ClassLoader.class.getDeclaredMethod("getPlatformClassLoader");
				return (ClassLoader) m.invoke(null);
			} catch (Exception e) {
				throw new IllegalStateException(e);
			}
		}

		@Override
		protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {

			if (name.startsWith("com.sun.net.httpserver.") || name.startsWith("java.sql.")
					|| name.startsWith("java.net.http.") || name.startsWith("javax.sql")) {
				return platformClassLoader.loadClass(name);
			}

			return Class.forName(name, false, null);
		}

		static {
			registerAsParallelCapable();
		}
	}
}
