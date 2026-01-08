/*
 * Decompiled with CFR 0.152.
 */
package onoark.javaagent.instrumentation.kafkaClients;

import java.util.concurrent.Callable;

import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;
import onoark.javaagent.OnoArkAgent;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
import onoark.javaagent.tooling.instrumentation.TypeTransformer;

public class SenderInstrumentation implements TypeInstrumentation {
	@Override
	public ElementMatcher<TypeDescription> typeMatcher() {
		return ElementMatchers
				.hasSuperType(ElementMatchers.named("org.apache.kafka.clients.producer.internals.Sender"));
	}

	@Override
	public void transform(TypeTransformer transformer) {
		transformer.applyMethodDelegationToMethod(
				ElementMatchers.named("handleProduceResponse").and(ElementMatchers.takesArguments(3)),
				SenderInterceptor.class.getName());
	}

	public static class SenderInterceptor {
		public static void handleProduceResponse(Callable<?> callable, Object[] args, Object object) throws Exception {
			OnoArkAgent.executeUnmocked(() -> {
				try {
					callable.call();
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
				return null;
			});
		}
	}
}
