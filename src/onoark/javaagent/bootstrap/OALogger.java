package onoark.javaagent.bootstrap;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import onoark.javaagent.bootstrao.util.StringConstantsUtils;

public class OALogger {

	private static final String ANSI_RESET = "[0m";
	private static final String[] BASE_COLORS = new String[] { "[32m", "[33m", "[34m", "[35m", "[36m", "[31m",
			"[92m", "[93m", "[94m", "[95m", "[96m", "[91m" };
	private static final String ANSI_BOLD = "[1m";
	private static final String FADED_TEXT_COLOR = "[90m";
	private static final String ONO_BLUE = "[34m";
	private final String namespace;
	private final String namespaceColor;
	private final String boldColoredNamespace;
	private final boolean enabled;
	private static final Set<String> enabledNamespacesExact;
	private static final Set<Pattern> enabledNamespacesPattern;
	private static final ConcurrentHashMap<String, AtomicLong> lastLogTimePerNamespace = new ConcurrentHashMap();
	private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

	public static OALogger getLogger(String namespace) {
		return new OALogger(namespace);
	}

	private OALogger(String namespace) {
		if (namespace != null && !namespace.trim().isEmpty()) {
			this.namespace = namespace;
			this.namespaceColor = this.selectBaseColor(namespace);
			this.boldColoredNamespace = "[1m" + this.namespaceColor + this.namespace + "[0m";
			this.enabled = this.checkEnabled(namespace);
			String appBootTimeInMsVale = System.getProperty(StringConstantsUtils.appBootTimeInMs);
			appBootTimeInMsVale = appBootTimeInMsVale == null ? String.valueOf(System.currentTimeMillis())
					: appBootTimeInMsVale;
			long hypertestStartedAt = Long.parseLong(appBootTimeInMsVale);
			lastLogTimePerNamespace.computeIfAbsent(this.namespace, (k) -> {
				return new AtomicLong(hypertestStartedAt);
			});
		} else {
			throw new IllegalArgumentException("Namespace cannot be null or empty.");
		}
	}

	private String selectBaseColor(String namespace) {
		int hash = namespace.hashCode();
		int positiveHash = Math.abs(hash);
		int colorIndex = positiveHash % BASE_COLORS.length;
		return BASE_COLORS[colorIndex];
	}

	private boolean checkEnabled(String namespace) {
		if (enabledNamespacesExact.contains("*")) {
			return true;
		} else if (enabledNamespacesExact.contains(namespace)) {
			return true;
		} else {
			Iterator var2 = enabledNamespacesPattern.iterator();

			Pattern pattern;
			do {
				if (!var2.hasNext()) {
					return false;
				}

				pattern = (Pattern) var2.next();
			} while (!pattern.matcher(namespace).matches());

			return true;
		}
	}

	private String formatTimeDelta(long currentTimeMillis, String color) {
		long previousTime = ((AtomicLong) lastLogTimePerNamespace.get(this.namespace)).getAndSet(currentTimeMillis);
		if (currentTimeMillis == previousTime) {
			return "";
		} else {
			long delta = currentTimeMillis - previousTime;
			return color + "+" + delta + "ms[0m";
		}
	}

	public void debug(String message) {
		if (this.enabled) {
			long currentTime = System.currentTimeMillis();
			String timeDeltaString = this.formatTimeDelta(currentTime, this.namespaceColor);
			System.out.println("  " + this.boldColoredNamespace + " [90m" + message + "[0m " + timeDeltaString);
		}
	}

	public void debug(String format, Object... args) {
		if (this.enabled) {
			this.debug(String.format(format, args));
		}
	}

	public void print(String message) {
		String formattedTimestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
		String logString = formattedTimestamp + " [34mOno[0m -- [" + this.namespace + "] " + message;
		System.out.println(logString);
	}

	static {
		String debugEnv = System.getenv("DEBUG");
		if (debugEnv != null && !debugEnv.trim().isEmpty()) {
			Set<String> exact = new HashSet();
			Set<Pattern> patterns = new HashSet();
			String[] namespaces = debugEnv.split("[,\\s]+");
			String[] var4 = namespaces;
			int var5 = namespaces.length;

			for (int var6 = 0; var6 < var5; ++var6) {
				String ns = var4[var6];
				if (!ns.isEmpty()) {
					String trimmedNs = ns.trim();
					if (trimmedNs.equals("*")) {
						exact.add("*");
						break;
					}

					if (trimmedNs.endsWith("*")) {
						String var10000 = trimmedNs.substring(0, trimmedNs.length() - 1);
						String regex = "^" + Pattern.quote(var10000) + ".*$";
						patterns.add(Pattern.compile(regex));
					} else {
						exact.add(trimmedNs);
					}
				}
			}

			enabledNamespacesExact = Collections.unmodifiableSet(exact);
			enabledNamespacesPattern = Collections.unmodifiableSet(patterns);
		} else {
			enabledNamespacesExact = Collections.emptySet();
			enabledNamespacesPattern = Collections.emptySet();
		}

	}

}
