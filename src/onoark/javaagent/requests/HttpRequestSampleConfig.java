package onoark.javaagent.requests;

import java.util.Objects;
import java.util.regex.Pattern;

import onoark.javaagent.bootstarp.helpers.SamplingHelper;
public class HttpRequestSampleConfig {
	private Pattern path;
	private String method;
	private Double samplingRate;
	private Integer maxResponseTimeMs;
	private Integer coolOffPeriodMs;

	public HttpRequestSampleConfig(String path, String method, Double samplingRate, Integer maxResponseTimeMs,
			Integer coolOffPeriodMs) {
		this.path = SamplingHelper.updateRegexPath(path);
		this.method = (String) Objects.requireNonNullElse(method, "*");
		this.samplingRate = samplingRate;
		this.maxResponseTimeMs = maxResponseTimeMs;
		this.coolOffPeriodMs = coolOffPeriodMs;
	}

	public HttpRequestSampleConfig(Pattern path, String method, Double samplingRate, Integer maxResponseTimeMs,
			Integer coolOffPeriodMs) {
		this.path = path;
		this.method = (String) Objects.requireNonNullElse(method, "*");
		this.samplingRate = samplingRate;
		this.maxResponseTimeMs = maxResponseTimeMs;
		this.coolOffPeriodMs = coolOffPeriodMs;
	}

	public Pattern getPath() {
		return this.path;
	}

	public void setPath(Pattern path) {
		this.path = path;
	}

	public String getMethod() {
		return this.method;
	}

	public void setMethod(String method) {
		this.method = method;
	}

	public Double getSamplingRate() {
		return this.samplingRate;
	}

	public void setSamplingRate(Double samplingRate) {
		this.samplingRate = samplingRate;
	}

	public Integer getMaxResponseTimeMs() {
		return this.maxResponseTimeMs;
	}

	public void setMaxResponseTimeMs(Integer maxResponseTimeMs) {
		this.maxResponseTimeMs = maxResponseTimeMs;
	}

	public Integer getCoolOffPeriodMs() {
		return this.coolOffPeriodMs;
	}

	public void setCoolOffPeriodMs(Integer coolOffPeriodMs) {
		this.coolOffPeriodMs = coolOffPeriodMs;
	}
}