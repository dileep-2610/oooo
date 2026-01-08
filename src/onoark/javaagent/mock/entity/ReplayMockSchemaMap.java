package onoark.javaagent.mock.entity;

import java.util.List;
import java.util.Map;

public class ReplayMockSchemaMap {
	private Map<String, Map<String, List<HtReplayMockObj>>> htReplayMockObj;

	public Map<String, Map<String, List<HtReplayMockObj>>> getHtReplayMockObj() {
		return this.htReplayMockObj;
	}

	public void setHtReplayMockObj(Map<String, Map<String, List<HtReplayMockObj>>> htReplayMockObj) {
		this.htReplayMockObj = htReplayMockObj;
	}
}
