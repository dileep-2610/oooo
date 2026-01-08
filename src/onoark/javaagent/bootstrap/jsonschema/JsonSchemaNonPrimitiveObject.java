package onoark.javaagent.bootstrap.jsonschema;

import java.util.Map;

public class JsonSchemaNonPrimitiveObject implements JsonSchema {
	private JsonEnums.JsonSchemaNonPrimitiveObjectTypes oaType;
	private String langType;
	private String keyLangSubType;
	private String valueLangSubType;
	private Map<Object, JsonSchema> properties;

	public JsonSchemaNonPrimitiveObject() {
	}

	public JsonSchemaNonPrimitiveObject(Map<Object, JsonSchema> properties) {
		this.properties = properties;
	}

	@Override
	public JsonEnums.JsonSchemaNonPrimitiveObjectTypes getOaType() {
		return this.oaType;
	}

	public void setHtType(JsonEnums.JsonSchemaNonPrimitiveObjectTypes oaType) {
		this.oaType = oaType;
	}

	@Override
	public String getLangType() {
		return this.langType;
	}

	public void setLangType(String langType) {
		this.langType = langType;
	}

	public Map<Object, JsonSchema> getProperties() {
		return this.properties;
	}

	public void setProperties(Map<Object, JsonSchema> properties) {
		this.properties = properties;
	}

	public String getKeyLangSubType() {
		return this.keyLangSubType;
	}

	public void setKeyLangSubType(String keyLangSubType) {
		this.keyLangSubType = keyLangSubType;
	}

	public String getValueLangSubType() {
		return this.valueLangSubType;
	}

	public void setValueLangSubType(String valueLangSubType) {
		this.valueLangSubType = valueLangSubType;
	}
}
