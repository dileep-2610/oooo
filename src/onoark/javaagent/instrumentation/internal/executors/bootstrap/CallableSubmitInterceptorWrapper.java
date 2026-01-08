package onoark.javaagent.instrumentation.internal.executors.bootstrap;

import java.io.File;
import java.lang.reflect.Method;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import onoark.javaagent.bootstrap.AgentClassLoaderWrapper;
import onoark.javaagent.bootstrap.AgentJar;
import onoark.javaagent.bootstrap.SdkLogger;
import net.bytebuddy.asm.Advice;

public class CallableSubmitInterceptorWrapper {
	@Advice.OnMethodEnter
	public static Object enterJobSubmit(@Advice.Argument(value = 0) Callable<?> task) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.JavaExecutorInstrumentation$CallableSubmitInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("enter", Callable.class);
			return delegateMethod.invoke(null, task);
		} catch (Exception e) {
			SdkLogger.err("Exception in executor submit enter advice :: " + String.valueOf(e));
			return null;
		}
	}

	@Advice.OnMethodExit(onThrowable = Throwable.class, suppress = Throwable.class)
	public static void exitJobSubmit(@Advice.Enter Object propagatedContext, @Advice.Thrown Throwable throwable,
			@Advice.Return Future<?> future) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.JavaExecutorInstrumentation$CallableSubmitInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("exit", Object.class, Future.class,
					Throwable.class);
			delegateMethod.invoke(null, propagatedContext, future, throwable);
		} catch (Exception e) {
			SdkLogger.err("Exception in executor submit exit advice :: " + String.valueOf(e));
		}
	}
}