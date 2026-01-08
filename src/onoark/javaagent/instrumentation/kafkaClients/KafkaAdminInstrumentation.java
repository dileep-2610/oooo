package onoark.javaagent.instrumentation.kafkaClients;

import java.util.concurrent.Callable;

import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;
import onoark.javaagent.bootstrao.util.StringConstantsUtils;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
import onoark.javaagent.tooling.instrumentation.TypeTransformer;

public class KafkaAdminInstrumentation implements TypeInstrumentation {
	@Override
	public ElementMatcher<TypeDescription> typeMatcher() {
		return ElementMatchers.named("org.springframework.kafka.core.KafkaAdmin");
	}

	@Override
	public void transform(TypeTransformer transformer) {
		transformer.applyMethodDelegationToMethod(
				ElementMatchers.named("afterSingletonsInstantiated").and(ElementMatchers.takesArguments(0)),
				KafkaAdminInstrumentationInterceptor.class.getName());
		transformer.applyMethodDelegationToMethod(
				ElementMatchers.named("initialize").and(ElementMatchers.takesArguments(0)),
				KafkaAdminInstrumentationInterceptor.class.getName());
	}

	public static class KafkaAdminInstrumentationInterceptor {
		public static void afterSingletonsInstantiated(Callable<?> callable, Object[] args, Object object)
				throws Exception {
			if (!StringConstantsUtils.MODE.equals("REPLAY")) {
				callable.call();
			}
		}

		public static Object initialize(Callable<?> callable, Object[] args, Object object) throws Exception {
			if (StringConstantsUtils.MODE.equals("REPLAY")) {
				return true;
			}
			return callable.call();
		}
	}
}
