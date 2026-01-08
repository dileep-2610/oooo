package onoark.javaagent.server.handler;

import java.io.IOException;
import java.lang.reflect.Type;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.mock.entity.HTTPRequestReplayResult;
import onoark.javaagent.mock.helper.InvalidUnicodeRemover;
import onoark.javaagent.mock.helper.MemoryStore;
import onoark.javaagent.server.util.RequestResponseUtil;

public class HttpRequestReplayResultHandler
implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String requestId = exchange.getRequestURI().getPath().split("/")[2];
            if (requestId == null || !requestId.matches("^\\w+::\\d+$")) {
                String response = "Please provide a valid request id in path params.";
                RequestResponseUtil.sendResponse(exchange, response, 400);
                return;
            }
            MemoryStore memoryStore = MemoryStore.getInstance();
            HTTPRequestReplayResult httpRequestReplayResult = memoryStore.getHttpRequestReplayResult(requestId);
            long startTime = System.currentTimeMillis();
            while (System.currentTimeMillis() - startTime < 5000L && (httpRequestReplayResult = memoryStore.getHttpRequestReplayResult(requestId)) == null) {
            }
            Gson gson = new GsonBuilder().registerTypeAdapter((Type)((Object)String.class), new InvalidUnicodeRemover()).create();
            String response = gson.toJson(httpRequestReplayResult);
            RequestResponseUtil.sendResponse(exchange, response, 200);
            memoryStore.deleteHttpRequestReplayResult(requestId);
        }
        catch (Throwable e) {
            String response = "Error occurred while trying to get http request replay results, " + e.getMessage();
            SdkLogger.err(response);
            e.printStackTrace();
            RequestResponseUtil.sendResponse(exchange, response, 500);
        }
    }
}
