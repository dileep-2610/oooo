/*
 * Decompiled with CFR 0.152.
 */
package onoark.javaagent.instrumentation.kafkaClients.mock.producerSend;

import java.util.HashMap;

public class InputMeta {
	private HashMap<String, HashMap<String, BufferValue>> properties;

	public HashMap<String, HashMap<String, BufferValue>> getProperties() {
		return this.properties;
	}

	public void setProperties(HashMap<String, HashMap<String, BufferValue>> properties) {
		this.properties = properties;
	}
}
