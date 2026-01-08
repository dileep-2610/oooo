package onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery;
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.rabbitmq.client.AMQP$BasicProperties
 *  com.rabbitmq.client.Consumer
 *  com.rabbitmq.client.DeliverCallback
 *  com.rabbitmq.client.Delivery
 *  com.rabbitmq.client.Envelope
 */

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Consumer;
import com.rabbitmq.client.DeliverCallback;
import com.rabbitmq.client.Delivery;
import com.rabbitmq.client.Envelope;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import onoark.javaagent.bootstrao.util.StringConstantsUtils;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.bootstrap.hooks.httpDto.ReadableOutput;
import onoark.javaagent.instrumentation.amqpClient.mock.producer.common.OutputMeta;
import onoark.javaagent.mock.entity.AmqpRequestReplayResult;
import onoark.javaagent.mock.entity.HtReplayMockObj;
import onoark.javaagent.mock.entity.ReplayMockSchemaMap;
import onoark.javaagent.mock.helper.MemoryStore;
import onoark.javaagent.mock.helper.OASpanUtils;
import onoark.javaagent.server.rootmocks.entity.AmqpRequestAndMocksPayload;

import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ReplayModeHandler {
    private static final Map<String, Consumer> amqpHandlerMap = new ConcurrentHashMap<String, Consumer>();
    private static final Map<String, DeliverCallback> amqpCallbackMap = new ConcurrentHashMap<String, DeliverCallback>();

    public static void registerAmqpHandler(Consumer handler, String queue) {
        if (amqpHandlerMap.containsKey(queue)) {
            SdkLogger.warn("An AMQP handler for queue " + queue + " is already registered, keeping the last handler.");
        }
        amqpHandlerMap.put(queue, handler);
    }

    public static Consumer getAmqpConsumer(String queue) {
        return amqpHandlerMap.get(queue);
    }

    public static void registerAmqpCallback(DeliverCallback callback, String queue) {
        if (amqpCallbackMap.containsKey(queue)) {
            SdkLogger.warn("An AMQP callback for queue " + queue + " is already registered, keeping the last callback.");
        }
        amqpCallbackMap.put(queue, callback);
    }

    public static DeliverCallback getAmqpCallback(String queue) {
        return amqpCallbackMap.get(queue);
    }

    public static void runAmqpConsumer(Consumer consumer, AmqpRequestAndMocksPayload payload, String requestId) {
        Context context = OASpanUtils.generateCtxWithHtRequestId(requestId);
        try (Scope scope = context.makeCurrent();){
            Result result = ReplayModeHandler.getResult(payload);
            consumer.handleDelivery(result.getConsumerTag(), result.getEnvelope(), result.getProperties(), payload.getI_msg().getContent().toString().getBytes());
            ReplayModeHandler.waitForMessageToProcess();
            ReplayModeHandler.setReplayResult(requestId);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void runAmqpCallback(DeliverCallback callback, AmqpRequestAndMocksPayload payload, String requestId) {
        Context context = OASpanUtils.generateCtxWithHtRequestId(requestId);
        try (Scope scope = context.makeCurrent();){
            Result result = ReplayModeHandler.getResult(payload);
            Delivery delivery = new Delivery(result.getEnvelope(), result.getProperties(), payload.getI_msg().getContent().toString().getBytes());
            callback.handle(result.getConsumerTag(), delivery);
            ReplayModeHandler.waitForMessageToProcess();
            ReplayModeHandler.setReplayResult(requestId);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void waitForMessageToProcess() {
        try {
            String amqpReplayTimeoutInMs = StringConstantsUtils.AMQP_REPLAY_TIMEOUT_IN_MS;
            if (amqpReplayTimeoutInMs == null) {
                Thread.sleep(500L);
            } else {
                Thread.sleep(Integer.parseInt(amqpReplayTimeoutInMs));
            }
        }
        catch (Exception e) {
            SdkLogger.debug("Error while waiting for message to process: " + e.getMessage());
        }
    }

    private static Result getResult(AmqpRequestAndMocksPayload payload) {
        MessageFields fields = payload.getI_msg().getFields();
        Envelope envelope = new Envelope(fields.getDeliveryTag(), fields.isRedeliver(), fields.getExchange(), fields.getRoutingKey());
        AMQP.BasicProperties properties = payload.getI_msg().getProperties();
        String consumerTag = fields.getConsumerTag();
        return new Result(envelope, properties, consumerTag);
    }

    private static void setReplayResult(String requestId) throws NoSuchAlgorithmException {
        MemoryStore memoryStore = MemoryStore.getInstance();
        ReplayMockSchemaMap replayMockSchemaMap = memoryStore.getRequestReplayMock(requestId);
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < 5000L && (replayMockSchemaMap = memoryStore.getRequestReplayMock(requestId)) == null) {
        }
        AmqpClientInstrumentationModule module = new AmqpClientInstrumentationModule();
      //  HandleDeliveryMock mock = new HandleDeliveryMock(module);
       // mock.setRealOutput(new ReadableOutput(), new OutputMeta());
        AmqpRequestReplayResult amqpRequestReplayResult = new AmqpRequestReplayResult();
        if (replayMockSchemaMap == null) {
            amqpRequestReplayResult.setReplayMockSchemaMap(new HashMap<String, Map<String, List<HtReplayMockObj>>>());
        } else {
            amqpRequestReplayResult.setReplayMockSchemaMap(replayMockSchemaMap.getHtReplayMockObj());
        }
        amqpRequestReplayResult.setOutputValueHashWithoutLangType("outputValueHashWithoutLangType");
        memoryStore.setAmqpRequestReplayResult(requestId, amqpRequestReplayResult);
    }
}


