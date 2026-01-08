package onoark.javaagent.server.handler;

import java.io.IOException;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import onoark.javaagent.server.entity.AppStatus;
import onoark.javaagent.server.util.RequestResponseUtil;

public class AppReadyTestHandler implements HttpHandler {
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		try {
			AppStatus appStatus = new AppStatus();
			Gson gson = new Gson();
			String response = gson.toJson(appStatus);
			RequestResponseUtil.sendResponse(exchange, response, 200);
		} catch (Throwable e) {
			String response = "Error occurred while getting app status. :: " + e.getMessage();
			RequestResponseUtil.sendResponse(exchange, response, 500);
		}
	}
}
