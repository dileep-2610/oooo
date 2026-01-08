package onoark.javaagent.bootstrap.jsonschema;

import java.util.HashMap;
import java.util.Map;
public class JavaToJsonSchemaTypeMapping {
	private static final Map<String, JsonSchemaTypes> javaToJsonSchemaTypeMapping = new HashMap<String, JsonSchemaTypes>();

	public static JsonSchemaTypes getJsonSchemaType(String javaType) {
		if (javaType.startsWith("hypertest.javaagent")) {
			return javaToJsonSchemaTypeMapping.getOrDefault(javaType,
					JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		}
		return javaToJsonSchemaTypeMapping.getOrDefault(javaType, JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
	}

	static {
		javaToJsonSchemaTypeMapping.put("java.lang.String", JsonEnums.JsonSchemaPrimitiveTypes.STRING);
		javaToJsonSchemaTypeMapping.put("java.lang.Byte", JsonEnums.JsonSchemaPrimitiveTypes.NUMBER);
		javaToJsonSchemaTypeMapping.put("java.lang.Short", JsonEnums.JsonSchemaPrimitiveTypes.NUMBER);
		javaToJsonSchemaTypeMapping.put("java.lang.Integer", JsonEnums.JsonSchemaPrimitiveTypes.NUMBER);
		javaToJsonSchemaTypeMapping.put("java.lang.Long", JsonEnums.JsonSchemaPrimitiveTypes.NUMBER);
		javaToJsonSchemaTypeMapping.put("java.lang.Float", JsonEnums.JsonSchemaPrimitiveTypes.NUMBER);
		javaToJsonSchemaTypeMapping.put("java.math.BigDecimal", JsonEnums.JsonSchemaPrimitiveTypes.NUMBER);
		javaToJsonSchemaTypeMapping.put("java.math.BigInteger", JsonEnums.JsonSchemaPrimitiveTypes.NUMBER);
		javaToJsonSchemaTypeMapping.put("java.lang.Double", JsonEnums.JsonSchemaPrimitiveTypes.NUMBER);
		javaToJsonSchemaTypeMapping.put("java.lang.Character", JsonEnums.JsonSchemaPrimitiveTypes.STRING);
		javaToJsonSchemaTypeMapping.put("java.util.Date", JsonEnums.JsonSchemaPrimitiveTypes.STRING);
		javaToJsonSchemaTypeMapping.put("java.time.OffsetDateTime", JsonEnums.JsonSchemaPrimitiveTypes.STRING);
		javaToJsonSchemaTypeMapping.put("java.util.List", JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("java.util.ArrayList",
				JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("java.util.LinkedList",
				JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("java.util.Collections$SingletonList",
				JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("java.lang.Byte[]",
				JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("[B", JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("java.util.Set",
				JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.UNORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("java.util.HashSet",
				JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.UNORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("java.util.LinkedHashSet",
				JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.UNORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("java.util.TreeSet",
				JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.UNORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("org.springframework.messaging.MessageHeaders",
				JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		javaToJsonSchemaTypeMapping.put("java.util.Map", JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		javaToJsonSchemaTypeMapping.put("java.util.HashMap", JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		javaToJsonSchemaTypeMapping.put("java.util.LinkedHashMap", JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		javaToJsonSchemaTypeMapping.put("java.util.TreeMap", JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		javaToJsonSchemaTypeMapping.put("java.util.Collections$UnmodifiableMap",
				JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		javaToJsonSchemaTypeMapping.put("hypertest.com.google.gson.internal.LinkedTreeMap",
				JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		javaToJsonSchemaTypeMapping.put("com.rabbitmq.client.AMQP$BasicProperties",
				JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		javaToJsonSchemaTypeMapping.put("java.util.UUID", JsonEnums.JsonSchemaPrimitiveTypes.STRING);
		javaToJsonSchemaTypeMapping.put("java.lang.Number", JsonEnums.JsonSchemaPrimitiveTypes.NUMBER);
		javaToJsonSchemaTypeMapping.put("Array", JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST);
		javaToJsonSchemaTypeMapping.put("Enum", JsonEnums.JsonSchemaPrimitiveTypes.STRING);
		javaToJsonSchemaTypeMapping.put("Optional", JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
		javaToJsonSchemaTypeMapping.put("LocalDateTime", JsonEnums.JsonSchemaPrimitiveTypes.STRING);
		javaToJsonSchemaTypeMapping.put("java.sql.Date", JsonEnums.JsonSchemaPrimitiveTypes.STRING);
		javaToJsonSchemaTypeMapping.put("null", JsonEnums.JsonSchemaPrimitiveTypes.NULL);
	}
}
