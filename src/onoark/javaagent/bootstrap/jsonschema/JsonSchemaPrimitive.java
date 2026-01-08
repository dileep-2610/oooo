package onoark.javaagent.bootstrap.jsonschema;

public class JsonSchemaPrimitive implements JsonSchema {
	private JsonEnums.JsonSchemaPrimitiveTypes oaType;
	private String langType;
	private String value;

	public JsonSchemaPrimitive(JsonEnums.JsonSchemaPrimitiveTypes oaType, String langType, String value) {
		this.oaType = oaType;
		this.langType = langType;
		this.value = value;
	}

	public JsonSchemaPrimitive() {
	}

	@Override
	public JsonEnums.JsonSchemaPrimitiveTypes getOaType() {
		return this.oaType;
	}

	public void setHtType(JsonEnums.JsonSchemaPrimitiveTypes oaType) {
		this.oaType = oaType;
	}

	@Override
	public String getLangType() {
		return this.langType;
	}

	public void setLangType(String langType) {
		this.langType = langType;
	}

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}
