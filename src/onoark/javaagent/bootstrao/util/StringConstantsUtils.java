package onoark.javaagent.bootstrao.util;

import io.opentelemetry.context.ContextKey;
import net.bytebuddy.description.type.TypeDefinition;

public class StringConstantsUtils {

	public static final String OA_MODE = "OA_MODE";
	public static final String RECORD = "RECORD";
	public static final ContextKey<String> OA_DO_NOT_MOCK = ContextKey.named("OA_DO_NOT_MOCK");
	public static final String DISABLED = "DISABLED";
	public static final String REPLAY = "REPLAY";
	public static final String sdkVersion = "0.0.1";
	public static final String packageLibVersion = "0.0.1";
	public static final String inputValueHashWithoutLangType = "inputValueHashWithoutLangType";
	public static final String outputValueHashWithoutLangType = "outputValueHashWithoutLangType";
	public static final String logMsg1 = "Method";
	public static final String logMsg2 = "not supported yet.";
	public static final String APP_STATUS = "APP_STATUS";
	public static final String UP_STATUS = "UP";
	public static final String JDBC_DELIMITER = " <->";
	public static final String OA_INSTRUMENTATION_TESTING_MODE = System.getenv("OA_INSTRUMENTATION_TESTING_MODE");
	public static final String AMQP_REPLAY_TIMEOUT_IN_MS = System.getenv("AMQP_REPLAY_TIMEOUT_IN_MS");
	public static final String TOMCAT_OLD_INSTRUMENTATION = System.getenv("TOMCAT_OLD_INSTRUMENTATION");
	public static final String DEBUG_MODE = System.getenv("DEBUG");
	public static final boolean IS_INSTRUMENTATION_TESTING_ENABLED;
	public static final String ONO_SAMPLING_MODE_HEADER = "ono-sampling-mode";
	public static final String REQUEST_IDENTIFIER_DELIMITER = "_::_";
	public static final String OA_SDK_PLATFORM_HEADER = "oa-sdk-platform-header";
	public static final String OA_SDK_PLATFORM = "Java";
	public static final String SHOULD_CAPTURE_COVERAGE = "SHOULD_CAPTURE_COVERAGE";
	public static String MODE;
	public static String appStatus;
	public static String PARENT_REQUEST_HEADER;
	public static boolean IS_JACOCO_ENABLED;
	public static String CLASS_FILES_LOCATIONS;
	public static String appBootTimeInMs;

	public static String safeTypeDefinitionName(TypeDefinition td) {
		try {
			return td.getTypeName();
		} catch (IllegalStateException var3) {
			String message = var3.getMessage();
			return message.startsWith("Cannot resolve type description for ")
					? message.replace("Cannot resolve type description for ", "")
					: "?";
		}
	}

	public static void markAppAsReady() {
		appStatus = "UP";
	}

	public static String getAppStatus() {
		return appStatus;
	}

	public static boolean debugMode() {
		if (DEBUG_MODE == null) {
			return false;
		} else {
			return DEBUG_MODE.equals("oa-sdk") || DEBUG_MODE.equals("oa*");
		}
	}

	static {
		IS_INSTRUMENTATION_TESTING_ENABLED = "ENABLED".equals(OA_INSTRUMENTATION_TESTING_MODE);
		MODE = System.getenv("OA_MODE");
		PARENT_REQUEST_HEADER = "onoark-parent-req-id";
		IS_JACOCO_ENABLED = false;
		CLASS_FILES_LOCATIONS = null;
		appBootTimeInMs = "appBootTimeInMs";
	}

}
