package onoark.javaagent.instrumentation.tomcat.mock.entity;

import java.util.List;

import onoark.javaagent.bootstrap.hooks.httpDto.HttpMeta;

public class MultipartHttpMeta extends HttpMeta {
	private List<String> multipartFiles;
	private String bodyType;

	public String getBodyType() {
		return this.bodyType;
	}

	public void setBodyType(String bodyType) {
		this.bodyType = bodyType;
	}

	public List<String> getMultipartFiles() {
		return this.multipartFiles;
	}

	public void setMultipartFiles(List<String> multipartFiles) {
		this.multipartFiles = multipartFiles;
	}
}