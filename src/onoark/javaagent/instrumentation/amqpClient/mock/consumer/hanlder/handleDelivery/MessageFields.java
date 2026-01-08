package onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery;

public class MessageFields {
	private long deliveryTag;
	private boolean redeliver;
	private String exchange;
	private String routingKey;
	private String consumerTag;

	public long getDeliveryTag() {
		return this.deliveryTag;
	}

	public void setDeliveryTag(long deliveryTag) {
		this.deliveryTag = deliveryTag;
	}

	public boolean isRedeliver() {
		return this.redeliver;
	}

	public void setRedeliver(boolean redeliver) {
		this.redeliver = redeliver;
	}

	public String getExchange() {
		return this.exchange;
	}

	public void setExchange(String exchange) {
		this.exchange = exchange;
	}

	public String getRoutingKey() {
		return this.routingKey;
	}

	public void setRoutingKey(String routingKey) {
		this.routingKey = routingKey;
	}

	public String getConsumerTag() {
		return this.consumerTag;
	}

	public void setConsumerTag(String consumerTag) {
		this.consumerTag = consumerTag;
	}
}
