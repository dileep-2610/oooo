package onoark.javaagent.mock.entity;

public class HtMockMemoryObj {
    private String id;
    private String isUsed;
    private long timestamp;
    private String inputSchemaHash;
    private String inputValueHash;
    private String outputValueHash;
    private String outputSchemaHash;
    private InstrumentationMockObj mockObj;
    private InstrumentationMockSchema mockSchema;

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIsUsed() {
        return this.isUsed;
    }

    public void setIsUsed(String isUsed) {
        this.isUsed = isUsed;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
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

    public InstrumentationMockObj getMockObj() {
        return this.mockObj;
    }

    public void setMockObj(InstrumentationMockObj mockObj) {
        this.mockObj = mockObj;
    }

    public InstrumentationMockSchema getMockSchema() {
        return this.mockSchema;
    }

    public void setMockSchema(InstrumentationMockSchema mockSchema) {
        this.mockSchema = mockSchema;
    }
}
