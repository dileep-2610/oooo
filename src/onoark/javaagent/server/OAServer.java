package onoark.javaagent.server;

import java.io.IOException;
import java.net.InetSocketAddress;

import com.sun.net.httpserver.HttpServer;

import onoark.javaagent.bootstrap.AgentClassLoader;
import onoark.javaagent.bootstrap.OALogger;
import onoark.javaagent.server.handler.AddRequestMocksForReplayHandler;
import onoark.javaagent.server.handler.AmqpRequestReplayResultHandler;
import onoark.javaagent.server.handler.AppReadyTestHandler;
import onoark.javaagent.server.handler.CallBeforeReplayHookForHttp;
import onoark.javaagent.server.handler.GetBeforeReplayHooksRegistrationStatus;
import onoark.javaagent.server.handler.GetOAModeHandler;
import onoark.javaagent.server.handler.GetRootReplayMockObjHandler;
import onoark.javaagent.server.handler.GetSpansHandler;
import onoark.javaagent.server.handler.HttpRequestReplayResultHandler;
import onoark.javaagent.server.handler.IsJacocoRunning;
import onoark.javaagent.server.handler.KafkaRequestReplayResultHandler;
import onoark.javaagent.server.handler.KillAppHandler;
import onoark.javaagent.server.handler.SdkReadyForTestHandler;
import onoark.javaagent.server.handler.SdkVersionHandler;
import onoark.javaagent.server.handler.TestAmqpRequestHandler;
import onoark.javaagent.server.handler.TestKafkaRequestHandler;

public class OAServer {
	private static final OALogger logger = OALogger.getLogger("ht-server");

	public static void startServer() throws IOException {
		int port = System.getenv("OA_SDK_SERVER_PORT") != null ? Integer.parseInt(System.getenv("OA_SDK_SERVER_PORT"))
				: 3001;
		logger.print("Starting server on port " + port);
		HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
		server.createContext("/isAppReadyForTest", new AppReadyTestHandler());
		server.createContext("/isSdkReadyForTest", new SdkReadyForTestHandler());
		server.createContext("/version", new SdkVersionHandler());
		server.createContext("/killApp", new KillAppHandler());
		server.createContext("/getOaMode", new GetOAModeHandler());
		server.createContext("/addRequestMocksForReplay", new AddRequestMocksForReplayHandler());
		server.createContext("/getRootReplayMockObj", new GetRootReplayMockObjHandler());
		server.createContext("/getHttpRequestReplayResult", new HttpRequestReplayResultHandler());
		server.createContext("/instrumentationTesting/getSpans", new GetSpansHandler());
		server.createContext("/testAmqpRequest/", new TestAmqpRequestHandler());
		server.createContext("/getAmqpRequestReplayResult/", new AmqpRequestReplayResultHandler());
		try {
			AgentClassLoader.loadApplicationClass("org.apache.kafka.common.header.internals.RecordHeaders");
			server.createContext("/testKafkaRequest/", new TestKafkaRequestHandler());
			server.createContext("/getKafkaRequestReplayResult/", new KafkaRequestReplayResultHandler());
		} catch (ClassNotFoundException e) {
			logger.debug("Not testing kafka requests because kafka dependency is missing in the classpath");
		}
		server.createContext("/getBeforeReplayHooksRegistrationStatus", new GetBeforeReplayHooksRegistrationStatus());
		server.createContext("/callBeforeReplayHookForHttp", new CallBeforeReplayHookForHttp());
		server.createContext("/isJacocoRunning", new IsJacocoRunning());
		server.setExecutor(null);
		server.start();
	}
}
