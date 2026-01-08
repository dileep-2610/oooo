package onoark.javaagent;

import java.io.File;
import java.io.IOException;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.jar.JarFile;

import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import net.bytebuddy.agent.ByteBuddyAgent;
import onoark.javaagent.bootstarp.helpers.SamplingHelper;
import onoark.javaagent.bootstarp.util.UnmockedContext;
import onoark.javaagent.bootstrao.util.CommonMethods;
import onoark.javaagent.bootstrao.util.OAFileVisitor;
import onoark.javaagent.bootstrao.util.StringConstantsUtils;
import onoark.javaagent.bootstrap.AgentClassLoaderWrapper;
import onoark.javaagent.bootstrap.AgentInitializer;
import onoark.javaagent.bootstrap.AgentJar;
import onoark.javaagent.bootstrap.GitInfo;
import onoark.javaagent.bootstrap.OALogger;
import onoark.javaagent.bootstrap.ProbeUpdationListener;

public class OnoArkAgent {

	static File javaagentFile;
	private static boolean agentStarted = false;
	private static final OALogger logger = OALogger.getLogger("oa-agent");
	public static final String JACOCO_AGENT_RT_CLASS_NAME = "org.jacoco.agent.rt.RT";

	public static void start(String serviceId, String serviceName, String apiKey, String exporterUrl,
			Class<?> applicationClass) {
		System.setProperty(StringConstantsUtils.appBootTimeInMs, String.valueOf(System.currentTimeMillis()));
		if (serviceId != null && !serviceId.isEmpty() && serviceName != null && !serviceName.isEmpty() && apiKey != null
				&& !apiKey.isEmpty() && exporterUrl != null && !exporterUrl.isEmpty() && applicationClass != null) {
			String commit_hash = GitInfo.getOrFallback("OA_COMMIT_ID", "git rev-parse HEAD");
			if (commit_hash.toLowerCase().contains("unknown")) {
				throw new IllegalArgumentException(
						"Invalid commitId. Please provide the current commitId as OA_COMMIT_ID env var or have git available to automatically fetch it.");
			} else {
				System.setProperty("commit_hash", commit_hash);
				String branch = GitInfo.getOrFallback("OA_BRANCH_NAME", "git rev-parse --abbrev-ref HEAD");
				System.setProperty("branch", branch);

				try {
					UUID.fromString(serviceId);
				} catch (IllegalArgumentException var10) {
					throw new IllegalArgumentException("Invalid serviceId. Please provide a valid UUID.");
				}

				String agentArgs = serviceId + "," + serviceName + "," + apiKey + "," + exporterUrl + ","
						+ applicationClass.getName();
				if (!agentStarted) {
					agentStarted = true;
					SamplingHelper.addDefaultHttpConfig();
					Instrumentation inst = ByteBuddyAgent.install();

					try {
						if (StringConstantsUtils.MODE == null || !StringConstantsUtils.MODE.equals("RECORD")
								&& !StringConstantsUtils.MODE.equals("REPLAY")
								&& !StringConstantsUtils.IS_INSTRUMENTATION_TESTING_ENABLED) {
							logger.print("Ono Agent is disabled");
							return;
						}

						logger.print("Starting Ono java agent");
						logger.print("Ono Agent SDK Version: 0.0.1");
						javaagentFile = installBootstrapJar(inst);
						overwriteApplicationProperties();
						AgentInitializer.initialize(inst, javaagentFile, agentArgs);
					} catch (Throwable var11) {
						var11.printStackTrace();
					}

					addProbeUpdationListener();
				}
			}
		} else {
			throw new IllegalArgumentException(
					"Invalid ono agent arguments. Please provide serviceId, serviceName, apiKey, exporterUrl and applicationClass.");
		}
	}

	private static synchronized File installBootstrapJar(Instrumentation inst) throws IOException, URISyntaxException {
		File javaagentFile = AgentJar.get();
		JarFile agentJar = new JarFile(javaagentFile, false);
		inst.appendToBootstrapClassLoaderSearch(agentJar);
		return javaagentFile;
	}

	private static void overwriteApplicationProperties() {
		if (StringConstantsUtils.MODE.equals("REPLAY")) {
			System.setProperty("spring.flyway.enabled", "false");
		}

		if (!"true".equalsIgnoreCase(System.getProperty("oa_jpa_instrumentation"))
				&& !"true".equalsIgnoreCase(System.getenv("oa_jpa_instrumentation"))) {
			System.setProperty("oa_jpa_instrumentation", "false");
		}

	}

