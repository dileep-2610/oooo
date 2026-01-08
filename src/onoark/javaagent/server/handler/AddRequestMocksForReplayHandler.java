package onoark.javaagent.server.handler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.mock.entity.HtMockMemoryMap;
import onoark.javaagent.mock.helper.MemoryStore;
import onoark.javaagent.server.rootmocks.entity.AddRequestMocksForReplayPayload;
import onoark.javaagent.server.rootmocks.entity.HttpUtils;
import onoark.javaagent.server.util.RequestResponseUtil;

public class AddRequestMocksForReplayHandler
implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            String requestId = exchange.getRequestURI().getPath().split("/")[2];
            if (requestId == null || !requestId.matches("^\\w+::\\d+$")) {
                String response = "Please provide a valid request id in path params.";
                RequestResponseUtil.sendResponse(exchange, response, 400);
                return;
            }
            try {
                String line;
                InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
                BufferedReader br = new BufferedReader(isr);
                StringBuilder requestBody = new StringBuilder();
                while ((line = br.readLine()) != null) {
                    requestBody.append(line);
                }
                Gson gson = new Gson();
                AddRequestMocksForReplayPayload payload = (AddRequestMocksForReplayPayload)gson.fromJson(requestBody.toString(), new TypeToken<AddRequestMocksForReplayPayload>(){}.getType());
                HtMockMemoryMap htMockMemoryMap = HttpUtils.generateMockMapForMemoryStore(payload.getMocks());
                MemoryStore memoryStore = MemoryStore.getInstance();
                memoryStore.setRequestMock(requestId, htMockMemoryMap);
                if (payload.getUserMeta() != null) {
                    memoryStore.setUserMeta(requestId, payload.getUserMeta());
                }
                String response = "Mocks Received!";
                RequestResponseUtil.sendResponse(exchange, response, 200);
            }
            catch (Throwable e) {
                String response = "Error occurred while adding request mocks for replay. " + e.getMessage();
                SdkLogger.err(response);
                e.printStackTrace();
                RequestResponseUtil.sendResponse(exchange, response, 500);
            }
        } else {
            exchange.sendResponseHeaders(405, -1L);
        }
    }
}
