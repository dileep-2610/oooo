package onoark.javaagent.instrumentation.internal.executors;

import java.util.concurrent.Callable;

import io.opentelemetry.context.Scope;
import onoark.javaagent.instrumentation.internal.executors.bootstrap.CallableInterceptorWrapper;
import onoark.javaagent.instrumentation.internal.executors.helper.PropagatedContext;
import onoark.javaagent.instrumentation.internal.executors.helper.TaskContextMapping;
import onoark.javaagent.tooling.instrumentation.AgentElementMatchers;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
import onoark.javaagent.tooling.instrumentation.TypeTransformer;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;

public class CallableInstrumentation implements TypeInstrumentation {
	@Override
	public ElementMatcher<TypeDescription> typeMatcher() {
		return AgentElementMatchers.implementsInterface(ElementMatchers.named("java.util.concurrent.Callable"))
				.and(ElementMatchers.not(ElementMatchers.nameContains("$auxiliary$")));
	}

	@Override
	public void transform(TypeTransformer transformer) {
		transformer.applyAdviceToMethod(
				ElementMatchers.named("call").and(ElementMatchers.takesArguments(0)).and(ElementMatchers.isPublic()),
				CallableInterceptorWrapper.class.getName());
	}

	public static class CallableInterceptor {
		public static Scope enter(Callable<?> task) {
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
