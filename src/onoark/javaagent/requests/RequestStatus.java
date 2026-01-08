package onoark.javaagent.requests;

import java.util.regex.Pattern;

public class RequestStatus {
	private final int pathParamsCount;
	private final boolean shouldRecord;
	private final Pattern clusterPathRegex;

	public int getPathParamsCount() {
		return this.pathParamsCount;
	}

	public boolean isShouldRecord() {
		return this.shouldRecord;
	}

	public Pattern getClusterPathRegex() {
		return this.clusterPathRegex;
	}

	public RequestStatus(int pathParamsCount, boolean shouldRecord, Pattern clusterPathRegex) {
		this.pathParamsCount = pathParamsCount;
		this.shouldRecord = shouldRecord;
		this.clusterPathRegex = clusterPathRegex;
	}
}