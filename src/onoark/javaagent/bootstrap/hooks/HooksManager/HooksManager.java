package onoark.javaagent.bootstrap.hooks.HooksManager;

import java.lang.reflect.Method;

import onoark.javaagent.bootstrap.AgentClassLoader;
import onoark.javaagent.bootstrap.hooks.httpDto.HookHttpRequestData;
import onoark.javaagent.bootstrap.hooks.httpDto.HttpRequestHooks;
import onoark.javaagent.bootstrap.hooks.httpDto.HttpResponseHooks;

public class HooksManager {
	private static HttpRequestHooks httpReqHook;
	private static HttpResponseHooks httpRespHook;

	public static HttpRequestHooks getHttpReqHook() {
		return httpReqHook;
	}

	public static void setHttpReqHook(HttpRequestHooks httpReqHook) {
		HooksManager.httpReqHook = httpReqHook;
	}

	public static HttpResponseHooks getHttpRespHook() {
		return httpRespHook;
	}

	public static void setHttpRespHook(HttpResponseHooks httpRespHook) {
		HooksManager.httpRespHook = httpRespHook;
	}

	public static boolean isHttpReplayRequestHookRegistered() throws ClassNotFoundException {
		if (httpReqHook == null) {
			return false;
		}
		try {
			Method method = httpReqHook.getClass().getMethod("beforeReplay", HookHttpRequestData.class);
			Class<?> appHttpHooks = AgentClassLoader
					.loadApplicationClass("hypertest.javaagent.bootstrap.hooks.HttpRequestHooks");
			return !method.getDeclaringClass().equals(appHttpHooks);
		} catch (NoSuchMethodException e) {
			return false;
		}
	}

	public static void setHttpRequestHook(HttpRequestHooks httpRequestHooks) {
		if (HooksManager.isSystemUp()) {
			throw new IllegalStateException("Hooks can only be used with before system up");
		}
		AgentClassLoader.providedOrHiddenClasses.add(httpRequestHooks.getClass().getInterfaces()[0].getName());
		httpReqHook = httpRequestHooks;
	}

	public static void setHttpResponseHook(HttpResponseHooks httpResponseHooks) {
		if (HooksManager.isSystemUp()) {
			throw new IllegalStateException("Hooks can only be used with before system up");
		}
		AgentClassLoader.providedOrHiddenClasses.add(httpResponseHooks.getClass().getInterfaces()[0].getName());
		httpRespHook = httpResponseHooks;
	}

	private static boolean isSystemUp() {
		if (System.getProperty("APP_STATUS") == null) {
			return false;
		}
		return System.getProperty("APP_STATUS").equals("UP");
	}
}
