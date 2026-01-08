package onoark.javaagent.tooling;

import java.io.IOException;
import java.lang.instrument.Instrumentation;
import java.util.List;
import java.util.Objects;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.agent.builder.ResettableClassFileTransformer;
import net.bytebuddy.matcher.ElementMatchers;
import onoark.javaagent.OnoArkAgent;
import onoark.javaagent.bootstrao.util.StringConstantsUtils;
import onoark.javaagent.bootstrap.AgentStarter;
import onoark.javaagent.bootstrap.ClassFileTransformerHolder;
import onoark.javaagent.bootstrap.OALogger;
import onoark.javaagent.bootstrap.config.AppConfig;
import onoark.javaagent.instrumentation.internal.executors.ExecutorsInstrumentationModule;
import onoark.javaagent.server.OAServer;
import onoark.javaagent.server.rootmocks.entity.RootMocks;
import onoark.javaagent.tooling.instrumentation.InstrumentationModule;
import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
import onoark.javaagent.tooling.instrumentation.TypeTransformerImpl;

public class AgentStarterImpl implements AgentStarter {
	private static final OALogger logger = OALogger.getLogger("oa-agent-starter");
	private final Instrumentation instrumentation;
	private final String agentArgs;

	public AgentStarterImpl(Instrumentation instrumentation, String agentArgs) {
		this.instrumentation = instrumentation;
		this.agentArgs = agentArgs;
	}

	private static AgentBuilder applyTransformation(List<TypeInstrumentation> typeInstrumentations,
			AgentBuilder adviceAgentBuilder) {
		for (TypeInstrumentation typeInstrumentation : typeInstrumentations) {
			AgentBuilder.Identified.Extendable extendableAgentBuilder = AgentStarterImpl
					.setTypeMatcher(adviceAgentBuilder, typeInstrumentation);
			TypeTransformerImpl typeTransformer = new TypeTransformerImpl(extendableAgentBuilder);
			typeInstrumentation.transform(typeTransformer);
			extendableAgentBuilder = typeTransformer.getAgentBuilder();
			adviceAgentBuilder = extendableAgentBuilder;
		}
		return adviceAgentBuilder;
	}

	public static AgentBuilder.Identified.Extendable setTypeMatcher(AgentBuilder agentBuilder,
			TypeInstrumentation typeInstrumentation) {
		return (AgentBuilder.Identified.Extendable) ((Object) agentBuilder.type(typeInstrumentation.typeMatcher()));
	}

	private static void startSdkServer() {
		try {
			OAServer.startServer();
			logger.print("OnoArk SDK server started.");
			RootMocks.getRootMocks(AppConfig.getServiceId(), AppConfig.getOaCliServerHost(),
					AppConfig.getOaCliServerPort());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void start() {
		String[] args = this.agentArgs.split(",");
		AppConfig.parseCommandLineArgs(args);
		if (StringConstantsUtils.IS_INSTRUMENTATION_TESTING_ENABLED) {
			OtelConfig.configureInMemoryExporter();
		} else {
			OtelConfig.configureGrpcExporter();
		}
		if (StringConstantsUtils.MODE != null && !StringConstantsUtils.MODE.equals("DISABLED")
				&& !StringConstantsUtils.MODE.isEmpty()) {
			String bytebuddyGeneratedInternalClassRegex = "^.*\\$auxiliary\\$[a-zA-Z0-9]+";
			AgentBuilder agentBuilder = new AgentBuilder.Default()
					.with(AgentBuilder.InjectionStrategy.UsingUnsafe.INSTANCE)
					.with(AgentBuilder.RedefinitionStrategy.RETRANSFORMATION)
					.ignore(ElementMatchers.nameStartsWith("io.micrometer.")
							.or(ElementMatchers.nameMatches(bytebuddyGeneratedInternalClassRegex))
							.or(ElementMatchers.nameStartsWith("onoark."))
							.or(ElementMatchers.nameContains("aopalliance")));
			String enableByteBuddyLogs = System.getenv("ENABLE_BYTE_BUDDY_LOGS");
			if (enableByteBuddyLogs != null && enableByteBuddyLogs.equals("yes")) {
				agentBuilder = agentBuilder.with(AgentBuilder.Listener.StreamWriting.toSystemOut().withErrorsOnly())
						.with(AgentBuilder.Listener.StreamWriting.toSystemOut().withTransformationsOnly());
			}
			AgentBuilder adviceAgentBuilder = new AgentBuilder.Default().disableClassFormatChanges()
					.with(AgentBuilder.RedefinitionStrategy.RETRANSFORMATION)
					.ignore(ElementMatchers.nameStartsWith("io.micrometer.")
							.or(ElementMatchers.nameMatches(bytebuddyGeneratedInternalClassRegex))
							.or(ElementMatchers.nameStartsWith("onoark."))
							.or(ElementMatchers.nameContains("aopalliance")));
			List<InstrumentationModule> modules = InstrumentationModule.listOfInstrumentationModules();
			for (InstrumentationModule module : modules) {
				List<TypeInstrumentation> typeInstrumentations;
				if (module.getClass() == ExecutorsInstrumentationModule.class) {
					typeInstrumentations = new ExecutorsInstrumentationModule().typeInstrumentations();
					adviceAgentBuilder = AgentStarterImpl.applyTransformation(typeInstrumentations, adviceAgentBuilder);
					continue;
				}
				typeInstrumentations = module.typeInstrumentations();
				agentBuilder = AgentStarterImpl.applyTransformation(typeInstrumentations, agentBuilder);
			}
			agentBuilder.installOn(this.instrumentation);
			ResettableClassFileTransformer resettableClassFileTransformer = adviceAgentBuilder
					.installOn(this.instrumentation);
			ClassFileTransformerHolder.setClassFileTransformer(resettableClassFileTransformer);
		}
		if (Objects.equals(StringConstantsUtils.MODE, "REPLAY")
				|| StringConstantsUtils.IS_INSTRUMENTATION_TESTING_ENABLED) {
			OnoArkAgent.executeUnmocked(() -> {
				AppConfig.getCliServerHostAndPort();
				AgentStarterImpl.startSdkServer();
				return null;
			});
		}
	}
}
