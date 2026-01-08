package onoark.javaagent.server.rootmocks.entity;

import java.util.List;

import onoark.javaagent.bootstrap.EnumManager;
import onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery.MessageInput;

public class AmqpRequestAndMocksPayload {
	private String i_queue;
	private Object options;
	private MessageInput i_msg;
	private EnumManager.HtAmqpMessageType i_messageType;
	private String im_contentBufferBase64;
	private String htSpanGenerationTimestamp;
	private String timestamp;
	private List<MockArrPayload> mocks;

	public String getI_queue() {
		return this.i_queue;
	}

	public void setI_queue(String i_queue) {
		this.i_queue = i_queue;
	}

	public Object getOptions() {
		return this.options;
	}

	public void setOptions(Object options) {
		this.options = options;
	}

	public MessageInput getI_msg() {
		return this.i_msg;
	}

	public void setI_msg(MessageInput i_msg) {
		this.i_msg = i_msg;
	}

	public EnumManager.HtAmqpMessageType getI_messageType() {
		return this.i_messageType;
	}

	public void setI_messageType(EnumManager.HtAmqpMessageType i_messageType) {
		this.i_messageType = i_messageType;
	}

	public String getIm_contentBufferBase64() {
		return this.im_contentBufferBase64;
	}

	public void setIm_contentBufferBase64(String im_contentBufferBase64) {
		this.im_contentBufferBase64 = im_contentBufferBase64;
	}

	public String getHtSpanGenerationTimestamp() {
		return this.htSpanGenerationTimestamp;
	}

	public void setHtSpanGenerationTimestamp(String htSpanGenerationTimestamp) {
		this.htSpanGenerationTimestamp = htSpanGenerationTimestamp;
	}

	public String getTimestamp() {
		return this.timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	public List<MockArrPayload> getMocks() {
		return this.mocks;
	}

	public void setMocks(List<MockArrPayload> mocks) {
		this.mocks = mocks;
	}
}
