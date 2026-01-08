package onoark.javaagent.instrumentation.tomcat.mock.entity;

import onoark.javaagent.bootstrap.EnumManager;
import onoark.javaagent.bootstrap.hooks.httpDto.HttpMeta;

public class RawHttpMeta extends HttpMeta {
	private String rawBody;
	private EnumManager.HtRawEncoding rawBodyEncoding;
	private String bodyType;

	public String getBodyType() {
		return this.bodyType;
	}

	public void setBodyType(String bodyType) {
		this.bodyType = bodyType;
	}

	public String getRawBody() {
		return this.rawBody;
	}

	public void setRawBody(String rawBody) {
		this.rawBody = rawBody;
	}

	public EnumManager.HtRawEncoding getRawBodyEncoding() {
		return this.rawBodyEncoding;
	}

	public void setRawBodyEncoding(EnumManager.HtRawEncoding rawBodyEncoding) {
		this.rawBodyEncoding = rawBodyEncoding;
	}
}
