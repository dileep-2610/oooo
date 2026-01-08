package onoark.javaagent.server.handler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import onoark.javaagent.bootstrap.hooks.HooksManager.HooksManager;

import com.google.gson.JsonObject;

public class GetBeforeReplayHooksRegistrationStatus implements HttpHandler {
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
			boolean registered = false;
			try {
				registered = HooksManager.isHttpReplayRequestHookRegistered();
			} catch (ClassNotFoundException e) {
				throw new RuntimeException(e);
			}
			JsonObject responseJson = new JsonObject();
			responseJson.addProperty("isHttpHookRegistered", registered);
			String responseString = responseJson.toString();
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			byte[] responseBytes = responseString.getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(200, responseBytes.length);
			try (OutputStream os = exchange.getResponseBody();) {
				os.write(responseBytes);
			}
		}
		exchange.sendResponseHeaders(405, -1L);
	}
}
