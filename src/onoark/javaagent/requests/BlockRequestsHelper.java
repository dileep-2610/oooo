package onoark.javaagent.requests;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BlockRequestsHelper {
	private static final List<HttpBlockRequestsConfig> httpConfigs = new CopyOnWriteArrayList();

	public static List<HttpBlockRequestsConfig> getHttpConfigs() {
		return httpConfigs;
	}

	public static void addHttpConfigs(HttpBlockRequestsConfig httpConfig) {
		httpConfigs.add(httpConfig);
	}

	public static boolean isIncomingHttpRequestBlocked(String incomingRequestPath, String incomingRequestMethod) {
		Iterator var2 = getHttpConfigs().iterator();

		boolean isMethodMatch;
		boolean isPathMatch;
		do {
			if (!var2.hasNext()) {
				return false;
			}

			HttpBlockRequestsConfig config = (HttpBlockRequestsConfig) var2.next();
			isMethodMatch = config.getMethod().equals("*")
					|| config.getMethod().equalsIgnoreCase(incomingRequestMethod);
			isPathMatch = config.getPath().matcher(incomingRequestPath).matches();
		} while (!isMethodMatch || !isPathMatch);

		return true;
	}
}
