package onoark.javaagent.server.handler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.rabbitmq.client.Consumer;
import com.rabbitmq.client.DeliverCallback;

import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery.ReplayModeHandler;
import onoark.javaagent.mock.entity.HtMockMemoryMap;
import onoark.javaagent.mock.helper.MemoryStore;
import onoark.javaagent.server.rootmocks.entity.AmqpRequestAndMocksPayload;
import onoark.javaagent.server.rootmocks.entity.HttpUtils;
import onoark.javaagent.server.util.RequestResponseUtil;

public class TestAmqpRequestHandler implements HttpHandler {
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if ("POST".equals(exchange.getRequestMethod())) {
			String requestId = exchange.getRequestURI().getPath().split("/")[2];
			try {
				if (requestId == null || !requestId.matches("^\\w+::\\d+$")) {
					String response = "Please provide a valid request id in path params.";
					RequestResponseUtil.sendResponse(exchange, response, 400);
				} else {
					String line;
					InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
					BufferedReader br = new BufferedReader(isr);
					StringBuilder requestBody = new StringBuilder();
					while ((line = br.readLine()) != null) {
						requestBody.append(line);
					}
					Gson gson = new Gson();
					AmqpRequestAndMocksPayload payload = (AmqpRequestAndMocksPayload) gson
							.fromJson(requestBody.toString(), new TypeToken<AmqpRequestAndMocksPayload>() {
							}.getType());
					HtMockMemoryMap htMockMemoryMap = HttpUtils.generateMockMapForMemoryStore(payload.getMocks());
					MemoryStore memoryStore = MemoryStore.getInstance();
					memoryStore.setRequestMock(requestId, htMockMemoryMap);
					Consumer consumer = ReplayModeHandler.getAmqpConsumer(payload.getI_queue());
					if (consumer == null) {
						DeliverCallback callback = ReplayModeHandler.getAmqpCallback(payload.getI_queue());
						if (callback == null) {
							String response = "No consumer found for queue " + payload.getI_queue();
							SdkLogger.err(response);
							RequestResponseUtil.sendResponse(exchange, response, 422);
						} else {
							ReplayModeHandler.runAmqpCallback(callback, payload, requestId);
							RequestResponseUtil.sendResponse(exchange, "Success", 200);
						}
					} else {
						ReplayModeHandler.runAmqpConsumer(consumer, payload, requestId);
						RequestResponseUtil.sendResponse(exchange, "Success", 200);
					}
				}
			} catch (Throwable e) {
				String response = "Error occurred while trying to test amqp request ID " + requestId + ": "
						+ e.getMessage();
				SdkLogger.err(response);
				e.printStackTrace();
				RequestResponseUtil.sendResponse(exchange, response, 500);
			}
		}
	}
}
