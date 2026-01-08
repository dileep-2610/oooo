package onoark.javaagent.bootstarp.helpers;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import onoark.javaagent.requests.BlockRequestsHelper;
import onoark.javaagent.requests.HttpRequestSampleConfig;
import onoark.javaagent.requests.RequestStatus;

public class SamplingHelper {

	private static final List<HttpRequestSampleConfig> httpConfigs = new CopyOnWriteArrayList<>();

	private static final ConcurrentHashMap<String, RequestStatus> requestStatusList = new ConcurrentHashMap<>();

	private static final ConcurrentHashMap<String, ScheduledFuture<?>> clearRequestTimers = new ConcurrentHashMap<>();

	private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
		Thread t = new Thread(r, "sampling-helper-cleaner");
		t.setDaemon(true);
		return t;
	});

	private static final Pattern PATH_PARAM_PATTERN = Pattern.compile("\\{([^}]+)}");

	private static final Pattern COLON_PARAM_PATTERN = Pattern.compile(":[^/]+");

	public static List<HttpRequestSampleConfig> getHttpConfigs() {
		return httpConfigs;
	}

	public static void addHttpConfigs(HttpRequestSampleConfig httpConfig) {
		httpConfigs.add(httpConfig);
	}

	public static void addDefaultHttpConfig() {
		addHttpConfigs(new HttpRequestSampleConfig(".*", "*", 1.0, 10000, 60000));
	}

	public static Pattern updateRegexPath(String path) {
		if (path == null) {
			throw new IllegalArgumentException("Path can't be null");
		}
		String standardPath = PATH_PARAM_PATTERN.matcher(path).replaceAll(":$1");
		String regexPath = standardPath.replaceAll(":[^/]+", "([^/]+)");
		return Pattern.compile(regexPath);
	}

	public static void considerHttpRequestForSampling(String nonStandardRequestIdentifier, long totalTimeElapsedMs) {

		if (getHttpConfigs().isEmpty()) {
			addDefaultHttpConfig();
		}

		final String requestIdentifier = PATH_PARAM_PATTERN.matcher(nonStandardRequestIdentifier).replaceAll(":$1");

		String[] identifierParts = requestIdentifier.split("_::_", 2);
		String clusterPath = identifierParts[1];

		Matcher matcher = COLON_PARAM_PATTERN.matcher(clusterPath);
		int pathParamsCount = 0;
		while (matcher.find()) {
			pathParamsCount++;
		}

		final Pattern clusterPathRegex = Pattern.compile(clusterPath.replaceAll(":\\w+", "\\\\w+"));

		Integer maxResponseTimeMs = null;
		Integer coolOffPeriodMs = null;

		for (HttpRequestSampleConfig config : getHttpConfigs()) {
			if (config.getMaxResponseTimeMs() != null && config.getCoolOffPeriodMs() != null
					&& config.getPath().matcher(clusterPath).matches()
					&& (config.getMethod().equals("*") || config.getMethod().equalsIgnoreCase(identifierParts[0]))) {

				maxResponseTimeMs = config.getMaxResponseTimeMs();
				coolOffPeriodMs = config.getCoolOffPeriodMs();
				break;
			}
		}

		if (maxResponseTimeMs == null || coolOffPeriodMs == null) {
			return;
		}

		if (totalTimeElapsedMs > maxResponseTimeMs) {
			requestStatusList.put(requestIdentifier, new RequestStatus(pathParamsCount, false, clusterPathRegex));

			cancelTimer(requestIdentifier);

			final int finalPathParamsCount = pathParamsCount;
			final Pattern finalClusterPathRegex = clusterPathRegex;
			final String finalRequestIdentifier = requestIdentifier;

			ScheduledFuture<?> future = SCHEDULER.schedule(() -> {
				requestStatusList.put(finalRequestIdentifier,
						new RequestStatus(finalPathParamsCount, true, finalClusterPathRegex));
				clearRequestTimers.remove(finalRequestIdentifier);
			}, coolOffPeriodMs, TimeUnit.MILLISECONDS);

			clearRequestTimers.put(requestIdentifier, future);

		} else {
			requestStatusList.put(requestIdentifier, new RequestStatus(pathParamsCount, true, clusterPathRegex));
			cancelTimer(requestIdentifier);
		}
	}

	public static SamplingMode getHttpRequestSamplingMode(Map<String, String> headers, String incomingRequestMethod,
			String incomingRequestPath) {

		if (getHttpConfigs().isEmpty()) {
			addDefaultHttpConfig();
		}

		if (BlockRequestsHelper.isIncomingHttpRequestBlocked(incomingRequestPath, incomingRequestMethod)) {
			return SamplingMode.BLOCK_LOCAL;
		}

		if (headers != null && headers.containsKey("ono-sampling-mode")) {
			try {
				return SamplingMode.valueOf(headers.get("ono-sampling-mode"));
			} catch (IllegalArgumentException ignored) {
			}
		}

		List<Map.Entry<String, RequestStatus>> sortedEntries = requestStatusList.entrySet().stream().sorted((a, b) -> {
			RequestStatus r1 = a.getValue();
			RequestStatus r2 = b.getValue();
			if (r1.getPathParamsCount() != r2.getPathParamsCount()) {
				return Integer.compare(r1.getPathParamsCount(), r2.getPathParamsCount());
			}
			return r1.isShouldRecord() ? -1 : 1;
		}).collect(Collectors.toList());

		for (Map.Entry<String, RequestStatus> entry : sortedEntries) {
			String requestIdentifier = entry.getKey();
			RequestStatus status = entry.getValue();

			String[] parts = requestIdentifier.split("_::_", 2);
			if (parts[0].equals(incomingRequestMethod)
					&& status.getClusterPathRegex().matcher(incomingRequestPath).matches()) {

				return status.isShouldRecord() ? SamplingMode.RECORD_LOCAL : SamplingMode.BLOCK_LOCAL;
			}
		}

		for (HttpRequestSampleConfig config : getHttpConfigs()) {
			if (config.getSamplingRate() != null
					&& (config.getMethod().equals("*") || config.getMethod().equalsIgnoreCase(incomingRequestMethod))
					&& config.getPath().matcher(incomingRequestPath).matches()) {

				return Math.random() > config.getSamplingRate() ? SamplingMode.BLOCK_LOCAL : SamplingMode.RECORD_LOCAL;
			}
		}

		return SamplingMode.RECORD_LOCAL;
	}

	private static void cancelTimer(String requestIdentifier) {
		ScheduledFuture<?> future = clearRequestTimers.remove(requestIdentifier);
		if (future != null) {
			future.cancel(false);
		}
	}

	public static enum SamplingMode {
		BLOCK_LOCAL, RECORD_LOCAL, RECORD_TRACE;
	}

	public static enum SAMPLING_MODE_HEADER_VALUES {
		BLOCK_LOCAL, RECORD_LOCAL, RECORD_TRACE;
	}
}
