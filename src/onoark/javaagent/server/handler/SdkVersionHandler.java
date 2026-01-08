package onoark.javaagent.server.handler;

import java.io.IOException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import onoark.javaagent.server.util.RequestResponseUtil;

public class SdkVersionHandler
implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            RequestResponseUtil.sendResponse(exchange, "0.0.1", 200);
        }
        catch (Throwable e) {
            String response = "Error occurred while getting sdk version. :: " + e.getMessage();
            RequestResponseUtil.sendResponse(exchange, response, 500);
        }
    }
}
