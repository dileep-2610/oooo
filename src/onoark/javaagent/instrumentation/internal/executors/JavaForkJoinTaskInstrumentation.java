package onoark.javaagent.instrumentation.internal.executors;

import java.util.concurrent.ForkJoinTask;

import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;
import onoark.javaagent.bootstrap.Java8BytecodeBridge;
import onoark.javaagent.instrumentation.internal.executors.bootstrap.ForkAdviceInterceptorWrapper;
import onoark.javaagent.instrumentation.internal.executors.bootstrap.ForkJoinTaskAdviceInterceptorWrapper;
import onoark.javaagent.instrumentation.internal.executors.helper.ExecutorAdviceHelper;
import onoark.javaagent.instrumentation.internal.executors.helper.PropagatedContext;
import onoark.javaagent.instrumentation.internal.executors.helper.TaskContextMapping;
import onoark.javaagent.tooling.instrumentation.AgentElementMatchers;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
import onoark.javaagent.tooling.instrumentation.TypeTransformer;

public class JavaForkJoinTaskInstrumentation implements TypeInstrumentation {
	@Override
	public ElementMatcher<TypeDescription> typeMatcher() {
		return AgentElementMatchers.extendsClass(ElementMatchers.named("java.util.concurrent.ForkJoinTask"));
	}

	@Override
	public void transform(TypeTransformer transformer) {
		transformer.applyAdviceToMethod(
				ElementMatchers.named("exec").and(ElementMatchers.takesArguments(0))
						.and(ElementMatchers.not(ElementMatchers.isAbstract())),
				ForkJoinTaskAdviceInterceptorWrapper.class.getName());
		transformer.applyAdviceToMethod(ElementMatchers.named("fork").and(ElementMatchers.takesArguments(0)),
				ForkAdviceInterceptorWrapper.class.getName());
	}

	public static class ForkAdviceInterceptor {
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

	public static class ForkJoinTaskAdviceInterceptor {
		public static Scope enter(ForkJoinTask<?> task) {
			PropagatedContext context = TaskContextMapping.getContext(task);
			if (context != null) {
				return context.get().makeCurrent();
			}
			return null;
		}

		public static void exit(Object scope) {
			if (scope != null) {
				((Scope) scope).close();
			}
		}
	}
}