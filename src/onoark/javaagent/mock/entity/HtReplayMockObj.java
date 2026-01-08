package onoark.javaagent.mock.entity;

import java.util.List;

import onoark.javaagent.bootstrap.EnumManager;

public class HtReplayMockObj {
    private EnumManager.SdkType sdkType;
    private boolean isImportantMock;
    private String originalMockId;
    private String replayMockId;
    private InstrumentationMockSchema mockSchema;
    private EnumManager.MockType mockType;
    private String moduleName;
    private String inputSchemaHash;
    private String inputValueHash;
    private String outputValueHash;
    private String outputSchemaHash;
    private String dedupHash;
    private long timestamp;
    private boolean isForcedMatch;
    private List<String> readableInputKeysToIgnoreForDifferences;

    public List<String> getReadableInputKeysToIgnoreForDifferences() {
        return this.readableInputKeysToIgnoreForDifferences;
    }

    public void setReadableInputKeysToIgnoreForDifferences(List<String> readableInputKeysToIgnoreForDifferences) {
        this.readableInputKeysToIgnoreForDifferences = readableInputKeysToIgnoreForDifferences;
    }

    public EnumManager.SdkType getSdkType() {
        return this.sdkType;
    }

    public void setSdkType(EnumManager.SdkType sdkType) {
        this.sdkType = sdkType;
    }

    public boolean isImportantMock() {
        return this.isImportantMock;
    }

    public void setImportantMock(boolean importantMock) {
        this.isImportantMock = importantMock;
    }

    public String getOriginalMockId() {
        return this.originalMockId;
    }

    public void setOriginalMockId(String originalMockId) {
        this.originalMockId = originalMockId;
    }

    public String getReplayMockId() {
        return this.replayMockId;
    }

    public void setReplayMockId(String replayMockId) {
        this.replayMockId = replayMockId;
    }

    public InstrumentationMockSchema getMockSchema() {
        return this.mockSchema;
    }

    public void setMockSchema(InstrumentationMockSchema mockSchema) {
        this.mockSchema = mockSchema;
    }

    public EnumManager.MockType getMockType() {
        return this.mockType;
    }

    public void setMockType(EnumManager.MockType mockType) {
        this.mockType = mockType;
    }

    public String getModuleName() {
        return this.moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public String getInputSchemaHash() {
        return this.inputSchemaHash;
    }

    public void setInputSchemaHash(String inputSchemaHash) {
        this.inputSchemaHash = inputSchemaHash;
    }

    public String getInputValueHash() {
        return this.inputValueHash;
    }

    public void setInputValueHash(String inputValueHash) {
        this.inputValueHash = inputValueHash;
    }

    public String getOutputValueHash() {
        return this.outputValueHash;
    }

    public void setOutputValueHash(String outputValueHash) {
        this.outputValueHash = outputValueHash;
    }

    public String getOutputSchemaHash() {
        return this.outputSchemaHash;
    }

    public void setOutputSchemaHash(String outputSchemaHash) {
        this.outputSchemaHash = outputSchemaHash;
    }

    public String getDedupHash() {
        return this.dedupHash;
    }

    public void setDedupHash(String dedupHash) {
        this.dedupHash = dedupHash;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isForcedMatch() {
        return this.isForcedMatch;
    }

    public void setForcedMatch(boolean forcedMatch) {
        this.isForcedMatch = forcedMatch;
    }
}
