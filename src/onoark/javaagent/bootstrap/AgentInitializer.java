package onoark.javaagent.bootstrap;

import java.io.File;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Constructor;
import java.security.PrivilegedExceptionAction;

public class AgentInitializer {
	// @Nullable
	private static AgentStarter agentStarter = null;

	// @Nullable
	public static void initialize(final Instrumentation inst, final File javaagentFile, final String agentArgs)
			throws Exception {
		execute(new PrivilegedExceptionAction<Void>() {
			public Void run() throws Exception {
				AgentInitializer.agentStarter = AgentInitializer.createAgentStarter(javaagentFile, inst, agentArgs);
				AgentInitializer.agentStarter.start();
				return null;
			}
		});
	}

	private static AgentStarter createAgentStarter(File javaagentfile, Instrumentation instrumentation,
			String agentArgs) throws Exception {
		Class<?> starterClass = AgentClassLoaderWrapper.loadClass(javaagentfile,
				"onoark.javaagent.tooling.AgentStarterImpl");
		Constructor<?> constructor = starterClass.getDeclaredConstructor(Instrumentation.class, String.class);
		return (AgentStarter) constructor.newInstance(instrumentation, agentArgs);
	}

	private static void execute(PrivilegedExceptionAction<Void> action) throws Exception {
		action.run();
	}

	private AgentInitializer() {
	}
}