	private static void addProbeUpdationListener() {
		String shouldCaptureCoverage = System.getenv("SHOULD_CAPTURE_COVERAGE");
		if (shouldCaptureCoverage == null || !shouldCaptureCoverage.equalsIgnoreCase("no")) {
			String jacocoPackageName = findActiveJacocoAgentPackageName();
			if (jacocoPackageName == null) {
				System.out.println(
						"[WARNING] Couldn't find an active JaCoCo agent, code coverage features are not working");
			} else {
				String classFilesLocationsEnvVar = System.getenv("CLASS_FILES_LOCATIONS");
				if (classFilesLocationsEnvVar == null) {
					throw new RuntimeException(
							"Class files locations not set. To use code coverage features, set environment variable CLASS_FILES_LOCATIONS\nExample: CLASS_FILES_LOCATIONS=service1/target/classes:service2/target/classes\nThe locations need to be relative to your repository's root");
				} else {
					String sourceFilesLocationsEnvVar = System.getenv("SOURCE_FILES_LOCATIONS");
					if (sourceFilesLocationsEnvVar == null) {
						throw new RuntimeException(
								"Source files locations not set. To use code coverage features, set environment variable SOURCE_FILES_LOCATIONS\nExample: SOURCE_FILES_LOCATIONS=service1/src/main/java:service2/src/main/java\nThe locations need to be relative to your repository's root");
					} else {
						generateFilesToFilePathsMap(sourceFilesLocationsEnvVar);
						String className = jacocoPackageName + ".core.data.ProbeUpdationEventEmitter";
						String listenerInterfaceName = jacocoPackageName + ".core.data.ProbeUpdateListener";
						String methodName = "addListener";

						try {
							Class<?> springConstantsUtilsClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(),
									"onoark.javaagent.bootstrao.util.StringConstantsUtils");
							Field isJacocoEnabledField = springConstantsUtilsClass
									.getDeclaredField("IS_JACOCO_ENABLED");
							Field classFilesLocationsField = springConstantsUtilsClass
									.getDeclaredField("CLASS_FILES_LOCATIONS");
							Class<?> probeUpdationEventEmitterClass = Class.forName(className);
							Class<?> listenerInterfaceClass = Class.forName(listenerInterfaceName);
							Class<?>[] parameterTypes = new Class[] { listenerInterfaceClass };
							Method addListenerMethod = probeUpdationEventEmitterClass.getMethod(methodName,
									parameterTypes);
							InvocationHandler handler = (proxy, method, args) -> {
								if (method.getName().equals("listener") && args != null && args.length == 4
										&& args[0] instanceof Long && args[1] instanceof Integer
										&& args[2] instanceof String && args[3] instanceof boolean[]) {
									Object[] staticMethodArgs = new Object[] { (Long) args[0], (Integer) args[1],
											args[2], args[3] };
									ProbeUpdationListener.listener((Long) staticMethodArgs[0],
											(Integer) staticMethodArgs[1], (String) staticMethodArgs[2],
											(boolean[]) staticMethodArgs[3]);
									return null;
								} else if (method.getDeclaringClass().equals(Object.class)) {
									if ("toString".equals(method.getName())) {
										String var10000 = listenerInterfaceClass.getSimpleName();
										return "DynamicProxyFor" + var10000 + "@" + System.identityHashCode(proxy);
									} else {
										return null;
									}
								} else {
									System.err.println(
											"Warning: Unexpected method called on JaCoCo ProbeUpdateListener proxy: "
													+ method.getName());
									return null;
								}
							};
							Object dynamicProxyListenerInstance = Proxy.newProxyInstance(
									listenerInterfaceClass.getClassLoader(), new Class[] { listenerInterfaceClass },
									handler);
							Object[] methodArgs = new Object[] { dynamicProxyListenerInstance };
							addListenerMethod.invoke((Object) null, methodArgs);
							isJacocoEnabledField.set((Object) null, true);
							classFilesLocationsField.set((Object) null, classFilesLocationsEnvVar);
						} catch (ClassNotFoundException var17) {
							System.err.println(
									"The app has not been started with jacoco, coverage data will not be collected");
						} catch (NoSuchMethodException var18) {
							System.err.println("Could not find the method '" + methodName + "' in class " + className);
							var18.printStackTrace();
						} catch (Exception var19) {
							var19.printStackTrace();
						}

					}
				}
			}
		}
	}

	private static String findActiveJacocoAgentPackageName() {
		try {
			Class<?> rtClass = Class.forName("org.jacoco.agent.rt.RT");
			Method getAgentMethod = rtClass.getMethod("getAgent");
			Object agentInstance = getAgentMethod.invoke((Object) null);
			return agentInstance != null ? agentInstance.getClass().getPackage().getName() : null;
		} catch (Exception var3) {
			return null;
		}
	}

	private static void generateFilesToFilePathsMap(String sourceFilesLocationsEnvVar) {

		if (sourceFilesLocationsEnvVar == null || sourceFilesLocationsEnvVar.isBlank()) {
			throw new IllegalArgumentException("SOURCE_FILES_LOCATIONS cannot be null or empty");
		}

		String gitProjectRoot = CommonMethods.getGitProjectRoot();
		String[] sourceLocations = sourceFilesLocationsEnvVar.split(":");

		try {
			for (String sourceLocation : sourceLocations) {

				if (sourceLocation == null || sourceLocation.isBlank()) {
					continue;
				}

				Path sourceDir = Paths.get(gitProjectRoot, sourceLocation.trim());

				if (!Files.isDirectory(sourceDir)) {
					throw new RuntimeException(
							"Error: Provided path is not a directory: " + sourceDir.toAbsolutePath());
				}

				Files.walkFileTree(sourceDir, new OAFileVisitor());
			}
		} catch (IOException e) {
			throw new RuntimeException("Error: Unable to generate files-to-paths map", e);
		}
	}

	public static Object executeUnmocked(Callable<?> callable) {
		Context unmockedContext = UnmockedContext.createUnmockedContext();
		Scope scope = unmockedContext.makeCurrent();
		try {
			Object obj = callable.call();
			if (scope != null) {
				scope.close();
			}
			return obj;
		} catch (Throwable throwable) {
			try {
				if (scope != null) {
					try {
						scope.close();
					} catch (Throwable throwable2) {
						throwable.addSuppressed(throwable2);
					}
				}
				throw throwable;
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
	}

}
