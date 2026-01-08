package onoark.javaagent.server.rootmocks.entity;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import onoark.javaagent.bootstrao.util.StringConstantsUtils;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.mock.entity.HtMockMemoryMap;
import onoark.javaagent.mock.helper.MemoryStore;

public class RootMocks {
	private static final int MAX_ROOT_MOCKS_RETRIES = 30;

	public static void getRootMocks(String serviceId, String HT_CLI_SERVER_HOST, int HT_CLI_SERVER_PORT) {
		String url;
		String host;
		if (StringConstantsUtils.IS_INSTRUMENTATION_TESTING_ENABLED) {
			host = "http://ono" + HT_CLI_SERVER_HOST + ":" + HT_CLI_SERVER_PORT;
			url = host + "/instrumentationTesting/getRootMocks";
		} else {
			host = "http://ono" + HT_CLI_SERVER_HOST + ":" + HT_CLI_SERVER_PORT;
			url = host + "/getRootMocksForService/" + serviceId;
		}
		int retries = 0;
		Response response = null;
		Gson gson = new Gson();
		while (retries <= 30) {
			try {
				Options options = new Options("GET", new URL(url).getHost(), new URL(url).getPort(),
						new URL(url).getPath(), new HashMap<String, String>(), null, url);
				response = HttpUtils.generateHttpRequest(options);
				String httpResponse = (String) response.getData();
				Map map = (Map) gson.fromJson(httpResponse, new TypeToken<Map<String, Object>>() {
				}.getType());
				List rootMocks = (List) gson.fromJson(gson.toJson(map.get("rootMocks")),
						new TypeToken<List<MockArrPayload>>() {
						}.getType());
				HtMockMemoryMap parsedHtMockObj = HttpUtils.generateMockMapForMemoryStore(rootMocks);
				MemoryStore memoryStore = MemoryStore.getInstance();
				memoryStore.setRootMock(parsedHtMockObj);
				SdkLogger.info("Updated root mocks in memory store successfully");
				return;
			} catch (Exception e) {
				SdkLogger.err(
						"Retry #" + ++retries + " : Exception occurred while getting root mocks from ht-cli server: ");
				e.printStackTrace();
				if (response != null && response.getStatus() == 200)
					continue;
				throw new RuntimeException("Could not get root mocks from HT CLI server after 30 retries.");
			}
		}
	}
}
