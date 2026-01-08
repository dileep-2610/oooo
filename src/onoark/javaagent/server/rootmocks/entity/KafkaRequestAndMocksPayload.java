package onoark.javaagent.server.rootmocks.entity;

import java.util.List;

import onoark.javaagent.bootstrap.EnumManager;
import onoark.javaagent.instrumentation.springKafka.mock.entity.ExtraMeta;

public class KafkaRequestAndMocksPayload {
	private String i_groupId;
	private String i_highWatermark;
	private String i_topic;
	private Object i_jsonValue;
	private Object i_headers;
	private String i_offset;
	private String i_timestamp;
	private String im_valueString;
	private EnumManager.HtRawEncoding im_valueStringEncoding;
	private int im_attributes;
	private Integer im_size;
	private int im_partition;
	private String htSpanGenerationTimestamp;
	private String timestamp;
	private List<MockArrPayload> mocks;
	private ExtraMeta im_extraMeta;

	public String getI_groupId() {
		return this.i_groupId;
	}

	public void setI_groupId(String i_groupId) {
		this.i_groupId = i_groupId;
	}

	public String getI_highWatermark() {
		return this.i_highWatermark;
	}

	public void setI_highWatermark(String i_highWatermark) {
		this.i_highWatermark = i_highWatermark;
	}

	public String getI_topic() {
		return this.i_topic;
	}

	public void setI_topic(String i_topic) {
		this.i_topic = i_topic;
	}

	public Object getI_jsonValue() {
		return this.i_jsonValue;
	}

	public void setI_jsonValue(Object i_jsonValue) {
		this.i_jsonValue = i_jsonValue;
	}

	public Object getI_headers() {
		return this.i_headers;
	}

	public void setI_headers(Object i_headers) {
		this.i_headers = i_headers;
	}

	public String getI_offset() {
		return this.i_offset;
	}

	public void setI_offset(String i_offset) {
		this.i_offset = i_offset;
	}

	public String getI_timestamp() {
		return this.i_timestamp;
	}

	public void setI_timestamp(String i_timestamp) {
		this.i_timestamp = i_timestamp;
	}

	public String getIm_valueString() {
		return this.im_valueString;
	}

	public void setIm_valueString(String im_valueString) {
		this.im_valueString = im_valueString;
	}

	public EnumManager.HtRawEncoding getIm_valueStringEncoding() {
		return this.im_valueStringEncoding;
	}

	public void setIm_valueStringEncoding(EnumManager.HtRawEncoding im_valueStringEncoding) {
		this.im_valueStringEncoding = im_valueStringEncoding;
	}

	public int getIm_attributes() {
		return this.im_attributes;
	}

	public void setIm_attributes(int im_attributes) {
		this.im_attributes = im_attributes;
	}

	public Integer getIm_size() {
		return this.im_size;
	}

	public void setIm_size(Integer im_size) {
		this.im_size = im_size;
	}

	public int getIm_partition() {
		return this.im_partition;
	}

	public void setIm_partition(int im_partition) {
		this.im_partition = im_partition;
	}

	public String getHtSpanGenerationTimestamp() {
		return this.htSpanGenerationTimestamp;
	}

	public void setHtSpanGenerationTimestamp(String htSpanGenerationTimestamp) {
		this.htSpanGenerationTimestamp = htSpanGenerationTimestamp;
	}

	public String getTimestamp() {
		return this.timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	public List<MockArrPayload> getMocks() {
		return this.mocks;
	}

	public void setMocks(List<MockArrPayload> mocks) {
		this.mocks = mocks;
	}

	public ExtraMeta getIm_extraMeta() {
		return this.im_extraMeta;
	}

	public void setIm_extraMeta(ExtraMeta im_extraMeta) {
		this.im_extraMeta = im_extraMeta;
	}
}
