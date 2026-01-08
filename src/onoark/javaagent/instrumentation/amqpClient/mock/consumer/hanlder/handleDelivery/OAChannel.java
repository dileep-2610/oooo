//package onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery;
//
//import java.io.IOException;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.concurrent.CompletableFuture;
//import java.util.concurrent.TimeoutException;
//
//import com.rabbitmq.client.AMQP;
//import com.rabbitmq.client.Channel;
//import com.rabbitmq.client.ConfirmCallback;
//import com.rabbitmq.client.ConfirmListener;
//import com.rabbitmq.client.Connection;
//import com.rabbitmq.client.Consumer;
//import com.rabbitmq.client.GetResponse;
//import com.rabbitmq.client.ReturnCallback;
//import com.rabbitmq.client.ReturnListener;
//
//import onoark.javaagent.bootstrao.util.StringConstantsUtils;
//
//public class OAChannel implements Channel {
//	private Channel channel;
//
//	public OAChannel(Channel channel) {
//		this.channel = channel;
//	}
//
//	public OAChannel() {
//	}
//
//	public int getChannelNumber() {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.getChannelNumber() : 0;
//	}
//
//	public Connection getConnection() {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.getConnection() : new OaConnection();
//	}
//
//	public void close() throws IOException, TimeoutException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.close();
//		}
//	}
//
//	public void close(int i, String s2) throws IOException, TimeoutException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.close(i, s2);
//		}
//	}
//
//	public void abort() throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.abort();
//		}
//	}
//
//	public void abort(int i, String s2) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.abort(i, s2);
//		}
//	}
//
//	public void addReturnListener(ReturnListener returnListener) {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.addReturnListener(returnListener);
//		}
//	}
//
//	public ReturnListener addReturnListener(ReturnCallback returnCallback) {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.addReturnListener(returnCallback) : null;
//	}
//
//	public boolean removeReturnListener(ReturnListener returnListener) {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.removeReturnListener(returnListener) : false;
//	}
//
//	public void clearReturnListeners() {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.clearReturnListeners();
//		}
//	}
//
//	public void addConfirmListener(ConfirmListener confirmListener) {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.addConfirmListener(confirmListener);
//		}
//	}
//
//	public ConfirmListener addConfirmListener(ConfirmCallback confirmCallback, ConfirmCallback confirmCallback1) {
//		return StringConstantsUtils.MODE.equals("RECORD")
//				? this.channel.addConfirmListener(confirmCallback, confirmCallback1)
//				: null;
//	}
//
//	public boolean removeConfirmListener(ConfirmListener confirmListener) {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.removeConfirmListener(confirmListener) : false;
//	}
//
//	public void clearConfirmListeners() {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.clearConfirmListeners();
//		}
//	}
//
//	public Consumer getDefaultConsumer() {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.getDefaultConsumer() : null;
//	}
//
//	public void setDefaultConsumer(Consumer consumer) {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.setDefaultConsumer(consumer);
//		}
//	}
//
//	public void basicQos(int i, int i1, boolean b) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.basicQos(i, i1, b);
//			BasicQosMock.recordData(i, i1, b);
//		} else {
//			BasicQosMock.getReplayValue(i, i1, b);
//		}
//	}
//
//	public void basicQos(int i, boolean b) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.basicQos(i, b);
//			BasicQosMock.recordData(i, 0, b);
//		} else {
//			BasicQosMock.getReplayValue(i, 0, b);
//		}
//	}
//
//	public void basicQos(int i) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.basicQos(i);
//			BasicQosMock.recordData(i, 0, false);
//		} else {
//			BasicQosMock.getReplayValue(i, 0, false);
//		}
//	}
//
//	@NotNull
//	private static AMQP.BasicProperties updateProperties(AMQP.BasicProperties basicProperties) {
//		if (basicProperties == null) {
//			basicProperties = new AMQP.BasicProperties();
//		}
//		if (!HtSpanUtils.isRootTraceFn()) {
//			HashMap<String, String> headers = basicProperties.getHeaders();
//			headers = headers == null ? new HashMap<String, String>() : new HashMap(headers);
//			String requestId = Context.current().get(MockConstantsHelper.HT_REQUEST_ID);
//			headers.put(StringConstantsUtils.PARENT_REQUEST_HEADER, requestId);
//			basicProperties = basicProperties.builder().headers(headers).build();
//		}
//		return basicProperties;
//	}
//
//	public void basicPublish(String s2, String s1, AMQP.BasicProperties basicProperties, byte[] bytes)
//			throws IOException {
//		basicProperties = OAChannel.updateProperties(basicProperties);
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			BasicPublishMock.recordData(s2, s1, false, false, basicProperties, bytes);
//			this.channel.basicPublish(s2, s1, basicProperties, bytes);
//		} else {
//			BasicPublishMock.replayValue(s2, s1, false, false, basicProperties, bytes);
//		}
//	}
//
//	public void basicPublish(String s2, String s1, boolean b, AMQP.BasicProperties basicProperties, byte[] bytes)
//			throws IOException {
//		basicProperties = OAChannel.updateProperties(basicProperties);
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			BasicPublishMock.recordData(s2, s1, b, false, basicProperties, bytes);
//			this.channel.basicPublish(s2, s1, b, basicProperties, bytes);
//		} else {
//			BasicPublishMock.replayValue(s2, s1, b, false, basicProperties, bytes);
//		}
//	}
//
//	public void basicPublish(String s2, String s1, boolean b, boolean b1, AMQP.BasicProperties basicProperties,
//			byte[] bytes) throws IOException {
//		basicProperties = OAChannel.updateProperties(basicProperties);
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			BasicPublishMock.recordData(s2, s1, b, b1, basicProperties, bytes);
//			this.channel.basicPublish(s2, s1, b, b1, basicProperties, bytes);
//		} else {
//			BasicPublishMock.replayValue(s2, s1, b, b1, basicProperties, bytes);
//		}
//	}
//
//	public AMQP.Exchange.DeclareOk exchangeDeclare(String s2, String s1) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeclareOk result = this.channel.exchangeDeclare(s2, s1);
//			ExchangeDeclareMock.recordData(s2, s1, false, false, false, null, "exchangeDeclare");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeclareMock.getReplayValue(s2, s1, false,
//				false, false, null, "exchangeDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeclareOk();
//	}
//
//	public AMQP.Exchange.DeclareOk exchangeDeclare(String s2, BuiltinExchangeType builtinExchangeType)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeclareOk result = this.channel.exchangeDeclare(s2, builtinExchangeType);
//			ExchangeDeclareMock.recordData(s2, builtinExchangeType.getType(), false, false, false, null,
//					"exchangeDeclare");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeclareMock.getReplayValue(s2,
//				builtinExchangeType.getType(), false, false, false, null, "exchangeDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeclareOk();
//	}
//
//	public AMQP.Exchange.DeclareOk exchangeDeclare(String s2, String s1, boolean b) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeclareOk result = this.channel.exchangeDeclare(s2, s1, b);
//			ExchangeDeclareMock.recordData(s2, s1, b, false, false, null, "exchangeDeclare");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeclareMock.getReplayValue(s2, s1, b,
//				false, false, null, "exchangeDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeclareOk();
//	}
//
//	public AMQP.Exchange.DeclareOk exchangeDeclare(String s2, BuiltinExchangeType builtinExchangeType, boolean b)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeclareOk result = this.channel.exchangeDeclare(s2, builtinExchangeType, b);
//			ExchangeDeclareMock.recordData(s2, builtinExchangeType.getType(), b, false, false, null, "exchangeDeclare");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeclareMock.getReplayValue(s2,
//				builtinExchangeType.getType(), b, false, false, null, "exchangeDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeclareOk();
//	}
//
//	public AMQP.Exchange.DeclareOk exchangeDeclare(String s2, String s1, boolean b, boolean b1, Map<String, Object> map)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeclareOk result = this.channel.exchangeDeclare(s2, s1, b, b1, map);
//			ExchangeDeclareMock.recordData(s2, s1, b, b1, false, map, "exchangeDeclare");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeclareMock.getReplayValue(s2, s1, b, b1,
//				false, map, "exchangeDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeclareOk();
//	}
//
//	public AMQP.Exchange.DeclareOk exchangeDeclare(String s2, BuiltinExchangeType builtinExchangeType, boolean b,
//			boolean b1, Map<String, Object> map) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeclareOk result = this.channel.exchangeDeclare(s2, builtinExchangeType, b, b1, map);
//			ExchangeDeclareMock.recordData(s2, builtinExchangeType.getType(), b, b1, false, map, "exchangeDeclare");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeclareMock.getReplayValue(s2,
//				builtinExchangeType.getType(), b, b1, false, map, "exchangeDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeclareOk();
//	}
//
//	public AMQP.Exchange.DeclareOk exchangeDeclare(String s2, String s1, boolean b, boolean b1, boolean b2,
//			Map<String, Object> map) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeclareOk result = this.channel.exchangeDeclare(s2, s1, b, b1, b2, map);
//			ExchangeDeclareMock.recordData(s2, s1, b, b1, b2, map, "exchangeDeclare");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeclareMock.getReplayValue(s2, s1, b, b1,
//				b2, map, "exchangeDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeclareOk();
//	}
//
//	public AMQP.Exchange.DeclareOk exchangeDeclare(String s2, BuiltinExchangeType builtinExchangeType, boolean b,
//			boolean b1, boolean b2, Map<String, Object> map) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeclareOk result = this.channel.exchangeDeclare(s2, builtinExchangeType, b, b1, b2, map);
//			ExchangeDeclareMock.recordData(s2, builtinExchangeType.getType(), b, b1, b2, map, "exchangeDeclare");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeclareMock.getReplayValue(s2,
//				builtinExchangeType.getType(), b, b1, b2, map, "exchangeDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeclareOk();
//	}
//
//	public void exchangeDeclareNoWait(String s2, String s1, boolean b, boolean b1, boolean b2, Map<String, Object> map)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.exchangeDeclareNoWait(s2, s1, b, b1, b2, map);
//			ExchangeDeclareMock.recordData(s2, s1, b, b1, b2, map, "exchangeDeclareNoWait");
//		} else {
//			ExchangeDeclareMock.getReplayValue(s2, s1, b, b1, b2, map, "exchangeDeclareNoWait");
//		}
//	}
//
//	public void exchangeDeclareNoWait(String s2, BuiltinExchangeType builtinExchangeType, boolean b, boolean b1,
//			boolean b2, Map<String, Object> map) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.exchangeDeclareNoWait(s2, builtinExchangeType, b, b1, b2, map);
//			ExchangeDeclareMock.recordData(s2, builtinExchangeType.getType(), b, b1, b2, map, "exchangeDeclareNoWait");
//		} else {
//			ExchangeDeclareMock.getReplayValue(s2, builtinExchangeType.getType(), b, b1, b2, map,
//					"exchangeDeclareNoWait");
//		}
//	}
//
//	public AMQP.Exchange.DeclareOk exchangeDeclarePassive(String s2) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeclareOk result = this.channel.exchangeDeclarePassive(s2);
//			ExchangeDeclareMock.recordData(s2, null, false, false, false, null, "exchangeDeclarePassive");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeclareMock.getReplayValue(s2, null, false,
//				false, false, null, "exchangeDeclarePassive");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeclareOk();
//	}
//
//	public AMQP.Exchange.DeleteOk exchangeDelete(String s2, boolean b) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeleteOk result = this.channel.exchangeDelete(s2, b);
//			ExchangeDeleteMock.recordData(s2, b, "exchangeDelete");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeleteMock.replayData(s2, b,
//				"exchangeDelete");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeleteOk();
//	}
//
//	public void exchangeDeleteNoWait(String s2, boolean b) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.exchangeDeleteNoWait(s2, b);
//			ExchangeDeleteMock.recordData(s2, b, "exchangeDeleteNoWait");
//		} else {
//			ExchangeDeleteMock.replayData(s2, b, "exchangeDeleteNoWait");
//		}
//	}
//
//	public AMQP.Exchange.DeleteOk exchangeDelete(String s2) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.DeleteOk result = this.channel.exchangeDelete(s2);
//			ExchangeDeleteMock.recordData(s2, false, "exchangeDelete");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeDeleteMock.replayData(s2, false,
//				"exchangeDelete");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeDeleteOk();
//	}
//
//	public AMQP.Exchange.BindOk exchangeBind(String s2, String s1, String s22) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.BindOk result = this.channel.exchangeBind(s2, s1, s22);
//			ExchangeBindUnbindMock.recordData(s2, s1, s22, null, "exchangeBind");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeBindUnbindMock.replayData(s2, s1, s22,
//				null, "exchangeBind");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeBindOk();
//	}
//
//	public AMQP.Exchange.BindOk exchangeBind(String s2, String s1, String s22, Map<String, Object> map)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.BindOk result = this.channel.exchangeBind(s2, s1, s22, map);
//			ExchangeBindUnbindMock.recordData(s2, s1, s22, map, "exchangeBind");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeBindUnbindMock.replayData(s2, s1, s22, map,
//				"exchangeBind");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeBindOk();
//	}
//
//	public void exchangeBindNoWait(String s2, String s1, String s22, Map<String, Object> map) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.exchangeBindNoWait(s2, s1, s22, map);
//			ExchangeBindUnbindMock.recordData(s2, s1, s22, map, "exchangeBindNoWait");
//		} else {
//			ExchangeBindUnbindMock.replayData(s2, s1, s22, map, "exchangeBindNoWait");
//		}
//	}
//
//	public AMQP.Exchange.UnbindOk exchangeUnbind(String s2, String s1, String s22) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.UnbindOk result = this.channel.exchangeUnbind(s2, s1, s22);
//			ExchangeBindUnbindMock.recordData(s2, s1, s22, null, "exchangeUnbind");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeBindUnbindMock.replayData(s2, s1, s22,
//				null, "exchangeUnbind");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeUnbindOk();
//	}
//
//	public AMQP.Exchange.UnbindOk exchangeUnbind(String s2, String s1, String s22, Map<String, Object> map)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Exchange.UnbindOk result = this.channel.exchangeUnbind(s2, s1, s22, map);
//			ExchangeBindUnbindMock.recordData(s2, s1, s22, map, "exchangeUnbind");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = ExchangeBindUnbindMock.replayData(s2, s1, s22, map,
//				"exchangeUnbind");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getExchangeUnbindOk();
//	}
//
//	public void exchangeUnbindNoWait(String s2, String s1, String s22, Map<String, Object> map) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.exchangeUnbindNoWait(s2, s1, s22, map);
//			ExchangeBindUnbindMock.recordData(s2, s1, s22, map, "exchangeUnbindNoWait");
//		} else {
//			ExchangeBindUnbindMock.replayData(s2, s1, s22, map, "exchangeUnbindNoWait");
//		}
//	}
//
//	public AMQP.Queue.DeclareOk queueDeclare() throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.DeclareOk result = this.channel.queueDeclare();
//			QueueDeclareMock.recordData("", false, true, true, null, "queueDeclare", result);
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueueDeclareMock.replayValue("", false, true, true,
//				null, "queueDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDeclare.entity.ReadableOutput output = (hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDeclare.entity.ReadableOutput) replayValue
//				.getOutput();
//		return CustomResponse.getDeclareOk(output);
//	}
//
//	public AMQP.Queue.DeclareOk queueDeclare(String s2, boolean b, boolean b1, boolean b2, Map<String, Object> map)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.DeclareOk result = this.channel.queueDeclare(s2, b, b1, b2, map);
//			QueueDeclareMock.recordData(s2, b, b1, b2, map, "queueDeclare", result);
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueueDeclareMock.replayValue(s2, b, b1, b2, map,
//				"queueDeclare");
//		if (replayValue == null) {
//			return null;
//		}
//		hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDeclare.entity.ReadableOutput output = (hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDeclare.entity.ReadableOutput) replayValue
//				.getOutput();
//		return CustomResponse.getDeclareOk(output);
//	}
//
//	public void queueDeclareNoWait(String s2, boolean b, boolean b1, boolean b2, Map<String, Object> map)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			QueueDeclareMock.recordData(s2, b, b1, b2, map, "queueDeclareNoWait", null);
//			this.channel.queueDeclareNoWait(s2, b, b1, b2, map);
//		} else {
//			QueueDeclareMock.replayValue(s2, b, b1, b2, map, "queueDeclareNoWait");
//		}
//	}
//
//	public AMQP.Queue.DeclareOk queueDeclarePassive(String s2) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.DeclareOk result = this.channel.queueDeclarePassive(s2);
//			QueueDeclareMock.recordData(s2, false, false, false, null, "queueDeclarePassive", result);
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueueDeclareMock.replayValue(s2, false, false,
//				false, null, "queueDeclarePassive");
//		if (replayValue == null) {
//			return null;
//		}
//		hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDeclare.entity.ReadableOutput output = (hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDeclare.entity.ReadableOutput) replayValue
//				.getOutput();
//		return CustomResponse.getDeclareOk(output);
//	}
//
//	public AMQP.Queue.DeleteOk queueDelete(String s2) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.DeleteOk result = this.channel.queueDelete(s2);
//			QueueDeleteMock.recordData(s2, false, false, "queueDelete", result);
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueueDeleteMock.replayValue(s2, false, false,
//				"queueDelete");
//		if (replayValue == null) {
//			return null;
//		}
//		hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDelete.entity.ReadableOutput output = (hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDelete.entity.ReadableOutput) replayValue
//				.getOutput();
//		return CustomResponse.getDeleteOk(output);
//	}
//
//	public AMQP.Queue.DeleteOk queueDelete(String s2, boolean b, boolean b1) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.DeleteOk result = this.channel.queueDelete(s2, b, b1);
//			QueueDeleteMock.recordData(s2, b, b1, "queueDelete", result);
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueueDeleteMock.replayValue(s2, b, b1,
//				"queueDelete");
//		if (replayValue == null) {
//			return null;
//		}
//		hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDelete.entity.ReadableOutput output = (hypertest.javaagent.instrumentation.amqpClient.mock.producer.queueDelete.entity.ReadableOutput) replayValue
//				.getOutput();
//		return CustomResponse.getDeleteOk(output);
//	}
//
//	public void queueDeleteNoWait(String s2, boolean b, boolean b1) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.queueDeleteNoWait(s2, b, b1);
//			QueueDeleteMock.recordData(s2, b, b1, "queueDeleteNoWait", null);
//		} else {
//			QueueDeleteMock.replayValue(s2, b, b1, "queueDeleteNoWait");
//		}
//	}
//
//	public AMQP.Queue.BindOk queueBind(String s2, String s1, String s22) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.BindOk result = this.channel.queueBind(s2, s1, s22);
//			QueueBindUnbindMock.recordData(s2, s1, s22, null, "queueBind");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueueBindUnbindMock.getReplayValue(s2, s1, s22,
//				null, "queueBind");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getBindOk();
//	}
//
//	public AMQP.Queue.BindOk queueBind(String s2, String s1, String s22, Map<String, Object> map) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.BindOk result = this.channel.queueBind(s2, s1, s22, map);
//			QueueBindUnbindMock.recordData(s2, s1, s22, map, "queueBind");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueueBindUnbindMock.getReplayValue(s2, s1, s22,
//				map, "queueBind");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getBindOk();
//	}
//
//	public void queueBindNoWait(String s2, String s1, String s22, Map<String, Object> map) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.queueBindNoWait(s2, s1, s22, map);
//			QueueBindUnbindMock.recordData(s2, s1, s22, map, "queueBindNoWait");
//		} else {
//			QueueBindUnbindMock.getReplayValue(s2, s1, s22, map, "queueBindNoWait");
//		}
//	}
//
//	public AMQP.Queue.UnbindOk queueUnbind(String s2, String s1, String s22) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.UnbindOk result = this.channel.queueUnbind(s2, s1, s22);
//			QueueBindUnbindMock.recordData(s2, s1, s22, null, "queueUnbind");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueueBindUnbindMock.getReplayValue(s2, s1, s22,
//				null, "queueUnbind");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getUnbindOk();
//	}
//
//	public AMQP.Queue.UnbindOk queueUnbind(String s2, String s1, String s22, Map<String, Object> map)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.UnbindOk result = this.channel.queueUnbind(s2, s1, s22, map);
//			QueueBindUnbindMock.recordData(s2, s1, s22, map, "queueUnbind");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueueBindUnbindMock.getReplayValue(s2, s1, s22,
//				map, "queueUnbind");
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getUnbindOk();
//	}
//
//	public AMQP.Queue.PurgeOk queuePurge(String s2) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			AMQP.Queue.PurgeOk result = this.channel.queuePurge(s2);
//			QueuePurgeMock.recordData(s2, result);
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = QueuePurgeMock.getReplayValue(s2, null);
//		if (replayValue == null) {
//			return null;
//		}
//		hypertest.javaagent.instrumentation.amqpClient.mock.producer.queuePurge.entity.ReadableOutput output = (hypertest.javaagent.instrumentation.amqpClient.mock.producer.queuePurge.entity.ReadableOutput) replayValue
//				.getOutput();
//		return CustomResponse.getPurgeOk(output);
//	}
//
//	public GetResponse basicGet(String s2, boolean b) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			GetResponse result = this.channel.basicGet(s2, b);
//			BasicGetMock.recordData(s2, b, result);
//			return result;
//		}
//		return BasicGetMock.replayData(s2, b);
//	}
//
//	public void basicAck(long l, boolean b) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.basicAck(l, b);
//			BasicAckMock.recordData(l, b);
//		} else {
//			BasicAckMock.replayData(l, b);
//		}
//	}
//
//	public void basicNack(long l, boolean b, boolean b1) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.basicNack(l, b, b1);
//			BasicNackMock.recordData(l, b, b1);
//		} else {
//			BasicNackMock.getReplayValue(l, b, b1);
//		}
//	}
//
//	public void basicReject(long l, boolean b) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.basicReject(l, b);
//			BasicRejectMock.recordData(l, b);
//		} else {
//			BasicRejectMock.replayData(l, b);
//		}
//	}
//
//	public String basicConsume(String s2, Consumer consumer) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtConsumer htConsumer = new HtConsumer(consumer, s2);
//			String result = this.channel.basicConsume(s2, (Consumer) htConsumer);
//			BasicConsumeMock.recordData(s2, "", false, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpHandler(consumer, s2);
//		return BasicConsumeMock.replayData(s2, "", false, false, false, null);
//	}
//
//	public String basicConsume(String s2, DeliverCallback deliverCallback, CancelCallback cancelCallback)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, (DeliverCallback) htDeliverCallback, cancelCallback);
//			BasicConsumeMock.recordData(s2, "", false, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, "", false, false, false, null);
//	}
//
//	public String basicConsume(String s2, DeliverCallback deliverCallback,
//			ConsumerShutdownSignalCallback consumerShutdownSignalCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, (DeliverCallback) htDeliverCallback,
//					consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, "", false, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, "", false, false, false, null);
//	}
//
//	public String basicConsume(String s2, DeliverCallback deliverCallback, CancelCallback cancelCallback,
//			ConsumerShutdownSignalCallback consumerShutdownSignalCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, (DeliverCallback) htDeliverCallback, cancelCallback,
//					consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, "", false, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, "", false, false, false, null);
//	}
//
//	public String basicConsume(String s2, boolean b, Consumer consumer) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtConsumer htConsumer = new HtConsumer(consumer, s2);
//			String result = this.channel.basicConsume(s2, b, (Consumer) htConsumer);
//			BasicConsumeMock.recordData(s2, "", b, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpHandler(consumer, s2);
//		return BasicConsumeMock.replayData(s2, "", b, false, false, null);
//	}
//
//	public String basicConsume(String s2, boolean b, DeliverCallback deliverCallback, CancelCallback cancelCallback)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, (DeliverCallback) htDeliverCallback, cancelCallback);
//			BasicConsumeMock.recordData(s2, "", b, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, "", b, false, false, null);
//	}
//
//	public String basicConsume(String s2, boolean b, DeliverCallback deliverCallback,
//			ConsumerShutdownSignalCallback consumerShutdownSignalCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, (DeliverCallback) htDeliverCallback,
//					consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, "", b, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, "", b, false, false, null);
//	}
//
//	public String basicConsume(String s2, boolean b, DeliverCallback deliverCallback, CancelCallback cancelCallback,
//			ConsumerShutdownSignalCallback consumerShutdownSignalCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, (DeliverCallback) htDeliverCallback, cancelCallback,
//					consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, "", b, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, "", b, false, false, null);
//	}
//
//	public String basicConsume(String s2, boolean b, Map<String, Object> map, Consumer consumer) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtConsumer htConsumer = new HtConsumer(consumer, s2);
//			String result = this.channel.basicConsume(s2, b, map, (Consumer) htConsumer);
//			BasicConsumeMock.recordData(s2, "", b, false, false, map, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpHandler(consumer, s2);
//		return BasicConsumeMock.replayData(s2, "", b, false, false, map);
//	}
//
//	public String basicConsume(String s2, boolean b, Map<String, Object> map, DeliverCallback deliverCallback,
//			CancelCallback cancelCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, map, (DeliverCallback) htDeliverCallback, cancelCallback);
//			BasicConsumeMock.recordData(s2, "", b, false, false, map, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, "", b, false, false, map);
//	}
//
//	public String basicConsume(String s2, boolean b, Map<String, Object> map, DeliverCallback deliverCallback,
//			ConsumerShutdownSignalCallback consumerShutdownSignalCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, map, (DeliverCallback) htDeliverCallback,
//					consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, "", b, false, false, map, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, "", b, false, false, map);
//	}
//
//	public String basicConsume(String s2, boolean b, Map<String, Object> map, DeliverCallback deliverCallback,
//			CancelCallback cancelCallback, ConsumerShutdownSignalCallback consumerShutdownSignalCallback)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, map, (DeliverCallback) htDeliverCallback, cancelCallback,
//					consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, "", b, false, false, map, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, "", b, false, false, map);
//	}
//
//	public String basicConsume(String s2, boolean b, String s1, Consumer consumer) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtConsumer htConsumer = new HtConsumer(consumer, s2);
//			String result = this.channel.basicConsume(s2, b, s1, (Consumer) htConsumer);
//			BasicConsumeMock.recordData(s2, s1, b, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpHandler(consumer, s2);
//		return BasicConsumeMock.replayData(s2, s1, b, false, false, null);
//	}
//
//	public String basicConsume(String s2, boolean b, String s1, DeliverCallback deliverCallback,
//			CancelCallback cancelCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, s1, (DeliverCallback) htDeliverCallback, cancelCallback);
//			BasicConsumeMock.recordData(s2, s1, b, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, s1, b, false, false, null);
//	}
//
//	public String basicConsume(String s2, boolean b, String s1, DeliverCallback deliverCallback,
//			ConsumerShutdownSignalCallback consumerShutdownSignalCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, s1, (DeliverCallback) htDeliverCallback,
//					consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, s1, b, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, s1, b, false, false, null);
//	}
//
//	public String basicConsume(String s2, boolean b, String s1, DeliverCallback deliverCallback,
//			CancelCallback cancelCallback, ConsumerShutdownSignalCallback consumerShutdownSignalCallback)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, s1, (DeliverCallback) htDeliverCallback, cancelCallback,
//					consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, s1, b, false, false, null, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, s1, b, false, false, null);
//	}
//
//	public String basicConsume(String s2, boolean b, String s1, boolean b1, boolean b2, Map<String, Object> map,
//			Consumer consumer) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtConsumer htConsumer = new HtConsumer(consumer, s2);
//			String result = this.channel.basicConsume(s2, b, s1, b1, b2, map, (Consumer) htConsumer);
//			BasicConsumeMock.recordData(s2, s1, b, b1, b2, map, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpHandler(consumer, s2);
//		return BasicConsumeMock.replayData(s2, s1, b, b1, b2, map);
//	}
//
//	public String basicConsume(String s2, boolean b, String s1, boolean b1, boolean b2, Map<String, Object> map,
//			DeliverCallback deliverCallback, CancelCallback cancelCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, s1, b1, b2, map, (DeliverCallback) htDeliverCallback,
//					cancelCallback);
//			BasicConsumeMock.recordData(s2, s1, b, b1, b2, map, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, s1, b, b1, b2, map);
//	}
//
//	public String basicConsume(String s2, boolean b, String s1, boolean b1, boolean b2, Map<String, Object> map,
//			DeliverCallback deliverCallback, ConsumerShutdownSignalCallback consumerShutdownSignalCallback)
//			throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, s1, b1, b2, map, (DeliverCallback) htDeliverCallback,
//					consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, s1, b, b1, b2, map, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, s1, b, b1, b2, map);
//	}
//
//	public String basicConsume(String s2, boolean b, String s1, boolean b1, boolean b2, Map<String, Object> map,
//			DeliverCallback deliverCallback, CancelCallback cancelCallback,
//			ConsumerShutdownSignalCallback consumerShutdownSignalCallback) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			HtDeliverCallback htDeliverCallback = new HtDeliverCallback(deliverCallback, s2);
//			String result = this.channel.basicConsume(s2, b, s1, b1, b2, map, (DeliverCallback) htDeliverCallback,
//					cancelCallback, consumerShutdownSignalCallback);
//			BasicConsumeMock.recordData(s2, s1, b, b1, b2, map, result);
//			return result;
//		}
//		ReplayModeHandler.registerAmqpCallback(deliverCallback, s2);
//		return BasicConsumeMock.replayData(s2, s1, b, b1, b2, map);
//	}
//
//	public void basicCancel(String s2) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.basicCancel(s2);
//			BasicCancelMock.recordData(s2);
//		} else {
//			BasicCancelMock.replayData(s2);
//		}
//	}
//
//	public AMQP.Basic.RecoverOk basicRecover() throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			BasicRecoverMock.recordData(null);
//			return this.channel.basicRecover();
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = BasicRecoverMock.replayData(null);
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getRecoverOk();
//	}
//
//	public AMQP.Basic.RecoverOk basicRecover(boolean b) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			BasicRecoverMock.recordData(b);
//			return this.channel.basicRecover(b);
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = BasicRecoverMock.replayData(b);
//		if (replayValue == null) {
//			return null;
//		}
//		return CustomResponse.getRecoverOk();
//	}
//
//	public AMQP.Tx.SelectOk txSelect() throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			TransactionMock.recordData("txSelect");
//			return this.channel.txSelect();
//		}
//		TransactionMock.replayData("txSelect");
//		return CustomResponse.getTransactionSelectOk();
//	}
//
//	public AMQP.Tx.CommitOk txCommit() throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			TransactionMock.recordData("txCommit");
//			return this.channel.txCommit();
//		}
//		TransactionMock.replayData("txCommit");
//		return CustomResponse.getTransactionCommitOk();
//	}
//
//	public AMQP.Tx.RollbackOk txRollback() throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			TransactionMock.recordData("txRollback");
//			return this.channel.txRollback();
//		}
//		TransactionMock.replayData("txRollback");
//		return CustomResponse.getTransactionRollbackOk();
//	}
//
//	public AMQP.Confirm.SelectOk confirmSelect() throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			TransactionMock.recordData("confirmSelect");
//			return this.channel.confirmSelect();
//		}
//		TransactionMock.replayData("confirmSelect");
//		return CustomResponse.getConfirmSelectOk();
//	}
//
//	public long getNextPublishSeqNo() {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.getNextPublishSeqNo() : 0L;
//	}
//
//	public boolean waitForConfirms() throws InterruptedException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			boolean result = this.channel.waitForConfirms();
//			WaitMock.recordData(null, result, "waitForConfirms");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = WaitMock.getReplayValue(null, "waitForConfirms");
//		if (replayValue == null) {
//			return false;
//		}
//		ReadableOutput output = (ReadableOutput) replayValue.getOutput();
//		return output.isConfirmed();
//	}
//
//	public boolean waitForConfirms(long l) throws InterruptedException, TimeoutException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			boolean result = this.channel.waitForConfirms(l);
//			WaitMock.recordData(l, result, "waitForConfirms");
//			return result;
//		}
//		InstrumentationMockReplayValue<Object, Object> replayValue = WaitMock.getReplayValue(l, "waitForConfirms");
//		if (replayValue == null) {
//			return false;
//		}
//		ReadableOutput output = (ReadableOutput) replayValue.getOutput();
//		return output.isConfirmed();
//	}
//
//	public void waitForConfirmsOrDie() throws IOException, InterruptedException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.waitForConfirmsOrDie();
//			WaitMock.recordData(null, null, "waitForConfirmsOrDie");
//		} else {
//			WaitMock.getReplayValue(null, "waitForConfirmsOrDie");
//		}
//	}
//
//	public void waitForConfirmsOrDie(long l) throws IOException, InterruptedException, TimeoutException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.waitForConfirmsOrDie(l);
//			WaitMock.recordData(l, null, "waitForConfirmsOrDie");
//		} else {
//			WaitMock.getReplayValue(l, "waitForConfirmsOrDie");
//		}
//	}
//
//	public void asyncRpc(Method method) throws IOException {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.asyncRpc(method);
//		}
//	}
//
//	public Command rpc(Method method) throws IOException {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.rpc(method) : null;
//	}
//
//	public long messageCount(String s2) throws IOException {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.messageCount(s2) : 0L;
//	}
//
//	public long consumerCount(String s2) throws IOException {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.consumerCount(s2) : 0L;
//	}
//
//	public CompletableFuture<Command> asyncCompletableRpc(Method method) throws IOException {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.asyncCompletableRpc(method) : null;
//	}
//
//	public void addShutdownListener(ShutdownListener shutdownListener) {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.addShutdownListener(shutdownListener);
//		}
//	}
//
//	public void removeShutdownListener(ShutdownListener shutdownListener) {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.removeShutdownListener(shutdownListener);
//		}
//	}
//
//	public ShutdownSignalException getCloseReason() {
//		return StringConstantsUtils.MODE.equals("RECORD") ? this.channel.getCloseReason() : null;
//	}
//
//	public void notifyListeners() {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			this.channel.notifyListeners();
//		}
//	}
//
//	public boolean isOpen() {
//		if (StringConstantsUtils.MODE.equals("RECORD")) {
//			return this.channel.isOpen();
//		}
//		return true;
//	}
//}
