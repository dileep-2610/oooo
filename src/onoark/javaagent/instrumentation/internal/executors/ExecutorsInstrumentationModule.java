package onoark.javaagent.instrumentation.internal.executors;

import java.util.Arrays;
import java.util.List;

import onoark.javaagent.tooling.instrumentation.InstrumentationModule;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;

public class ExecutorsInstrumentationModule extends InstrumentationModule {
	public ExecutorsInstrumentationModule() {
		super("ht-instrumentation-executors", new String[0]);
	}

	@Override
	public List<TypeInstrumentation> typeInstrumentations() {
		return Arrays.asList(new CallableInstrumentation(), new JavaExecutorInstrumentation(),
				new RunnableInstrumentation(), new JavaForkJoinTaskInstrumentation());
	}
}