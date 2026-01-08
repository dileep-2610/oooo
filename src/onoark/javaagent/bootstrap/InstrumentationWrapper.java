package onoark.javaagent.bootstrap;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.Callable;

import net.bytebuddy.asm.Advice.AllArguments;
import net.bytebuddy.asm.Advice.Origin;
import net.bytebuddy.asm.Advice.This;
import net.bytebuddy.implementation.bind.annotation.Morph;
import net.bytebuddy.implementation.bind.annotation.RuntimeType;
import net.bytebuddy.implementation.bind.annotation.SuperCall;
import onoark.javaagent.bootstarp.annotation.InterceptorClassName;
import onoark.javaagent.bootstarp.annotation.OAManualMock;
import onoark.javaagent.bootstarp.annotation.OASkipInstrumentation;
import onoark.javaagent.bootstarp.annotation.OAUnmock;
import onoark.javaagent.bootstarp.util.UnmockedContext;

public class InstrumentationWrapper {
	private static String interceptorClassName = null;
	private static final List<Class> onoarkAnnotations = List.of(OAUnmock.class, OAManualMock.class,
			OASkipInstrumentation.class);
	private static final String[] springAnnotations = new String[] {
			"org.springframework.kafka.annotation.KafkaListener" };

	public InstrumentationWrapper(String interceptorClassName) {
		InstrumentationWrapper.interceptorClassName = interceptorClassName;
	}

	@RuntimeType
	public static Object intercept(@SuperCall Callable<?> superMethod, @Origin Method method,
			@AllArguments Object[] args, @This Object object, @InterceptorClassName String interceptorClassName)
			throws Throwable {
		if (UnmockedContext.isUnmockedContext()) {
			SdkLogger.debug("Unmocked context. Skipping instrumentation for class: "
					+ method.getDeclaringClass().getName() + ". Method: " + method.getName());
			return superMethod.call();
		}
		if (InstrumentationWrapper.isAnnotated(method)) {
			return InstrumentationWrapper.instrumentAnnotationMethod(superMethod, method, args, object,
					interceptorClassName);
		}
		return InstrumentationWrapper.instrumentLibraryMethod(superMethod, method, args, object, interceptorClassName);
	}

	@RuntimeType
	public static Object intercept(@SuperCall Callable<?> superMethod, @Origin Method method,
			@AllArguments Object[] args, @This Object object, @Morph OriginalFunction originalFunction,
			@InterceptorClassName String interceptorClassName) throws Throwable {
		if (UnmockedContext.isUnmockedContext()) {
			SdkLogger.debug("Unmocked context. Skipping instrumentation for class: "
					+ method.getDeclaringClass().getName() + ". Method: " + method.getName());
			return superMethod.call();
		}
		if (InstrumentationWrapper.isAnnotated(method)) {
			return InstrumentationWrapper.instrumentAnnotationMethod(superMethod, method, args, object,
					interceptorClassName);
		}
		return InstrumentationWrapper.instrumentLibraryMethod(superMethod, method, args, object, interceptorClassName,
				originalFunction);
	}

	private static boolean isAnnotated(Method method) {
		for (Class annotation : onoarkAnnotations) {
			if (!method.isAnnotationPresent(annotation))
				continue;
			return true;
		}
		try {
			for (String className : springAnnotations) {
			    Class<?> clazz = ClassLoader.getSystemClassLoader().loadClass(className);

			    if (Annotation.class.isAssignableFrom(clazz)
			            && method.isAnnotationPresent((Class<? extends Annotation>) clazz)) {
			        return true;
			    }
			}

		} catch (ClassNotFoundException classNotFoundException) {
			// empty catch block
		}
		return false;
	}

	static EnumManager.InterceptorSignatureType getSignatureType(Class<?> delegateClass, Method method) {
		try {
			delegateClass.getDeclaredMethod(method.getName(), Callable.class, Object[].class, Object.class);
			return EnumManager.InterceptorSignatureType.TYPE1;
		} catch (NoSuchMethodException e) {
			try {
				delegateClass.getDeclaredMethod(method.getName(), Callable.class, Object[].class, Object.class,
						OriginalFunction.class);
			} catch (NoSuchMethodException e1) {
				System.err.println("Method " + method.getName() + " not found in class " + delegateClass.getName());
			}
			return EnumManager.InterceptorSignatureType.TYPE2;
		}
	}

	private static Object instrumentLibraryMethod(Callable<?> superMethod, Method method, Object[] args, Object object,
			String interceptorClassName) throws Throwable {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile, interceptorClassName);
			EnumManager.InterceptorSignatureType signatureType = InstrumentationWrapper.getSignatureType(delegateClass,
					method);
			if (signatureType == EnumManager.InterceptorSignatureType.TYPE1) {
				Method delegateMethod = delegateClass.getDeclaredMethod(method.getName(), Callable.class,
						Object[].class, Object.class);
				return delegateMethod.invoke(null, superMethod, args, object);
			}
			throw new Exception("didnt get original function for class " + method.getDeclaringClass().getName());
		} catch (InvocationTargetException e) {
			throw e.getCause();
		} catch (Exception e) {
			SdkLogger.err("Error in InstrumentationWrapper: " + e.getMessage() + ". Instrumentation for class: "
					+ method.getDeclaringClass().getName() + ". Method: " + method.getName());
			return superMethod.call();
		}
	}

	private static Object instrumentLibraryMethod(Callable<?> superMethod, Method method, Object[] args, Object object,
			String interceptorClassName, OriginalFunction originalFunction) throws Throwable {
		try {
			File javaagentFile = AgentJar.get();
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(javaagentFile, interceptorClassName);
			EnumManager.InterceptorSignatureType signatureType = InstrumentationWrapper.getSignatureType(delegateClass,
					method);
			if (signatureType == EnumManager.InterceptorSignatureType.TYPE1) {
				Method delegateMethod = delegateClass.getDeclaredMethod(method.getName(), Callable.class,
						Object[].class, Object.class);
				return delegateMethod.invoke(null, superMethod, args, object);
			}
			Method delegateMethod = delegateClass.getDeclaredMethod(method.getName(), Callable.class, Object[].class,
					Object.class, OriginalFunction.class);
			return delegateMethod.invoke(null, superMethod, args, object, originalFunction);
		} catch (InvocationTargetException e) {
			throw e.getCause();
		} catch (Exception e) {
			SdkLogger.err("Error in InstrumentationWrapper: " + e.getMessage() + ". Instrumentation for class: "
					+ method.getDeclaringClass().getName() + ". Method: " + method.getName());
			return superMethod.call();
		}
	}

	private static Object instrumentAnnotationMethod(Callable<?> superMethod, Method method, Object[] args,
			Object object, String interceptorClassName) throws Throwable {
		Method delegateMethod;
		try {
			Class<?> delegateClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), interceptorClassName);
			delegateMethod = delegateClass.getDeclaredMethod("intercept", Callable.class, Object[].class, Object.class,
					Method.class);
		} catch (Exception e) {
			SdkLogger.err("Error in InstrumentationWrapper: " + e.getMessage() + ". Instrumentation for class: "
					+ method.getDeclaringClass().getName() + ". Method: " + method.getName());
			return superMethod.call();
		}
		try {
			return delegateMethod.invoke(null, superMethod, args, object, method);
		} catch (InvocationTargetException e) {
			throw e.getCause();
		}
	}
}
