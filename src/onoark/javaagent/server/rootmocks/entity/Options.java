package onoark.javaagent.server.rootmocks.entity;

import java.util.Map;

public class Options {
    private String method;
    private String hostname;
    private int port;
    private String path;
    private Map<String, String> headers;
    private String data;
    private String url;

    public Options(String method, String hostname, int port, String path, Map<String, String> headers, String data, String url) {
        this.method = method;
        this.hostname = hostname;
        this.port = port;
        this.path = path;
        this.headers = headers;
        this.data = data;
        this.url = url;
    }

    public String getMethod() {
        return this.method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getHostname() {
        return this.hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public int getPort() {
        return this.port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getPath() {
        return this.path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Map<String, String> getHeaders() {
        return this.headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public String getData() {
        return this.data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
