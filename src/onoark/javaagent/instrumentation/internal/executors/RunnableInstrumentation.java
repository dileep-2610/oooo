package onoark.javaagent.instrumentation.internal.executors;

import io.opentelemetry.context.Scope;
import onoark.javaagent.instrumentation.internal.executors.bootstrap.RunnableInterceptorWrapper;
import onoark.javaagent.instrumentation.internal.executors.helper.PropagatedContext;
import onoark.javaagent.instrumentation.internal.executors.helper.TaskContextMapping;
import onoark.javaagent.tooling.instrumentation.AgentElementMatchers;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
import onoark.javaagent.tooling.instrumentation.TypeTransformer;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;

public class RunnableInstrumentation implements TypeInstrumentation {
	@Override
	public ElementMatcher<TypeDescription> typeMatcher() {
		return AgentElementMatchers.implementsInterface(ElementMatchers.named("java.lang.Runnable"))
				.and(ElementMatchers.not(ElementMatchers.nameContains("$auxiliary$")))
				.and(ElementMatchers.not(ElementMatchers.nameContains("InflaterCleanupAction")))
				.and(ElementMatchers.not(ElementMatchers.nameContains("InflaterZStreamRef")));
	}

	@Override
	public void transform(TypeTransformer transformer) {
		transformer.applyAdviceToMethod(
				ElementMatchers.named("run").and(ElementMatchers.takesArguments(0)).and(ElementMatchers.isPublic()),
				RunnableInterceptorWrapper.class.getName());
	}

	public static class RunnableInterceptor {
		public static Scope enter(Runnable task) {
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