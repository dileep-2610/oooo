package onoark.javaagent.bootstrap.jsonschema;

import java.util.List;

public class JsonSchemaNonPrimitiveCollection implements JsonSchema {
	private JsonEnums.JsonSchemaNonPrimitiveCollectionTypes oaType;
	private String langType;
	private String langSubType;
	private List<JsonSchema> items;

	@Override
	public JsonEnums.JsonSchemaNonPrimitiveCollectionTypes getOaType() {
		return this.oaType;
	}

	public void setHtType(JsonEnums.JsonSchemaNonPrimitiveCollectionTypes oaType) {
		this.oaType = oaType;
	}

	@Override
	public String getLangType() {
		return this.langType;
	}

	public void setLangType(String langType) {
		this.langType = langType;
	}

	public String getLangSubType() {
		return this.langSubType;
	}

	public void setLangSubType(String langSubType) {
		this.langSubType = langSubType;
	}

	public List<JsonSchema> getItems() {
		return this.items;
	}

	public void setItems(List<JsonSchema> items) {
		this.items = items;
	}
}
