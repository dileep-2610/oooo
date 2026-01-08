package onoark.javaagent.instrumentation.kafkaClients;

import java.util.List;

import io.opentelemetry.context.ContextKey;
import onoark.javaagent.tooling.instrumentation.InstrumentationModule;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;

public class KafkaClientsInstrumentationModule extends InstrumentationModule {
	public static ContextKey<String> KAFKA_TOPIC = ContextKey.named("kafka-topic");
	public static ContextKey<String> KAFKA_OFFSET = ContextKey.named("kafka-offset");
	public static ContextKey<String> KAFKA_TIMESTAMP = ContextKey.named("kafka-timestamp");
	public static ContextKey<String> KAFKA_PARENT_REQUEST_ID = ContextKey.named("kafka-parent-request-id");
	public static ContextKey<String> KAFKA_PARTITION = ContextKey.named("kafka-partition");
	public static ContextKey<String> KAFKA_REQUEST_ID = ContextKey.named("kafka-request-id");
	public static ContextKey<String> KAFKA_BATCH_REQUEST = ContextKey.named("kafka-batch-request");

	public KafkaClientsInstrumentationModule() {
		super("oa-instrumentation-kafka", new String[0]);
	}

	@Override
	public List<TypeInstrumentation> typeInstrumentations() {
		return List.of(new NetworkClientInstrumentation(), null, new SenderInstrumentation(),
				new KafkaAdminInstrumentation());
	}
}
