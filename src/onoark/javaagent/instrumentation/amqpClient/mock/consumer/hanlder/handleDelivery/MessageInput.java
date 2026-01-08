package onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery;

import com.rabbitmq.client.AMQP;

public class MessageInput {
	private Object content;
	private MessageFields fields;
	private AMQP.BasicProperties properties;

	public Object getContent() {
		return this.content;
	}

	public void setContent(Object content) {
		this.content = content;
	}

	public MessageFields getFields() {
		return this.fields;
	}

	public void setFields(MessageFields fields) {
		this.fields = fields;
	}

	public AMQP.BasicProperties getProperties() {
		return this.properties;
	}

	public void setProperties(AMQP.BasicProperties properties) {
		this.properties = properties;
	}
}
