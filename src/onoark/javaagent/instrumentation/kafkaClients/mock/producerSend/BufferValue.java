/*
 * Decompiled with CFR 0.152.
 */
package onoark.javaagent.instrumentation.kafkaClients.mock.producerSend;

public class BufferValue {
    private final String valueString;
    private final String valueStringEncoding;

    public BufferValue(String valueString, String valueStringEncoding) {
        this.valueString = valueString;
        this.valueStringEncoding = valueStringEncoding;
    }

    public String getValueString() {
        return this.valueString;
    }

    public String getValueStringEncoding() {
        return this.valueStringEncoding;
    }
}

