package onoark.javaagent.tooling;

import io.opentelemetry.api.baggage.propagation.W3CBaggagePropagator;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.context.propagation.TextMapPropagator;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.SpanProcessor;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import onoark.javaagent.bootstrap.config.AppConfig;
import io.opentelemetry.api.common.Attributes;

public class OtelConfig {
	public static InMemorySpanExporter inMemorySpanExporter;

	public static void configureInMemoryExporter() {

		Resource resource = Resource.getDefault().merge(Resource.create(Attributes.builder()
				.put("service.name", AppConfig.getServiceName()).put("service.version", "0.1.0").build()));

		inMemorySpanExporter = InMemorySpanExporter.create();
		SpanProcessor simpleSpanProcessor = SimpleSpanProcessor.create(inMemorySpanExporter);
		SdkTracerProvider sdkTracerProvider = SdkTracerProvider.builder().addSpanProcessor(simpleSpanProcessor)
				.setResource(resource).build();
		OpenTelemetrySdk openTelemetry = OpenTelemetrySdk.builder().setTracerProvider(sdkTracerProvider)
				.setPropagators(ContextPropagators.create(TextMapPropagator
						.composite(W3CTraceContextPropagator.getInstance(), W3CBaggagePropagator.getInstance())))
				.buildAndRegisterGlobal();
	}

	public static void configureGrpcExporter() {
		Resource resource = Resource.getDefault().merge(Resource.create(Attributes.builder()
				.put("service.name", AppConfig.getServiceName()).put("service.version", "0.1.0").build()));
		String exporterUrl = AppConfig.getExporterUrl();
		OtlpGrpcSpanExporter grpcExporter = OtlpGrpcSpanExporter.builder().addHeader("x-ht-sdk", "java")
				.addHeader("x-ht-sdk-version", "0.0.1").addHeader("x-ht-api-key", AppConfig.getApiKey())
				.addHeader("x-ht-service-id", AppConfig.getServiceId()).setEndpoint(exporterUrl).build();
		OAExporter htExporter = new OAExporter(grpcExporter, exporterUrl);
		SpanProcessor simpleSpanProcessor = SimpleSpanProcessor.create(htExporter);
		SdkTracerProvider sdkTracerProvider = SdkTracerProvider.builder().addSpanProcessor(simpleSpanProcessor)
				.setResource(resource).build();
		OpenTelemetrySdk.builder().setTracerProvider(sdkTracerProvider)
				.setPropagators(ContextPropagators.create(TextMapPropagator
						.composite(W3CTraceContextPropagator.getInstance(), W3CBaggagePropagator.getInstance())))
				.buildAndRegisterGlobal();
	}
}
