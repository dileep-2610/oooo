package onoark.javaagent.bootstrap;

import java.io.*;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import onoark.javaagent.OnoArkAgent;

public class AgentJar {

	private static volatile File agentJarCache;

	public static synchronized File get() throws URISyntaxException {
		if (agentJarCache != null) {
			return agentJarCache;
		}

		ClassLoader cl = OnoArkAgent.class.getClassLoader();
		if (cl == null) {
			cl = ClassLoader.getSystemClassLoader();
		}

		String classPath = OnoArkAgent.class.getName().replace('.', '/') + ".class";

		URL url = cl.getResource(classPath);
		if (url == null) {
			throw new IllegalStateException("Could not find OnoAgent class resource");
		}

		switch (url.getProtocol()) {
		case "jar":
			return agentJarCache = handleJarProtocol(url);
		case "file":
			return agentJarCache = handleFileProtocol(url);
		default:
			throw new IllegalStateException("Unsupported protocol for agent location: " + url.getProtocol());
		}
	}

	private static File handleJarProtocol(URL url) {
		try {
			JarURLConnection conn = (JarURLConnection) url.openConnection();
			URL jarUrl = conn.getJarFileURL();

			if (!jarUrl.getPath().contains("!/")) {
				File jar = new File(jarUrl.toURI());
				if (!jar.isFile()) {
					throw new IllegalStateException("Agent JAR is not a file: " + jar);
				}
				return jar;
			}

			return extractNestedJar(jarUrl);

		} catch (Exception e) {
			throw new IllegalStateException("Invalid JAR URL: " + url, e);
		}
	}

	private static File handleFileProtocol(URL url) throws URISyntaxException {

		File file = new File(url.toURI());
		if (!file.isFile()) {
			throw new IllegalStateException("Agent file does not exist: " + file);
		}
		return file;
	}

	public static File extractNestedJar(URL resourceUrl) throws IOException, URISyntaxException {

		String spec = resourceUrl.toURI().getSchemeSpecificPart();
		int sep = spec.indexOf("!/");
		if (sep < 0) {
			sep = spec.indexOf("/!");
		}
		if (sep < 0) {
			throw new IllegalArgumentException("Not a nested JAR path: " + spec);
		}

		String outerJar = spec.substring(0, sep);
		if (outerJar.startsWith("file:")) {
			outerJar = outerJar.substring(5);
		}

		String nestedJar = spec.substring(sep + 2);
		return extractNestedJar(outerJar, nestedJar);
	}

	public static File extractNestedJar(String outerJarPath, String nestedJarPath) throws IOException {

		try (JarFile outerJar = new JarFile(outerJarPath)) {

			JarEntry entry = outerJar.getJarEntry(nestedJarPath);
			if (entry == null) {
				throw new IOException("Nested JAR not found: " + nestedJarPath);
			}

			File tempJar = Files.createTempFile("nested-agent-", ".jar").toFile();
			tempJar.deleteOnExit();

			try (InputStream in = outerJar.getInputStream(entry);
					OutputStream out = new BufferedOutputStream(new FileOutputStream(tempJar))) {

				byte[] buffer = new byte[8192];
				int read;
				while ((read = in.read(buffer)) != -1) {
					out.write(buffer, 0, read);
				}
			}

			return tempJar;
		}
	}
}
