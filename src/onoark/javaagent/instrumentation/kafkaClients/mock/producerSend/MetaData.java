/*
 * Decompiled with CFR 0.152.
 */
package onoark.javaagent.instrumentation.kafkaClients.mock.producerSend;

public class MetaData {
    private long offset;
    private long timestamp;
    private int serializedKeySize;
    private int serializedValueSize;
    private String topic;
    private int partition;

    public MetaData(long offset, long timestamp, int serializedKeySize, int serializedValueSize, String topic, int partition) {
        this.offset = offset;
        this.timestamp = timestamp;
        this.serializedKeySize = serializedKeySize;
        this.serializedValueSize = serializedValueSize;
        this.topic = topic;
        this.partition = partition;
    }

    public long getOffset() {
        return this.offset;
    }

    public void setOffset(long offset) {
        this.offset = offset;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public int getSerializedKeySize() {
        return this.serializedKeySize;
    }

    public void setSerializedKeySize(int serializedKeySize) {
        this.serializedKeySize = serializedKeySize;
    }

    public int getSerializedValueSize() {
        return this.serializedValueSize;
    }

    public void setSerializedValueSize(int serializedValueSize) {
        this.serializedValueSize = serializedValueSize;
    }

    public String getTopic() {
        return this.topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public int getPartition() {
        return this.partition;
    }

    public void setPartition(int partition) {
        this.partition = partition;
    }
}

