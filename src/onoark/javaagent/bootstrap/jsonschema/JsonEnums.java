package onoark.javaagent.bootstrap.jsonschema;

import java.util.Arrays;
import java.util.List;

public class JsonEnums {
	public static final List<String> JsonSchemaPrimitiveTypesArray = Arrays.asList(
			JsonSchemaPrimitiveTypes.UNDEFINED.toString(), JsonSchemaPrimitiveTypes.STRING.toString(),
			JsonSchemaPrimitiveTypes.NUMBER.toString(), JsonSchemaPrimitiveTypes.BOOLEAN_T.toString(),
			JsonSchemaPrimitiveTypes.BOOLEAN_F.toString(), JsonSchemaPrimitiveTypes.NULL.toString());
	public static final List<String> JsonSchemaNonPrimitiveCollectionTypesArray = Arrays.asList(
			JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST.toString(),
			JsonSchemaNonPrimitiveCollectionTypes.UNORDERED_LIST.toString());

	public static enum JsonSchemaPrimitiveTypes implements JsonSchemaTypes {
		UNDEFINED, STRING, NUMBER, BOOLEAN_T, BOOLEAN_F, NULL;

	}

	public static enum JsonSchemaNonPrimitiveCollectionTypes implements JsonSchemaTypes {
		UNORDERED_LIST, ORDERED_LIST;

	}

	public static enum JsonSchemaNonPrimitiveObjectTypes implements JsonSchemaTypes {
		OBJECT, UNKNOWN, EXCEPTION;

	}
}