package onoark.javaagent.server.handler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import onoark.javaagent.bootstrao.util.StringConstantsUtils;

public class IsJacocoRunning implements HttpHandler {
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
			String responseJson = String.valueOf(StringConstantsUtils.IS_JACOCO_ENABLED);
			byte[] responseBytes = responseJson.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, responseBytes.length);
			try (OutputStream os = exchange.getResponseBody();) {
				os.write(responseBytes);
			}
		} else {
			exchange.sendResponseHeaders(405, -1L);
		}
	}
}
