package onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery;

import java.io.IOException;
import java.net.InetAddress;
import java.util.Map;

import com.google.gson.internal.LinkedTreeMap;
import com.rabbitmq.client.BlockedCallback;
import com.rabbitmq.client.BlockedListener;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ExceptionHandler;
import com.rabbitmq.client.ShutdownListener;
import com.rabbitmq.client.ShutdownSignalException;
import com.rabbitmq.client.UnblockedCallback;

import onoark.javaagent.bootstrao.util.StringConstantsUtils;

public class OaConnection implements Connection {
	private Connection connection;

	public OaConnection(Connection connection) {
		this.connection = connection;
	}

	public OaConnection() {
	}

	public InetAddress getAddress() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getAddress();
		}
		return null;
	}

	public int getPort() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getPort();
		}
		return 0;
	}

	public int getChannelMax() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getChannelMax();
		}
		return 0;
	}

	public int getFrameMax() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getFrameMax();
		}
		return 0;
	}

	public int getHeartbeat() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getHeartbeat();
		}
		return 0;
	}

	public Map<String, Object> getClientProperties() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getClientProperties();
		}
		LinkedTreeMap<String, Object> defaultClientProps = new LinkedTreeMap<String, Object>();
		defaultClientProps.put("product", "RabbitMQ Java Client");
		defaultClientProps.put("version", "5.15.0");
		defaultClientProps.put("platform", "Java");
		defaultClientProps.put("information", "Default client properties for replay");
		return defaultClientProps;
	}

	public String getClientProvidedName() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getClientProvidedName();
		}
		return null;
	}

	public Map<String, Object> getServerProperties() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getServerProperties();
		}
		LinkedTreeMap<String, Object> defaultServerProps = new LinkedTreeMap<String, Object>();
		defaultServerProps.put("version", "3.11.0");
		defaultServerProps.put("product", "RabbitMQ");
		defaultServerProps.put("copyright", "Copyright (c) 2007-2023 VMware, Inc.");
		defaultServerProps.put("platform", "Erlang/OTP");
		return defaultServerProps;
	}

//	public Channel createChannel() throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			return (Channel) new OAChannel(this.connection.createChannel());
//		}
//		return (Channel) new OAChannel();
//	}
//
//	public Channel createChannel(int i) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			return (Channel) new OAChannel(this.connection.createChannel(i));
//		}
//		return (Channel) new OAChannel();
//	}

	public void close() throws IOException {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.close();
		}
	}

	public void close(int i, String s2) throws IOException {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.close(i, s2);
		}
	}

	public void close(int i) throws IOException {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.close(i);
		}
	}

	public void close(int i, String s2, int i1) throws IOException {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.close(i, s2, i1);
		}
	}

	public void abort() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.abort();
		}
	}

	public void abort(int i, String s2) {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.abort(i, s2);
		}
	}

	public void abort(int i) {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.abort(i);
		}
	}

	public void abort(int i, String s2, int i1) {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.abort(i, s2, i1);
		}
	}

	public void addBlockedListener(BlockedListener blockedListener) {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.addBlockedListener(blockedListener);
		}
	}

	public BlockedListener addBlockedListener(BlockedCallback blockedCallback, UnblockedCallback unblockedCallback) {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.addBlockedListener(blockedCallback, unblockedCallback);
		}
		return null;
	}

	public boolean removeBlockedListener(BlockedListener blockedListener) {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.removeBlockedListener(blockedListener);
		}
		return false;
	}

	public void clearBlockedListeners() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.clearBlockedListeners();
		}
	}

	public ExceptionHandler getExceptionHandler() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getExceptionHandler();
		}
		return null;
	}

	public String getId() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getId();
		}
		return null;
	}

	public void setId(String s2) {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.setId(s2);
		}
	}

	public void addShutdownListener(ShutdownListener shutdownListener) {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.addShutdownListener(shutdownListener);
		}
	}

	public void removeShutdownListener(ShutdownListener shutdownListener) {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.removeShutdownListener(shutdownListener);
		}
	}

	public ShutdownSignalException getCloseReason() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.getCloseReason();
		}
		return null;
	}

	public void notifyListeners() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			this.connection.notifyListeners();
		}
	}

	public boolean isOpen() {
		if (StringConstantsUtils.MODE.equals("RECORD")) {
			return this.connection.isOpen();
		}
		return true;
	}

	@Override
	public Channel createChannel() throws IOException {
		return null;
	}

	@Override
	public Channel createChannel(int arg0) throws IOException {
		return null;
	}
}
