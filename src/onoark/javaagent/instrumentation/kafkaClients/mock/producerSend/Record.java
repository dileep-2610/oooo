/*
 * Decompiled with CFR 0.152.
 */
package onoark.javaagent.instrumentation.kafkaClients.mock.producerSend;

import java.util.ArrayList;
import java.util.HashMap;

public class Record {
    private String topic;
    private Integer partition;
    private ArrayList<HashMap<Object, Object>> headers;
    private Object key;
    private Object value;
    private Long timestamp;

    public String getTopic() {
        return this.topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Integer getPartition() {
        return this.partition;
    }

    public void setPartition(Integer partition) {
        this.partition = partition;
    }

    public ArrayList<HashMap<Object, Object>> getHeaders() {
        return this.headers;
    }

    public void setHeaders(ArrayList<HashMap<Object, Object>> headers) {
        this.headers = headers;
    }

    public Object getKey() {
        return this.key;
    }

    public void setKey(Object key) {
        this.key = key;
    }

    public Object getValue() {
        return this.value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public Long getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public Record(String topic, Integer partition, ArrayList<HashMap<Object, Object>> headers, Object key, Object value, Long timestamp) {
        this.topic = topic;
        this.partition = partition;
        this.headers = headers;
        this.key = key;
        this.value = value;
        this.timestamp = timestamp;
    }
}

