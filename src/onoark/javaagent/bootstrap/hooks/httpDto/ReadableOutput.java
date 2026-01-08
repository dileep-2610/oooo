package onoark.javaagent.bootstrap.hooks.httpDto;

import java.util.Map;

import onoark.javaagent.bootstrap.EnumManager;

public class ReadableOutput {
    private Map<String, String> headers;
    private int statusCode;
    private EnumManager.HtHttpBodyType bodyType;
    private Object jsonBody;
    private boolean hasBodyParsingError;

    public ReadableOutput(Map<String, String> headers, int statusCode, EnumManager.HtHttpBodyType bodyType, Object jsonBody, boolean hasBodyParsingError) {
        this.headers = headers;
        this.statusCode = statusCode;
        this.bodyType = bodyType;
        this.jsonBody = jsonBody;
        this.hasBodyParsingError = hasBodyParsingError;
    }

    public ReadableOutput() {
    }

    public Map<String, String> getHeaders() {
        return this.headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public int getStatusCode() {
        return this.statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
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