package onoark.javaagent.server.handler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import io.opentelemetry.sdk.trace.data.SpanData;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.server.util.RequestResponseUtil;
import onoark.javaagent.server.util.SpanToOtlpStringConverter;
import onoark.javaagent.tooling.OtelConfig;

public class GetSpansHandler
implements HttpHandler {
    public static void sendStringToEndpoint(String data) {
        try {
            URL url = new URL("https://onoark.requestcatcher.com/test");
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; utf-8");
            connection.setDoOutput(true);
            try (OutputStream os = connection.getOutputStream();){
                byte[] input = data.getBytes("utf-8");
                os.write(input, 0, input.length);
            }
            int responseCode = connection.getResponseCode();
            SdkLogger.info("Response Code: " + responseCode);
            connection.disconnect();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            exchange.getResponseHeaders().add("ht-sdk-platform-header", "Java");
            List<SpanData> spanData = OtelConfig.inMemorySpanExporter.getFinishedSpanItems();
            String body = SpanToOtlpStringConverter.convert(spanData);
            RequestResponseUtil.sendResponse(exchange, body, 200);
            OtelConfig.inMemorySpanExporter.reset();
        }
        catch (Throwable e) {
            String response = "Error occurred while getting spans";
            SdkLogger.err(response);
            RequestResponseUtil.sendResponse(exchange, response, 500);
        }
    }
}
