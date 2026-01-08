package onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery;

import java.util.List;

import onoark.javaagent.tooling.instrumentation.InstrumentationModule;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;

public class AmqpClientInstrumentationModule extends InstrumentationModule {
	public AmqpClientInstrumentationModule() {
		super("oa-instrumentation-amqpClient", new String[0]);
	}

	@Override
	public List<TypeInstrumentation> typeInstrumentations() {
		return List.of(new ConnectionInstrumentation());
	}
}
