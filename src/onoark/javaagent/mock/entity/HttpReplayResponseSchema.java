package onoark.javaagent.mock.entity;

import java.util.Map;

import onoark.javaagent.bootstrap.hooks.httpDto.HttpMeta;

public class HttpReplayResponseSchema {
    private Map<String, Object> httpResObj;
    private HttpMeta httpMeta;

    public HttpReplayResponseSchema(Map<String, Object> httpResObj, HttpMeta httpMeta) {
        this.httpResObj = httpResObj;
        this.httpMeta = httpMeta;
    }

    public Map<String, Object> getHttpResObj() {
        return this.httpResObj;
    }

    public void setHttpResObj(Map<String, Object> httpResObj) {
        this.httpResObj = httpResObj;
    }

    public HttpMeta getHttpMeta() {
        return this.httpMeta;
    }

    public void setHttpMeta(HttpMeta httpMeta) {
        this.httpMeta = httpMeta;
    }
}
