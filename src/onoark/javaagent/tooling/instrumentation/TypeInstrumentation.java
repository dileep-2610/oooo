package onoark.javaagent.tooling.instrumentation;

import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;

public interface TypeInstrumentation {
    default public ElementMatcher<ClassLoader> classLoaderOptimization() {
        return ElementMatchers.any();
    }

    public ElementMatcher<TypeDescription> typeMatcher();

    public void transform(TypeTransformer var1);
}
