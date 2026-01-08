package onoark.javaagent.server.rootmocks.entity;

import java.util.List;
import java.util.Map;

public class Response {
    private Object data;
    private int status;
    private Map<String, List<String>> headers;

    public Response(Object data, int status, Map<String, List<String>> headers) {
        this.data = data;
        this.status = status;
        this.headers = headers;
    }

    public Object getData() {
        return this.data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public int getStatus() {
        return this.status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Map<String, List<String>> getHeaders() {
        return this.headers;
    }

    public void setHeaders(Map<String, List<String>> headers) {
        this.headers = headers;
    }
}

