package onoark.javaagent.bootstrap;

import java.util.Objects;
import java.util.regex.Pattern;

import onoark.javaagent.OnoArkAgent;
import onoark.javaagent.bootstarp.helpers.SamplingHelper;
import onoark.javaagent.requests.BlockRequestsHelper;
import onoark.javaagent.requests.HttpBlockRequestsConfig;
import onoark.javaagent.requests.HttpRequestSampleConfig;

public class OnoArkAgentBuilder {

	private final String serviceId;
	private final String serviceName;
	private final String apiKey;
	private final String exporterUrl;
	private final Class<?> applicationClass;

	private boolean built = false;

	public OnoArkAgentBuilder(String serviceId, String serviceName, String apiKey, String exporterUrl,
			Class<?> applicationClass) {

		this.serviceId = requireNonBlank(serviceId, "serviceId");
		this.serviceName = requireNonBlank(serviceName, "serviceName");
		this.apiKey = requireNonBlank(apiKey, "apiKey");
		this.exporterUrl = requireNonBlank(exporterUrl, "exporterUrl");
		this.applicationClass = Objects.requireNonNull(applicationClass, "applicationClass");
	}

	public OnoArkAgentBuilder addHttpSamplingConfig(String path, String method, Double samplingRate,
			Integer maxResponseTimeMs, Integer coolOffPeriodMs) {

		SamplingHelper.addHttpConfigs(
				new HttpRequestSampleConfig(path, method, samplingRate, maxResponseTimeMs, coolOffPeriodMs));
		return this;
	}

	public OnoArkAgentBuilder addHttpSamplingConfig(Pattern path, String method, Double samplingRate,
			Integer maxResponseTimeMs, Integer coolOffPeriodMs) {

		SamplingHelper.addHttpConfigs(
				new HttpRequestSampleConfig(path, method, samplingRate, maxResponseTimeMs, coolOffPeriodMs));
		return this;
	}

	public OnoArkAgentBuilder addHttpBlockRequestsConfig(String path, String method) {

		BlockRequestsHelper.addHttpConfigs(new HttpBlockRequestsConfig(path, method));
		return this;
	}

	public OnoArkAgentBuilder addHttpBlockRequestsConfig(Pattern path, String method) {

		BlockRequestsHelper.addHttpConfigs(new HttpBlockRequestsConfig(path, method));
		return this;
	}

	public synchronized void build() {

		if (built) {
			throw new IllegalStateException("HypertestAgentBuilder.build() called more than once");
		}
		built = true;

		if (SamplingHelper.getHttpConfigs().isEmpty()) {
			SamplingHelper.addDefaultHttpConfig();
		}

		OnoArkAgent.start(this.serviceId, this.serviceName, this.apiKey, this.exporterUrl, this.applicationClass);
	}

	private static String requireNonBlank(String value, String name) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(name + " cannot be null or blank");
		}
		return value;
	}
}
