package onoark.javaagent.instrumentation.internal.executors.helper;

import io.opentelemetry.context.Context;
import onoark.javaagent.bootstrap.config.InstrumentedTaskClasses;
import onoark.javaagent.instrumentation.internal.executors.helper.PropagatedContext;
import onoark.javaagent.instrumentation.internal.executors.helper.TaskContextMapping;

public final class ExecutorAdviceHelper {
	public static <T> PropagatedContext attachContextToTask(Context context, Object task) {
		PropagatedContext propagatedContext = TaskContextMapping.getOrCreateContext(task);
		propagatedContext.setContext(context);
		return propagatedContext;
	}

	public static boolean shouldPropagateContext(Context context, Object task) {
		if (task == null) {
			return false;
		}
		if (context == Context.root()) {
			return false;
		}
		return InstrumentedTaskClasses.canInstrumentTaskClass(task.getClass());
	}

	public static void cleanUpAfterSubmit(PropagatedContext propagatedContext, Throwable throwable) {
		if (propagatedContext != null && throwable != null) {
			propagatedContext.clear();
		}
	}
}
