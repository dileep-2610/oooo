package onoark.javaagent.server.handler;

import java.io.IOException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import onoark.javaagent.bootstrap.EnumManager;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.server.util.RequestResponseUtil;

public class GetOAModeHandler implements HttpHandler {
	@Override
	public void handle(HttpExchange exchange) throws IOException {
		try {
			String mode = System.getenv("OA_MODES");
			String response = mode.equals("RECORD") ? EnumManager.OA_MODES.RECORD.name()
					: (mode.equals("REPLAY") ? EnumManager.OA_MODES.REPLAY.name()
							: EnumManager.OA_MODES.DISABLED.name());
			RequestResponseUtil.sendResponse(exchange, response, 200);
		} catch (Throwable e) {
			String response = "Error occurred while getting ht mode from environment variables. :: " + e.getMessage();
			SdkLogger.err(response);
			RequestResponseUtil.sendResponse(exchange, response, 500);
		}
	}
}
