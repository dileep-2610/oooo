package onoark.javaagent.requests;

import java.util.Objects;
import java.util.regex.Pattern;

import onoark.javaagent.bootstarp.helpers.SamplingHelper;

public class HttpBlockRequestsConfig {
	private Pattern path;
	private String method;

	public HttpBlockRequestsConfig(String path, String method) {
		this.path = SamplingHelper.updateRegexPath(path);
		this.method = (String) Objects.requireNonNullElse(method, "*");
	}

	public HttpBlockRequestsConfig(Pattern path, String method) {
		this.path = path;
		this.method = (String) Objects.requireNonNullElse(method, "*");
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
}
