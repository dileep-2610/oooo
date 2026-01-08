/*
 * Decompiled with CFR 0.152.
 */
package onoark.javaagent.instrumentation.kafkaClients.mock.producerSend;

public class Result {
    private final Object key;
    private final Object value;

    public Result(Object key, Object value) {
        this.key = key;
        this.value = value;
    }

    public Object getKey() {
        return this.key;
    }

    public Object getValue() {
        return this.value;
    }
}

