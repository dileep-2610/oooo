/*
 * Decompiled with CFR 0.152.
 */
package onoark.javaagent.instrumentation.kafkaClients;

import onoark.javaagent.bootstrao.util.StringConstantsUtils;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
import onoark.javaagent.tooling.instrumentation.TypeTransformer;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;
import java.util.ArrayList;
import java.util.concurrent.Callable;

public class NetworkClientInstrumentation implements TypeInstrumentation {
	@Override
	public ElementMatcher<TypeDescription> typeMatcher() {
		return ElementMatchers.named("org.apache.kafka.clients.NetworkClient");
	}

	@Override
	public void transform(TypeTransformer transformer) {
		transformer.applyMethodDelegationToMethod(ElementMatchers.named("poll").and(ElementMatchers.takesArguments(2)),
				NetworkClientPollInterceptor.class.getName());
	}

	public static class NetworkClientPollInterceptor {
		public static Object poll(Callable<?> callable, Object[] args, Object object) throws Exception {
			if (StringConstantsUtils.MODE.equals("REPLAY")) {
				return new ArrayList();
			}
			return callable.call();
		}
	}
}
