package onoark.javaagent.bootstrap.hooks.httpDto;

import java.util.Map;

import onoark.javaagent.bootstrap.hooks.httpDto.HttpMeta;
import onoark.javaagent.bootstrap.hooks.httpDto.ReadableOutput;

public class HookHttpResponseData {
    private HttpMeta outputMeta;
    private ReadableOutput readableOutput;
    private Map<String, Object> userMeta;

    public HookHttpResponseData(HttpMeta outputMeta, ReadableOutput readableOutput, Map<String, Object> userMeta) {
        this.outputMeta = outputMeta;
        this.readableOutput = readableOutput;
        this.userMeta = userMeta;
    }

    public HttpMeta getOutputMeta() {
        return this.outputMeta;
    }

    public void setOutputMeta(HttpMeta outputMeta) {
        this.outputMeta = outputMeta;
    }

    public ReadableOutput getReadableOutput() {
        return this.readableOutput;
    }

    public void setReadableOutput(ReadableOutput readableOutput) {
        this.readableOutput = readableOutput;
    }

    public Map<String, Object> getUserMeta() {
        return this.userMeta;
    }

    public void setUserMeta(Map<String, Object> userMeta) {
        this.userMeta = userMeta;
    }
}
