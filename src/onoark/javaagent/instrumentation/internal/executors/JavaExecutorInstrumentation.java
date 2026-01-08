package onoark.javaagent.instrumentation.internal.executors;

import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.Future;

import io.opentelemetry.context.Context;
import onoark.javaagent.bootstrap.Java8BytecodeBridge;
import onoark.javaagent.instrumentation.internal.executors.bootstrap.CallableCollectionInterceptorWrapper;
import onoark.javaagent.instrumentation.internal.executors.bootstrap.CallableSubmitInterceptorWrapper;
import onoark.javaagent.instrumentation.internal.executors.bootstrap.ForkJoinTaskInterceptorWrapper;
import onoark.javaagent.instrumentation.internal.executors.bootstrap.RunnableSubmitInterceptorWrapper;
import onoark.javaagent.instrumentation.internal.executors.helper.ExecutorAdviceHelper;
import onoark.javaagent.instrumentation.internal.executors.helper.ExecutorMatchers;
import onoark.javaagent.instrumentation.internal.executors.helper.PropagatedContext;
import onoark.javaagent.instrumentation.internal.executors.helper.TaskContextMapping;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
import onoark.javaagent.tooling.instrumentation.TypeTransformer;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;

public class JavaExecutorInstrumentation implements TypeInstrumentation {
	@Override
	public ElementMatcher<TypeDescription> typeMatcher() {
		return ExecutorMatchers.executorNameMatcher().and(ExecutorMatchers.isExecutor());
	}

	@Override
	public void transform(TypeTransformer transformer) {
		transformer.applyAdviceToMethod(ElementMatchers.named("addTask")
				.and(ElementMatchers.takesArgument(0, ElementMatchers.named("java.lang.Runnable")))
				.and(ElementMatchers.takesArguments(1)), RunnableSubmitInterceptorWrapper.class.getName());
		transformer.applyAdviceToMethod(ElementMatchers.named("execute")
				.and(ElementMatchers.takesArgument(0, ElementMatchers.named("java.lang.Runnable")))
				.and(ElementMatchers.takesArguments(1)), RunnableSubmitInterceptorWrapper.class.getName());
		transformer
				.applyAdviceToMethod(
						ElementMatchers.named("execute")
								.and(ElementMatchers.takesArgument(0,
										ElementMatchers.named("java.util.concurrent.ForkJoinTask"))),
						ForkJoinTaskInterceptorWrapper.class.getName());
		transformer.applyAdviceToMethod(
				ElementMatchers.named("submit")
						.and(ElementMatchers.takesArgument(0, ElementMatchers.named("java.util.concurrent.Callable")))
						.and(ElementMatchers.returns(
								ElementMatchers.hasSuperType(ElementMatchers.named("java.util.concurrent.Future")))),
				CallableSubmitInterceptorWrapper.class.getName());
		transformer
				.applyAdviceToMethod(
						ElementMatchers.named("submit")
								.and(ElementMatchers.takesArgument(0, ElementMatchers.named("java.lang.Runnable")))
								.and(ElementMatchers.returns(ElementMatchers
										.hasSuperType(ElementMatchers.named("java.util.concurrent.Future")))),
						RunnableSubmitInterceptorWrapper.class.getName());
		transformer
				.applyAdviceToMethod(
						ElementMatchers.named("submit")
								.and(ElementMatchers.takesArgument(0,
										ElementMatchers.named("java.util.concurrent.ForkJoinTask"))),
						ForkJoinTaskInterceptorWrapper.class.getName());
		transformer.applyAdviceToMethod(
				ElementMatchers.namedOneOf("invokeAny", "invokeAll")
						.and(ElementMatchers.takesArgument(0, ElementMatchers.named("java.util.Collection"))),
				CallableCollectionInterceptorWrapper.class.getName());
		transformer
				.applyAdviceToMethod(
						ElementMatchers.named("invoke")
								.and(ElementMatchers.takesArgument(0,
										ElementMatchers.named("java.util.concurrent.ForkJoinTask"))),
						ForkJoinTaskInterceptorWrapper.class.getName());
		transformer
				.applyAdviceToMethod(
						ElementMatchers.named("schedule")
								.and(ElementMatchers.takesArgument(0, ElementMatchers.named("java.lang.Runnable")))
								.and(ElementMatchers.returns(ElementMatchers
										.hasSuperType(ElementMatchers.named("java.util.concurrent.Future")))),
						RunnableSubmitInterceptorWrapper.class.getName());
		transformer.applyAdviceToMethod(
				ElementMatchers.named("schedule")
						.and(ElementMatchers.takesArgument(0, ElementMatchers.named("java.util.concurrent.Callable")))
						.and(ElementMatchers.returns(
								ElementMatchers.hasSuperType(ElementMatchers.named("java.util.concurrent.Future")))),
				CallableSubmitInterceptorWrapper.class.getName());
	}

	public static class ForkJoinTaskInterceptor {
		public static PropagatedContext enter(ForkJoinTask<?> task) {
			Context context = Java8BytecodeBridge.currentContext();
			if (ExecutorAdviceHelper.shouldPropagateContext(context, task)) {
				return ExecutorAdviceHelper.attachContextToTask(context, task);
			}
			return null;
		}

		public static void exit(Object propagatedContext, Throwable throwable) {
			ExecutorAdviceHelper.cleanUpAfterSubmit((PropagatedContext) propagatedContext, throwable);
		}
	}

	public static class CallableCollectionInterceptor {
		public static Collection<?> enter(Collection<? extends Callable<?>> tasks) {
			if (tasks == null) {
				return Collections.emptyList();
			}
			Context context = Java8BytecodeBridge.currentContext();
			for (Callable<?> task : tasks) {
				if (!ExecutorAdviceHelper.shouldPropagateContext(context, task))
					continue;
				ExecutorAdviceHelper.attachContextToTask(context, task);
			}
			return tasks;
		}

		public static void exit(Collection<? extends Callable<?>> tasks, Throwable throwable) {
			for (Callable<?> task : tasks) {
				if (task == null)
					continue;
				PropagatedContext propagatedContext = TaskContextMapping.getContext(task);
				ExecutorAdviceHelper.cleanUpAfterSubmit(propagatedContext, throwable);
			}
		}
	}

	public static class RunnableSubmitInterceptor {
		public static PropagatedContext enter(Runnable task) {
			Context context = Java8BytecodeBridge.currentContext();
			if (ExecutorAdviceHelper.shouldPropagateContext(context, task)) {
				return ExecutorAdviceHelper.attachContextToTask(context, task);
			}
			return null;
		}

		public static void exit(Object propagatedContext, Throwable throwable) {
			ExecutorAdviceHelper.cleanUpAfterSubmit((PropagatedContext) propagatedContext, throwable);
		}
	}

	public static class CallableSubmitInterceptor {
		public static PropagatedContext enter(Callable<?> task) {
			Context context = Java8BytecodeBridge.currentContext();
			if (ExecutorAdviceHelper.shouldPropagateContext(context, task)) {
				return ExecutorAdviceHelper.attachContextToTask(context, task);
			}
			return null;
		}

		public static void exit(Object propagatedContext, Future<?> future, Throwable throwable) {
			ExecutorAdviceHelper.cleanUpAfterSubmit((PropagatedContext) propagatedContext, throwable);
		}
	}
}
