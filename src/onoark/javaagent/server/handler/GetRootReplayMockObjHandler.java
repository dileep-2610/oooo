package onoark.javaagent.server.handler;

import java.io.IOException;
import java.lang.reflect.Type;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.mock.entity.ReplayMockSchemaMap;
import onoark.javaagent.mock.helper.InvalidUnicodeRemover;
import onoark.javaagent.mock.helper.MemoryStore;
import onoark.javaagent.server.util.RequestResponseUtil;

public class GetRootReplayMockObjHandler
implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            if ("GET".equals(exchange.getRequestMethod())) {
                MemoryStore memoryStore = MemoryStore.getInstance();
                ReplayMockSchemaMap rootReplayMock = memoryStore.getRootReplayMock();
                Gson gson = new GsonBuilder().registerTypeAdapter((Type)((Object)String.class), new InvalidUnicodeRemover()).create();
                String response = gson.toJson(rootReplayMock.getHtReplayMockObj());
                RequestResponseUtil.sendResponse(exchange, response, 200);
                memoryStore.deleteRootReplayMock();
            } else {
                exchange.sendResponseHeaders(405, -1L);
            }
        }
        catch (Throwable e) {
            String response = "Error occurred while getting root replay mocks from memory store. :: " + e.getMessage();
            SdkLogger.err(response);
            RequestResponseUtil.sendResponse(exchange, response, 500);
        }
    }
}