package onoark.javaagent.mock.entity;

import java.util.List;
import java.util.Map;

import onoark.javaagent.instrumentation.tomcat.mock.entity.ProcessedOutputSchema;

public class HTTPRequestReplayResult {
    private HttpReplayResponseSchema responseSchema;
    private Map<String, Map<String, List<HtReplayMockObj>>> replayMockSchemaMap;
    private String responseValueHash;
    private String responseSchemaHash;
    private String outputValueHashWithoutLangType;
    private ProcessedOutputSchema processedResponseSchema;
    private Map<String, List<String>> coverage;

    public HTTPRequestReplayResult(HttpReplayResponseSchema responseSchema, Map<String, Map<String, List<HtReplayMockObj>>> replayMockSchemaMap, String responseValueHash, String responseSchemaHash) {
        this.responseSchema = responseSchema;
        this.replayMockSchemaMap = replayMockSchemaMap;
        this.responseValueHash = responseValueHash;
        this.responseSchemaHash = responseSchemaHash;
        this.outputValueHashWithoutLangType = "outputValueHashWithoutLangType";
    }

    public HTTPRequestReplayResult() {
    }

    public HttpReplayResponseSchema getResponseSchema() {
        return this.responseSchema;
    }

    public void setResponseSchema(HttpReplayResponseSchema responseSchema) {
        this.responseSchema = responseSchema;
    }

    public Map<String, Map<String, List<HtReplayMockObj>>> getReplayMockSchemaMap() {
        return this.replayMockSchemaMap;
    }

    public void setReplayMockSchemaMap(Map<String, Map<String, List<HtReplayMockObj>>> replayMockSchemaMap) {
        this.replayMockSchemaMap = replayMockSchemaMap;
    }

    public String getResponseValueHash() {
        return this.responseValueHash;
    }

    public void setResponseValueHash(String responseValueHash) {
        this.responseValueHash = responseValueHash;
    }

    public String getResponseSchemaHash() {
        return this.responseSchemaHash;
    }

    public void setResponseSchemaHash(String responseSchemaHash) {
        this.responseSchemaHash = responseSchemaHash;
    }

    public String getOutputValueHashWithoutLangType() {
        return this.outputValueHashWithoutLangType;
    }

    public void setOutputValueHashWithoutLangType(String outputValueHashWithoutLangType) {
        this.outputValueHashWithoutLangType = outputValueHashWithoutLangType;
    }

    public void setProcessedResponseSchema(ProcessedOutputSchema processedResponseSchema) {
        this.processedResponseSchema = processedResponseSchema;
    }

    public ProcessedOutputSchema getProcessedResponseSchema() {
        return this.processedResponseSchema;
    }

    public Map<String, List<String>> getCoverage() {
        return this.coverage;
    }

    public void setCoverage(Map<String, List<String>> coverage) {
        this.coverage = coverage;
    }
}
