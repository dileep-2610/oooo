package onoark.javaagent.bootstrap.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

import onoark.javaagent.bootstarp.annotation.OAComponentScan;
import onoark.javaagent.bootstrao.util.StringConstantsUtils;
import onoark.javaagent.bootstrap.AgentClassLoader;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.bootstrap.config.AppConfig;

public class AppConfig {
	private static String serviceId;
	private static String serviceName;
	private static String apiKey;
	private static String oaCliServerHost;
	private static int oaCliServerPort;
	private static String port;
	public static String exporterUrl;
	public static String applicationClass;
	public static ArrayList<String> applicationPackagesToScan;

	public static void parseCommandLineArgs(String[] args) {
		if (args.length < 5) {
			SdkLogger.err(
					"Invalid arguments. Usage: <serviceId>,<serviceName>,<apiKey>,<exporterUrl>,<applicationClass>");
			System.exit(1);
		}
		serviceId = args[0];
		serviceName = args[1];
		apiKey = args[2];
		exporterUrl = args[3];
		applicationClass = args[4];
		AppConfig.setApplicationPackagesToScan();
	}

	public static void setApplicationPackagesToScan() {
		Class<?> applicationClazz;
		applicationPackagesToScan = new ArrayList();
		try {
			AgentClassLoader.applicationClassLoader = Thread.currentThread().getContextClassLoader();
			applicationClazz = AgentClassLoader.loadApplicationClass(applicationClass);
		} catch (ClassNotFoundException ex) {
			SdkLogger.err("Application class not found. Please provide a valid application class.");
			throw new RuntimeException(ex);
		}
		applicationPackagesToScan.add(applicationClazz.getPackageName());
		if (applicationClazz.isAnnotationPresent(OAComponentScan.class)) {
			OAComponentScan htPackageScan = applicationClazz.getAnnotation(OAComponentScan.class);
			applicationPackagesToScan.addAll(Arrays.asList(htPackageScan.basePackages()));
		}
	}

	public static String getServiceId() {
		return serviceId;
	}

	public static String getApiKey() {
		return apiKey;
	}

	public static String getOaCliServerHost() {
		return oaCliServerHost;
	}

	public static int getOaCliServerPort() {
		return oaCliServerPort;
	}

	public static String getExporterUrl() {
		return exporterUrl;
	}

	public static String getApplicationClass() {
		return applicationClass;
	}

	public static ArrayList<String> getApplicationPackagesToScan() {
		return applicationPackagesToScan;
	}

	public static void getCliServerHostAndPort() {
		Map<String, String> env = System.getenv();
		if (StringConstantsUtils.IS_INSTRUMENTATION_TESTING_ENABLED) {
			oaCliServerHost = env.get("OA_MOCK_CLI_SERVER_HOST");
			port = env.get("OA_MOCK_CLI_SERVER_PORT");
		} else {
			oaCliServerHost = env.get("OA_CLI_SERVER_HOST");
			port = env.get("OA_CLI_SERVER_PORT");
		}
		if (oaCliServerHost == null) {
			SdkLogger.err("Please set env var OA_CLI_SERVER_HOST(don't include protocol)");
			System.exit(1);
		}
		if (port == null) {
			SdkLogger.err("Please set env var OA_CLI_SERVER_PORT");
			System.exit(1);
		}
		try {
			oaCliServerPort = Integer.parseInt(port);
		} catch (NumberFormatException e) {
			SdkLogger.err("Please set a valid port number for env var OA_CLI_SERVER_PORT.");
			System.exit(1);
		}
	}

	public static String getServiceName() {
		return serviceName;
	}

	public static void setServiceName(String serviceName) {
		AppConfig.serviceName = serviceName;
	}
}
