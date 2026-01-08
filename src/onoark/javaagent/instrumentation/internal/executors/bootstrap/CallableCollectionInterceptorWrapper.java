package onoark.javaagent.instrumentation.internal.executors.bootstrap;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.concurrent.Callable;

import onoark.javaagent.bootstrap.AgentClassLoaderWrapper;
import onoark.javaagent.bootstrap.AgentJar;
import onoark.javaagent.bootstrap.SdkLogger;
import net.bytebuddy.asm.Advice;

public class CallableCollectionInterceptorWrapper {
	@Advice.OnMethodEnter(suppress = Throwable.class)
	public static Object submitEnter(@Advice.Argument(value = 0) Collection<? extends Callable<?>> tasks) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.JavaExecutorInstrumentation$CallableCollectionInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("enter", Collection.class);
			return delegateMethod.invoke(null, tasks);
		} catch (Exception e) {
			SdkLogger.err("Exception in callable collection invoke enter advice :: " + String.valueOf(e));
			return tasks;
		}
	}

	@Advice.OnMethodExit(onThrowable = Throwable.class, suppress = Throwable.class)
	public static void submitExit(@Advice.Enter Object tasks, @Advice.Thrown Throwable throwable) {
		if (throwable != null) {
			try {
				File javaagentFile = AgentJar.get();
				Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
						"onoark.javaagent.instrumentation.internal.executors.JavaExecutorInstrumentation$CallableCollectionInterceptor");
				Method delegateMethod = delegateClass.getDeclaredMethod("exit", Object.class, Throwable.class);
				delegateMethod.invoke(null, tasks, throwable);
			} catch (Exception e) {
				SdkLogger.err("Exception in callable collection invoke exit advice :: " + String.valueOf(e));
			}
		}
	}
}