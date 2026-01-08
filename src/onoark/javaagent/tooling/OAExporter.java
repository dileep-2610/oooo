package onoark.javaagent.tooling;

import java.util.Collection;
import java.util.stream.Collectors;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import onoark.javaagent.bootstrap.OALogger;

public class OAExporter implements SpanExporter {
	private final SpanExporter delegate;
	private final String exporterEndpoint;
	private static final OALogger logger = OALogger.getLogger("oa-exporter");

	public OAExporter(SpanExporter delegate, String exporterEndpoint) {
		this.delegate = delegate;
		this.exporterEndpoint = exporterEndpoint;
	}

	@Override
	public CompletableResultCode export(Collection<SpanData> spans) {
		CompletableResultCode exportResult = this.delegate.export(spans);
		exportResult.whenComplete(() -> {
			if (!exportResult.isSuccess()) {
				logger.debug("Failed to export " + spans.size() + " span(s) to endpoint: " + this.exporterEndpoint);
				for (SpanData span : spans) {
					this.logSpanDetails(span);
				}
			} else {
				logger.debug(
						"Successfully exported " + spans.size() + " span(s) to endpoint: " + this.exporterEndpoint);
			}
		});
		return exportResult;
	}

	private void logSpanDetails(SpanData span) {
		String attributesString = span.getAttributes().asMap().entrySet().stream()
				.map(entry -> ((AttributeKey) entry.getKey()).getKey() + "=" + String.valueOf(entry.getValue()))
				.collect(Collectors.joining(", "));
		String warningMessage = String.format(
				"Failed span details: TraceId=%s, SpanId=%s, Name='%s', Kind=%s, Status=%s, ParentSpanId=%s, Attributes={%s}",
				new Object[] { span.getTraceId(), span.getSpanId(), span.getName(), span.getKind(),
						span.getStatus().getStatusCode(), span.getParentSpanId(), attributesString });
		logger.debug(warningMessage);
	}

	@Override
	public CompletableResultCode flush() {
		return this.delegate.flush();
	}

	@Override
	public CompletableResultCode shutdown() {
		return this.delegate.shutdown();
	}
}
