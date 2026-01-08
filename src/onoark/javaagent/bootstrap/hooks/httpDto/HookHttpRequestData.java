package onoark.javaagent.bootstrap.hooks.httpDto;

import java.util.Map;

import onoark.javaagent.bootstrap.hooks.httpDto.HttpMeta;
import onoark.javaagent.bootstrap.hooks.httpDto.ReadableInput;

public class HookHttpRequestData {
    private HttpMeta inputMeta;
    private ReadableInput readableInput;
    private Map<String, Object> userMeta;

    public HookHttpRequestData(HttpMeta inputMeta, ReadableInput readableInput, Map<String, Object> userMeta) {
        this.inputMeta = inputMeta;
        this.readableInput = readableInput;
        this.userMeta = userMeta;
    }

    public HttpMeta getInputMeta() {
        return this.inputMeta;
    }

    public void setInputMeta(HttpMeta inputMeta) {
        this.inputMeta = inputMeta;
    }

    public ReadableInput getReadableInput() {
        return this.readableInput;
    }

    public void setReadableInput(ReadableInput readableInput) {
        this.readableInput = readableInput;
    }

    public Map<String, Object> getUserMeta() {
        return this.userMeta;
    }

    public void setUserMeta(Map<String, Object> userMeta) {
        this.userMeta = userMeta;
    }
}
