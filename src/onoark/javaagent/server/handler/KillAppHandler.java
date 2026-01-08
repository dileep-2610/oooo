package onoark.javaagent.server.handler;

import java.io.IOException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.server.util.RequestResponseUtil;

public class KillAppHandler
implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            if ("DELETE".equals(exchange.getRequestMethod())) {
                String response = "Received kill app instruction";
                RequestResponseUtil.sendResponse(exchange, response, 200);
                SdkLogger.info("App is killing application upon receiving command on its server.");
                System.exit(0);
            } else {
                exchange.sendResponseHeaders(405, -1L);
            }
        }
        catch (Throwable e) {
            String response = "Error occurred while killing app. :: " + e.getMessage();
            SdkLogger.err(response);
            RequestResponseUtil.sendResponse(exchange, response, 200);
        }
    }
}
