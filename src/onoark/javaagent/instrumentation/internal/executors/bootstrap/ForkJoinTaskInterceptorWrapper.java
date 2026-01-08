package onoark.javaagent.instrumentation.internal.executors.bootstrap;

import java.io.File;
import java.lang.reflect.Method;
import java.util.concurrent.ForkJoinTask;

import onoark.javaagent.bootstrap.AgentClassLoaderWrapper;
import onoark.javaagent.bootstrap.AgentJar;
import onoark.javaagent.bootstrap.SdkLogger;
import net.bytebuddy.asm.Advice;

public class ForkJoinTaskInterceptorWrapper {
	@Advice.OnMethodEnter(suppress = Throwable.class)
	public static Object enterJobSubmit(@Advice.Argument(value = 0) ForkJoinTask<?> task) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.JavaExecutorInstrumentation$ForkJoinTaskInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("enter", ForkJoinTask.class);
			return delegateMethod.invoke(null, task);
		} catch (Exception e) {
			SdkLogger.err("Exception in fork join task submit enter advice :: " + String.valueOf(e));
			return null;
		}
	}

	@Advice.OnMethodExit(onThrowable = Throwable.class, suppress = Throwable.class)
	public static void exitJobSubmit(@Advice.Enter Object propagatedContext, @Advice.Thrown Throwable throwable) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.JavaExecutorInstrumentation$ForkJoinTaskInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("exit", Object.class, Throwable.class);
			delegateMethod.invoke(null, propagatedContext, throwable);
		} catch (Exception e) {
			SdkLogger.err("Exception in fork join task submit exit advice :: " + String.valueOf(e));
		}
	}
}
