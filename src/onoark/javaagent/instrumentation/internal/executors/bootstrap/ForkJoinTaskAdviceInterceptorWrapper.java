package onoark.javaagent.instrumentation.internal.executors.bootstrap;

import java.io.File;
import java.lang.reflect.Method;
import java.util.concurrent.ForkJoinTask;

import onoark.javaagent.bootstrap.AgentClassLoaderWrapper;
import onoark.javaagent.bootstrap.AgentJar;
import onoark.javaagent.bootstrap.SdkLogger;
import net.bytebuddy.asm.Advice;

public class ForkJoinTaskAdviceInterceptorWrapper {
	@Advice.OnMethodEnter(suppress = Throwable.class)
	public static Object enter(@Advice.This ForkJoinTask<?> task) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.JavaForkJoinTaskInstrumentationsForkJoinTaskAdviceInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("enter", ForkJoinTask.class);
			return delegateMethod.invoke(null, task);
		} catch (Exception e) {
			SdkLogger.err("Exception in fork join task fork enter advice :: " + String.valueOf(e));
			return null;
		}
	}

	@Advice.OnMethodExit(onThrowable = Throwable.class, suppress = Throwable.class)
	public static void exit(@Advice.Enter Object scope) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.JavaForkJoinTaskInstrumentation$ForkJoinTaskAdviceInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("exit", Object.class);
			delegateMethod.invoke(null, scope);
		} catch (Exception e) {
			SdkLogger.err("Exception in fork join task fork exit advice :: " + String.valueOf(e));
		}
	}
}
