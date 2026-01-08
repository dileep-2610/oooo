package onoark.javaagent.server.util;

import java.util.List;

import io.opentelemetry.sdk.trace.data.SpanData;
import onoark.javaagent.server.util.SpanToOtlpStringConverter;

public class SpanToOtlpStringConverter {
	public static String spansToDebugString(List<SpanData> spans) {
		StringBuilder sb = new StringBuilder();
		for (SpanData span : spans) {
			sb.append(span.getName()).append(" traceId=").append(span.getTraceId()).append(" spanId=")
					.append(span.getSpanId()).append(" attrs=").append(span.getAttributes()).append("\n");
		}
		return sb.toString();
	}

	public static String convert(List<SpanData> spans) {
		StringBuilder sb = new StringBuilder();

		for (SpanData span : spans) {
			sb.append("Span {\n").append("  name=").append(span.getName()).append("\n").append("  traceId=")
					.append(span.getTraceId()).append("\n").append("  spanId=").append(span.getSpanId()).append("\n")
					.append("  parentSpanId=").append(span.getParentSpanId()).append("\n").append("  kind=")
					.append(span.getKind()).append("\n").append("  startEpochNanos=").append(span.getStartEpochNanos())
					.append("\n").append("  endEpochNanos=").append(span.getEndEpochNanos()).append("\n")
					.append("  attributes=").append(span.getAttributes()).append("\n").append("  status=")
					.append(span.getStatus()).append("\n").append("}\n\n");
		}

		return sb.toString();
	}

}
