package onoark.javaagent.tooling.instrumentation;

import java.util.Arrays;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.matcher.ElementMatcher;
import onoark.javaagent.bootstrap.InstrumentationWrapper;
import onoark.javaagent.bootstrap.InterceptorClassNameBinder;
import onoark.javaagent.bootstrap.OriginalFunction;
import net.bytebuddy.description.method.MethodDescription;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.implementation.bind.annotation.Morph;

public class TypeTransformerImpl implements TypeTransformer {
	private AgentBuilder.Identified.Extendable agentBuilder;

	public TypeTransformerImpl(AgentBuilder.Identified.Extendable agentBuilder) {
		this.agentBuilder = agentBuilder;
	}

	@Override
	public void applyAdviceToMethod(ElementMatcher<? super MethodDescription> methodMatcher, String adviceClassName) {
		ClassLoader classLoader = null;
		try {
			classLoader = Class.forName(adviceClassName).getClassLoader();
			if (classLoader == null) {
				classLoader = ClassLoader.getSystemClassLoader();
			}
		} catch (ClassNotFoundException e) {
			throw new RuntimeException(e);
		}
		this.agentBuilder = this.agentBuilder.transform(
				new AgentBuilder.Transformer.ForAdvice().include(classLoader).advice(methodMatcher, adviceClassName));
	}

	@Override
	public void applyMethodDelegationToMethod(ElementMatcher<? super MethodDescription> methodMatcher,
			String interceptorClassName) {
		this.agentBuilder = this.agentBuilder.transform(
				(builder, typeDescription, classLoader, javaModule, protectionDomain) -> builder.method(methodMatcher)
						.intercept(MethodDelegation.withDefaultConfiguration()
								.withBinders(Arrays.asList(new InterceptorClassNameBinder(interceptorClassName),
										Morph.Binder.install(OriginalFunction.class)))
								.to(InstrumentationWrapper.class)));
	}

	@Override
	public void applyTransformer(AgentBuilder.Transformer transformer) {
		this.agentBuilder = this.agentBuilder.transform(transformer);
	}

	public AgentBuilder.Identified.Extendable getAgentBuilder() {
		return this.agentBuilder;
	}
}
