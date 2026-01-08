package onoark.javaagent.bootstrap.hooks.httpDto;

import java.util.Map;

import onoark.javaagent.bootstrap.EnumManager;

public class ReadableInput {
	private Map<String, String> headers;
	private String path;
	private String clusterPath;
	private String host;
	private EnumManager.HttpMethodEnum method;
	private Map<String, Object> query;
	private EnumManager.HtHttpBodyType bodyType;
	private Object jsonBody;
	private boolean hasBodyParsingError;

	public ReadableInput(Map<String, String> headers, String path, String clusterPath, String host,
			EnumManager.HttpMethodEnum method, Map<String, Object> query, EnumManager.HtHttpBodyType bodyType,
			Object jsonBody, boolean hasBodyParsingError) {
		this.headers = headers;
		this.path = path;
		this.clusterPath = clusterPath;
		this.host = host;
		this.method = method;
		this.query = query;
		this.bodyType = bodyType;
		this.jsonBody = jsonBody;
		this.hasBodyParsingError = hasBodyParsingError;
	}

	public ReadableInput() {
	}

	public Map<String, String> getHeaders() {
		return this.headers;
	}

	public void setHeaders(Map<String, String> headers) {
		this.headers = headers;
	}

	public String getPath() {
		return this.path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getClusterPath() {
		return this.clusterPath;
	}

	public void setClusterPath(String clusterPath) {
		this.clusterPath = clusterPath;
	}

	public String getHost() {
		return this.host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public EnumManager.HttpMethodEnum getMethod() {
		return this.method;
	}

	public void setMethod(EnumManager.HttpMethodEnum method) {
		this.method = method;
	}

	public Map<String, Object> getQuery() {
		return this.query;
	}

	public void setQuery(Map<String, Object> query) {
		this.query = query;
	}

	public EnumManager.HtHttpBodyType getBodyType() {
		return this.bodyType;
	}

	public void setBodyType(EnumManager.HtHttpBodyType bodyType) {
		this.bodyType = bodyType;
	}

	public Object getJsonBody() {
		return this.jsonBody;
	}

	public void setJsonBody(Object jsonBody) {
		this.jsonBody = jsonBody;
	}

	public boolean isHasBodyParsingError() {
		return this.hasBodyParsingError;
	}

	public void setHasBodyParsingError(boolean hasBodyParsingError) {
		this.hasBodyParsingError = hasBodyParsingError;
	}
}
