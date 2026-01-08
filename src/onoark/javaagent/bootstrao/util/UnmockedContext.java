package onoark.javaagent.bootstrao.util;

import io.opentelemetry.context.Context;

public class UnmockedContext {
	public static Context createUnmockedContext() {
		return Context.current().with(StringConstantsUtils.OA_DO_NOT_MOCK, "yes");
	}

	public static boolean isUnmockedContext() {
		return "yes".equals(Context.current().get(StringConstantsUtils.OA_DO_NOT_MOCK));
	}
}
