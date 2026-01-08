package onoark.javaagent.instrumentation.internal.executors.bootstrap;

import onoark.javaagent.bootstrap.AgentClassLoaderWrapper;
import onoark.javaagent.bootstrap.AgentJar;
import onoark.javaagent.bootstrap.SdkLogger;
import net.bytebuddy.asm.Advice;
import java.io.File;
import java.lang.reflect.Method;

public class RunnableInterceptorWrapper {
	@Advice.OnMethodEnter(suppress = Throwable.class)
	public static Object enter(@Advice.This Runnable runnable2) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.RunnableInstrumentationsRunnableInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("enter", Runnable.class);
			return delegateMethod.invoke(null, runnable2);
		} catch (Exception e) {
			SdkLogger.err("Exception in runnable run enter advice :: " + String.valueOf(e));
			return null;
		}
	}

	@Advice.OnMethodExit(onThrowable = Throwable.class, suppress = Throwable.class)
	public static void exit(@Advice.Enter Object scope) {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile,
					"onoark.javaagent.instrumentation.internal.executors.RunnableInstrumentationsRunnableInterceptor");
			Method delegateMethod = delegateClass.getDeclaredMethod("exit", Object.class);
			delegateMethod.invoke(null, scope);
		} catch (Exception e) {
			SdkLogger.err("Exception in runnable run exit advice :: " + String.valueOf(e));
		}
	}
}
