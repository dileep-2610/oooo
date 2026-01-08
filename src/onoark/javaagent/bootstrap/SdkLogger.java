package onoark.javaagent.bootstrap;

import onoark.javaagent.bootstrao.util.StringConstantsUtils;

public class SdkLogger {
	public static void info(String message) {
		System.out.println("OA_INFO: " + message);
		System.out.flush();
	}

	public static void err(String message) {
		if (StringConstantsUtils.debugMode()) {
			System.err.println("OA_ERROR: " + message);
			System.out.flush();
		}
	}

	public static void debug(String message) {
		if (StringConstantsUtils.debugMode()) {
			System.out.println("OA_DEBUG: " + message);
			System.out.flush();
		}
	}

	public static void warn(String message) {
		System.out.println("OA_WARN: " + message);
		System.out.flush();
	}
}
