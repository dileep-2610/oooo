package onoark.javaagent.bootstrap.jsonschema;

import java.util.Map;
public class JsonSchemaCircularRef implements JsonSchema {
	private Object oaType;
	private String langType;
	private String ref;
	private Map<Object, JsonSchema> properties;

	@Override
	public Object getOaType() {
		return this.oaType;
	}

	public void setOaType(Object htType) {
		this.oaType = htType;
	}

	@Override
	public String getLangType() {
		return this.langType;
	}

	public void setLangType(String langType) {
		this.langType = langType;
	}

	public String getRef() {
		return this.ref;
	}

	public void setRef(String ref) {
		this.ref = ref;
	}

	public Map<Object, JsonSchema> getProperties() {
		return this.properties;
	}

	public void setProperties(Map<Object, JsonSchema> properties) {
		this.properties = properties;
	}
}
