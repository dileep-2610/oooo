package onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Envelope;

public class Result {
	private final Envelope envelope;
	private final AMQP.BasicProperties properties;
	private final String consumerTag;

	public Result(Envelope envelope, AMQP.BasicProperties properties, String consumerTag) {
		this.envelope = envelope;
		this.properties = properties;
		this.consumerTag = consumerTag;
	}

	public Envelope getEnvelope() {
		return this.envelope;
	}

	public AMQP.BasicProperties getProperties() {
		return this.properties;
	}

	public String getConsumerTag() {
		return this.consumerTag;
	}
}
