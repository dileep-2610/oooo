package onoark.javaagent.tooling.instrumentation;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.description.method.MethodDescription;

public interface TypeTransformer {
	public void applyAdviceToMethod(ElementMatcher<? super MethodDescription> var1, String var2);

	public void applyMethodDelegationToMethod(ElementMatcher<? super MethodDescription> var1, String var2);

	public void applyTransformer(AgentBuilder.Transformer var1);
}
