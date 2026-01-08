package onoark.javaagent.bootstrap;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicReference;

public final class ControllerInterceptor {

    // Hypertest-style: keep last invocation (we’ll extend later)
    private static final AtomicReference<Invocation> LAST =
            new AtomicReference<>();

    public static void enter(
            Object controller,
            Method method,
            Object[] args) {

        System.out.println(
            "[ONO-AGENT] Recording controller invocation: "
            + method.getDeclaringClass().getSimpleName()
            + "." + method.getName()
        );

        LAST.set(new Invocation(controller, method, args));
    }

    public static Invocation getLastInvocation() {
        return LAST.get();
    }

    // simple data holder (agent-only)
    public static final class Invocation {
        public final Object target;
        public final Method method;
        public final Object[] args;

        Invocation(Object target, Method method, Object[] args) {
            this.target = target;
            this.method = method;
            this.args = args;
        }
    }
}
