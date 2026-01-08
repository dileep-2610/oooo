/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.kafka.clients.producer.RecordMetadata
 */
package onoark.javaagent.instrumentation.kafkaClients.mock.producerSend;

import org.apache.kafka.clients.producer.RecordMetadata;

public class ReadableOutput {
	private MetaData recordMetadata;

	public MetaData getRecordMetadata() {
		return this.recordMetadata;
	}

	public void setRecordMetadata(MetaData recordMetadata) {
		this.recordMetadata = recordMetadata;
	}

	public void setRecordMetadata(RecordMetadata recordMetadata) {
		this.recordMetadata = new MetaData(recordMetadata.offset(), recordMetadata.timestamp(),
				recordMetadata.serializedKeySize(), recordMetadata.serializedValueSize(), recordMetadata.topic(),
				recordMetadata.partition());
	}
}
