package onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery;

import java.util.concurrent.Callable;

import com.rabbitmq.client.Connection;

import net.bytebuddy.asm.Advice.AllArguments;
import net.bytebuddy.asm.Advice.This;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.implementation.bind.annotation.RuntimeType;
import net.bytebuddy.implementation.bind.annotation.SuperCall;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;
import onoark.javaagent.bootstrao.util.StringConstantsUtils;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
import onoark.javaagent.tooling.instrumentation.TypeTransformer;

public class ConnectionInstrumentation implements TypeInstrumentation {
	@Override
	public ElementMatcher<TypeDescription> typeMatcher() {
		return ElementMatchers.named("com.rabbitmq.client.ConnectionFactory");
	}

	@Override
	public void transform(TypeTransformer transformer) {
		transformer.applyMethodDelegationToMethod(
				ElementMatchers.isMethod()
						.and(ElementMatchers.named("newConnection").and(ElementMatchers.takesArguments(3))
								.and(ElementMatchers.takesArgument(0,
										ElementMatchers.named("java.util.concurrent.ExecutorService")))
								.and(ElementMatchers.takesArgument(1,
										ElementMatchers.named("com.rabbitmq.client.AddressResolver")))
								.and(ElementMatchers.takesArgument(2, ElementMatchers.named("java.lang.String")))),
				ConnectionInstrumentationInterceptor.class.getName());
	}

	public static class ConnectionInstrumentationInterceptor {
		@RuntimeType
		public static Object newConnection(@SuperCall Callable<?> callable, @AllArguments Object[] args,
				@This Object object) throws Exception {
			if (StringConstantsUtils.MODE.equals("RECORD")) {
				Connection connection = (Connection) callable.call();
				return new OaConnection(connection);
			}
			if (StringConstantsUtils.MODE.equals("REPLAY")) {
				return new OaConnection();
			}
			return callable.call();
		}
	}
}
