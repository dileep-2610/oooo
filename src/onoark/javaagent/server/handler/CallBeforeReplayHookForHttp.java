package onoark.javaagent.server.handler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import onoark.javaagent.bootstrap.hooks.HooksManager.HooksManager;
import onoark.javaagent.bootstrap.hooks.httpDto.HookHttpRequestData;
import onoark.javaagent.bootstrap.hooks.httpDto.HttpRequestHooks;
import onoark.javaagent.server.helper.DtoConverter;

public class CallBeforeReplayHookForHttp
implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            InputStream is = exchange.getRequestBody();
            String requestBodyJson = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8)).lines().collect(Collectors.joining("\n"));
            HookHttpRequestData ctx = DtoConverter.createHttpReadableInputAndMeta(requestBodyJson);
            HttpRequestHooks httpHooksImpl = HooksManager.getHttpReqHook();
            HookHttpRequestData processedHookHttpRequestData = httpHooksImpl.beforeReplay(ctx);
            String responseJson = DtoConverter.createHttpDbRowObj(processedHookHttpRequestData);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            byte[] responseBytes = responseJson.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody();){
                os.write(responseBytes);
            }
        } else {
            exchange.sendResponseHeaders(405, -1L);
        }
    }
}
