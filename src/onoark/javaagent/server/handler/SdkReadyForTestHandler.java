package onoark.javaagent.server.handler;

import java.io.IOException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.google.gson.Gson;
import onoark.javaagent.server.entity.SdkStatus;
import onoark.javaagent.server.util.RequestResponseUtil;

public class SdkReadyForTestHandler
implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            SdkStatus status = new SdkStatus();
            Gson gson = new Gson();
            String response = gson.toJson(status);
            RequestResponseUtil.sendResponse(exchange, response, 200);
        }
        catch (Throwable e) {
            String response = "Error occurred while getting sdk status. :: " + e.getMessage();
            RequestResponseUtil.sendResponse(exchange, response, 500);
        }
    }
}
