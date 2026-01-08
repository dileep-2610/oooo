package onoark.javaagent.tooling.instrumentation;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import onoark.javaagent.bootstrap.EnumManager;
import onoark.javaagent.instrumentation.internal.executors.ExecutorsInstrumentationModule;

public abstract class InstrumentationModule {
	private final Set<String> instrumentationNames;

	protected InstrumentationModule(String mainInstrumentationName, String... additionalInstrumentationNames) {
		LinkedHashSet<String> names = new LinkedHashSet<String>(additionalInstrumentationNames.length + 1);
		names.add(mainInstrumentationName);
		names.addAll(Arrays.asList(additionalInstrumentationNames));
		this.instrumentationNames = Collections.unmodifiableSet(names);
	}

	public static List<InstrumentationModule> listOfInstrumentationModules() {
		return Stream.of(
				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.EXECUTORS.getKey())
						? new ExecutorsInstrumentationModule()
						: null)
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.HTTP_URL_CONNECTION.getKey())
//						? new HttpUrlConnectionInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.APACHE_HTTP_CLIENT.getKey())
//						? new ApacheHttpClientInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.JAVA_HTTP_CLIENT.getKey())
//						? new JavaHttpClientInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.JDBC.getKey())
//						? new JdbcInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.TOMCAT.getKey())
//						? new TomcatInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.LAMBDA.getKey())
//						? new LambdaInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.AMQP.getKey())
//						? new AmqpClientInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.JEDIS.getKey())
//						? new JedisInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.OKHTTP.getKey())
//						? new OkhttpInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.LINKED_BLOCKING_QUEUE.getKey())
//						? new LinkedBlockingQueueInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.KAFKA.getKey())
//						? new KafkaClientsInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.REDISSON.getKey())
//						? new RedissonInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.MANUAL_MOCK.getKey())
//						? new ManualMockInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.SKIP_INSTRUMENTATION.getKey())
//						? new UnmockInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.SPRING_KAFKA.getKey())
//						? new SpringKafkaInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.LETTUCE.getKey())
//						? new LettuceInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.NIMBUS.getKey())
//						? new NimbusInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.SPRING_JWT.getKey())
//						? new SpringJwtInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.REACTOR_NETTY_HTTP.getKey())
//						? new ReactorNettyInstrumentationModule()
//						: null,
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.AEROSPIKE.getKey())
//						? new AerospikeInstrumentationModule()
//						: null,
//				new JpaInstrumentationModule("ht-instrumentation-jpa"),
//				InstrumentationModule.shouldEnable(EnumManager.InstrumentationName.SPRING_CACHE.getKey())
//						? SpringCacheInstrumentationModule.getInstance()
//						: null)
				.filter(Objects::nonNull).collect(Collectors.toList());
	}

	private static boolean shouldEnable(String envVar) {
		String value = System.getProperty(envVar);
		if (value == null) {
			value = System.getenv(envVar);
		}
		return value == null || !value.equalsIgnoreCase("false");
	}

	public final String getInstrumentationName() {
		return this.instrumentationNames.iterator().next();
	}

	public final Set<String> getInstrumentationNames() {
		return this.instrumentationNames;
	}

	public abstract List<TypeInstrumentation> typeInstrumentations();
}
