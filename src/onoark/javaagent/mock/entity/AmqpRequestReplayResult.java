package onoark.javaagent.mock.entity;

import java.util.List;
import java.util.Map;

public class AmqpRequestReplayResult {
	private Map<String, Map<String, List<HtReplayMockObj>>> replayMockSchemaMap;
	private String outputValueHashWithoutLangType;

	public String getOutputValueHashWithoutLangType() {
		return this.outputValueHashWithoutLangType;
	}

	public void setOutputValueHashWithoutLangType(String outputValueHashWithoutLangType) {
		this.outputValueHashWithoutLangType = outputValueHashWithoutLangType;
	}

	public Map<String, Map<String, List<HtReplayMockObj>>> getReplayMockSchemaMap() {
		return this.replayMockSchemaMap;
	}

	public void setReplayMockSchemaMap(Map<String, Map<String, List<HtReplayMockObj>>> replayMockSchemaMap) {
		this.replayMockSchemaMap = replayMockSchemaMap;
	}
}