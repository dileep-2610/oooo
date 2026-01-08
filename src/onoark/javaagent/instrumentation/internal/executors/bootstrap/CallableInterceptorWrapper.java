package onoark.javaagent.instrumentation.internal.executors.bootstrap;

import java.io.File;
import java.lang.reflect.Method;
import java.util.concurrent.Callable;

import onoark.javaagent.bootstrap.AgentClassLoaderWrapper;
import onoark.javaagent.bootstrap.AgentJar;
import onoark.javaagent.bootstrap.SdkLogger;
import net.bytebuddy.asm.Advice;

public class CallableInterceptorWrapper {
	@Advice.OnMethodEnter(suppress = Throwable.class)
	public static Object enter(@Advice.This Callable<?> task) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.CallableInstrumentation$CallableInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("enter", Callable.class);
			return delegateMethod.invoke(null, task);
		} catch (Exception e) {
			SdkLogger.err("Exception in callable call enter advice :: " + String.valueOf(e));
			return null;
		}
	}

	@Advice.OnMethodExit(onThrowable = Throwable.class, suppress = Throwable.class)
	public static void exit(@Advice.Enter Object scope) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.CallableInstrumentation$CallableInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("exit", Object.class);
			delegateMethod.invoke(null, scope);
		} catch (Exception e) {
			SdkLogger.err("Exception in callable call exit advice :: " + String.valueOf(e));
		}
	}
}
