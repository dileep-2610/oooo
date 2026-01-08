package onoark.javaagent.server.handler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.header.Headers;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.common.record.TimestampType;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaParser;
import onoark.javaagent.instrumentation.kafkaClients.KafkaClientsInstrumentationModule;
import onoark.javaagent.instrumentation.springKafka.helper.ListenerStorage;
import onoark.javaagent.instrumentation.springKafka.mock.entity.ExtraMeta;
import onoark.javaagent.mock.entity.HtMockMemoryMap;
import onoark.javaagent.mock.helper.MemoryStore;
import onoark.javaagent.server.rootmocks.entity.HttpUtils;
import onoark.javaagent.server.rootmocks.entity.KafkaRequestAndMocksPayload;
import onoark.javaagent.server.util.RequestResponseUtil;

public class TestKafkaRequestHandler<K, V> implements HttpHandler {
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		block16: {
			if ("POST".equals(exchange.getRequestMethod())) {
				String requestId = exchange.getRequestURI().getPath().split("/")[2];
				try {
					String line;
					if (requestId == null || !requestId.matches("^\\w+::\\d+$")) {
						String response = "Please provide a valid request id in path params.";
						RequestResponseUtil.sendResponse(exchange, response, 400);
						break block16;
					}
					InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
					BufferedReader br = new BufferedReader(isr);
					StringBuilder requestBody = new StringBuilder();
					while ((line = br.readLine()) != null) {
						requestBody.append(line);
					}
					Gson gson = new Gson();
					KafkaRequestAndMocksPayload payload = (KafkaRequestAndMocksPayload) gson
							.fromJson(requestBody.toString(), new TypeToken<KafkaRequestAndMocksPayload>() {
							}.getType());
					HtMockMemoryMap htMockMemoryMap = HttpUtils.generateMockMapForMemoryStore(payload.getMocks());
					MemoryStore memoryStore = MemoryStore.getInstance();
					memoryStore.setRequestMock(requestId, htMockMemoryMap);
					String iGroupId = payload.getI_groupId();
					String iTopic = payload.getI_topic();
					String key = iGroupId + "::" + iTopic;
					Object listener = ListenerStorage.get(key);
					if (listener == null) {
						for (Map.Entry<String, Object> entry : ListenerStorage.getStorage().entrySet()) {
							String topicPatternStr;
							String regex;
							String storedKey = entry.getKey();
							if (!storedKey.startsWith(iGroupId + "::") || !Pattern
									.matches(regex = (topicPatternStr = storedKey.substring((iGroupId + "::").length()))
											.replace("*", ".*"), iTopic))
								continue;
							listener = entry.getValue();
							break;
						}
					}
					if (listener == null) {
						SdkLogger.err("No consumer for this record");
						RequestResponseUtil.sendResponse(exchange, "No consumer for this record", 500);
						break block16;
					}
					HashMap<TopicPartition, List<ConsumerRecord>> records = new HashMap<TopicPartition, List<ConsumerRecord>>();
					ExtraMeta extraMeta = payload.getIm_extraMeta();
					JsonSchemaParser jsonSchemaParser = new JsonSchemaParser();
					Object messageObject = jsonSchemaParser
							.generateObjectFromJsonSchema(gson.toJson(extraMeta.getRealMessage()));
					TopicPartition topicPartition = new TopicPartition(payload.getI_topic(), payload.getIm_partition());
					ConsumerRecord consumerRecord = new ConsumerRecord(payload.getI_topic(), payload.getIm_partition(),
							Long.parseLong(payload.getI_offset()), Long.parseLong(payload.getI_timestamp()),
							TimestampType.CREATE_TIME, -1, -1, null, messageObject, (Headers) new RecordHeaders(),
							Optional.empty());
					records.put(topicPartition, List.of(consumerRecord));
					ConsumerRecords consumerRecords = new ConsumerRecords(records);
					try {
						Context currentContext = Context.current();
						Context newContext = currentContext.with(KafkaClientsInstrumentationModule.KAFKA_REQUEST_ID,
								requestId);
						Method invokeMethod = listener.getClass().getDeclaredMethod("invokeListener",
								ConsumerRecords.class);
						invokeMethod.setAccessible(true);
						try (Scope scope = newContext.makeCurrent();) {
							invokeMethod.invoke(listener, consumerRecords);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
					RequestResponseUtil.sendResponse(exchange, "Success", 200);
				} catch (Throwable e) {
					String response = "Error occurred while trying to test kafka request ID " + requestId + ": "
							+ e.getMessage();
					SdkLogger.err(response);
					e.printStackTrace();
					RequestResponseUtil.sendResponse(exchange, response, 500);
				}
			}
		}
	}
}
