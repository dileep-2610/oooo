package onoark.javaagent.bootstrap.config;

import java.util.function.Predicate;
import java.util.logging.Logger;

import onoark.javaagent.bootstrap.config.InstrumentedTaskClasses;

public final class InstrumentedTaskClasses {
	private static final Logger logger = Logger.getLogger(InstrumentedTaskClasses.class.getName());
	private static final String AGENT_CLASSLOADER_NAME = "onoark.javaagent.bootstrap.AgentClassLoader";
	private static final ClassValue<Boolean> INSTRUMENTED_TASK_CLASS = new ClassValue<Boolean>() {

		@Override
		protected Boolean computeValue(Class<?> taskClass) {
			if (ignoredTaskClassesPredicate != null && ignoredTaskClassesPredicate.test(taskClass.getName())) {
				return false;
			}
			ClassLoader taskClassLoader = taskClass.getClassLoader();
			if (taskClassLoader != null
					&& InstrumentedTaskClasses.AGENT_CLASSLOADER_NAME.equals(taskClassLoader.getClass().getName())) {
				return false;
			}
			return true;
		}
	};
	private static volatile Predicate<String> ignoredTaskClassesPredicate;

	public static void setIgnoredTaskClassesPredicate(Predicate<String> ignoredTasksTriePredicate) {
		if (ignoredTaskClassesPredicate != null) {
			logger.warning("Ignored task classes were already set earlier; returning.");
			return;
		}
		ignoredTaskClassesPredicate = ignoredTasksTriePredicate;
	}

	public static boolean canInstrumentTaskClass(Class<?> taskClass) {
		return INSTRUMENTED_TASK_CLASS.get(taskClass);
	}

	private InstrumentedTaskClasses() {
	}
}
