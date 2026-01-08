package onoark.javaagent.bootstrap.jsonschema;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import onoark.javaagent.bootstrap.AgentClassLoaderWrapper;
import onoark.javaagent.bootstrap.AgentJar;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.bootstrap.jsonschema.JavaToJsonSchemaTypeMapping;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaGenerator;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaStringConstants;
import onoark.javaagent.bootstrap.jsonschema.JsonEnums;
import onoark.javaagent.bootstrap.jsonschema.JsonSchema;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaCircularRef;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaNonPrimitiveCollection;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaNonPrimitiveObject;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaPrimitive;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaTypes;

public class JsonSchemaGenerator {
	private static ThreadLocal<Map<Object, String>> visited = ThreadLocal.withInitial(IdentityHashMap::new);

	public static JsonSchema generateSchema(Object obj, boolean includeValue) throws IllegalAccessException {
		try {
			JsonSchema jsonSchema = JsonSchemaGenerator.generateSchemaInternal(obj, includeValue, "");
			return jsonSchema;
		} finally {
			visited.get().clear();
		}
	}

	/*
	 * WARNING - void declaration
	 */
	private static JsonSchema generateSchemaInternal(Object obj, boolean includeValue, String path)
			throws IllegalAccessException {
		if (visited.get().containsKey(obj)) {
			JsonSchemaCircularRef jsonSchemaCircularRef = new JsonSchemaCircularRef();
			String langType = obj.getClass().getName();
			JsonSchemaTypes htType = JavaToJsonSchemaTypeMapping.getJsonSchemaType(langType);
			jsonSchemaCircularRef.setLangType(langType);
			jsonSchemaCircularRef.setOaType(htType);
			jsonSchemaCircularRef.setRef(visited.get().get(obj));
			jsonSchemaCircularRef.setProperties(new HashMap<Object, JsonSchema>());
			return jsonSchemaCircularRef;
		}
		JsonSchema schema = null;
		if (obj == null) {
			schema = new JsonSchemaPrimitive();
			String langType = "null";
			JsonEnums.JsonSchemaPrimitiveTypes htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
					.getJsonSchemaType(langType);
			String value = "null";
			((JsonSchemaPrimitive) schema).setLangType(langType);
			((JsonSchemaPrimitive) schema).setHtType(htType);
			if (includeValue) {
				((JsonSchemaPrimitive) schema).setValue(value);
			} else {
				((JsonSchemaPrimitive) schema).setValue(null);
			}
			return schema;
		}
		if (obj instanceof String || obj instanceof Number || obj instanceof Boolean || obj instanceof Character) {
			schema = new JsonSchemaPrimitive();
			String langType = obj.getClass().getName();
			JsonEnums.JsonSchemaPrimitiveTypes htType = langType.equals("java.lang.Boolean") && obj instanceof Boolean
					? (((Boolean) obj).booleanValue() ? JsonEnums.JsonSchemaPrimitiveTypes.BOOLEAN_T
							: JsonEnums.JsonSchemaPrimitiveTypes.BOOLEAN_F)
					: (obj instanceof String
							? (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
									.getJsonSchemaType(String.class.getName())
							: (obj instanceof Number
									? (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
											.getJsonSchemaType(Number.class.getName())
									: JsonEnums.JsonSchemaPrimitiveTypes.STRING));
			String value = String.valueOf(obj);
			((JsonSchemaPrimitive) schema).setLangType(langType);
			((JsonSchemaPrimitive) schema).setHtType(htType);
			if (includeValue) {
				((JsonSchemaPrimitive) schema).setValue(value);
			} else {
				((JsonSchemaPrimitive) schema).setValue(null);
			}
		} else if (obj instanceof Enum) {
			JsonEnums.JsonSchemaPrimitiveTypes htType;
			schema = new JsonSchemaPrimitive();
			String langType = obj.getClass().getName();
			try {
				htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping.getJsonSchemaType("Enum");
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}
			String value = String.valueOf(obj);
			((JsonSchemaPrimitive) schema).setLangType(langType);
			((JsonSchemaPrimitive) schema).setHtType(htType);
			if (includeValue) {
				((JsonSchemaPrimitive) schema).setValue(value);
			} else {
				((JsonSchemaPrimitive) schema).setValue(null);
			}
		} else if (obj instanceof byte[] || obj instanceof Byte[]) {
			visited.get().put(obj, path);

			ArrayList<JsonSchema> arraySchema = new ArrayList<>();

			int length = Array.getLength(obj);

			for (int i = 0; i < length; i++) {
				Object item = Array.get(obj, i);
				arraySchema.add(JsonSchemaGenerator.generateSchemaInternal(item, includeValue, path + "[" + i + "]"));
			}

			String langType = obj.getClass().getName();

			JsonSchemaNonPrimitiveCollection schema1 = new JsonSchemaNonPrimitiveCollection();

			JsonEnums.JsonSchemaNonPrimitiveCollectionTypes htType;

			try {
				htType = (JsonEnums.JsonSchemaNonPrimitiveCollectionTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType(langType);
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}

			schema1.setLangType(langType);
			schema1.setHtType(htType);
			schema1.setItems(arraySchema);

		} else if (obj instanceof List && !obj.getClass().getName().contains("PersistentBag")) {
			visited.get().put(obj, path);

			ArrayList<JsonSchema> listSchema = new ArrayList<>();
			int index = 0;

			for (Object e : (List<?>) obj) {
				listSchema.add(JsonSchemaGenerator.generateSchemaInternal(e, includeValue, path + "[" + index + "]"));
				index++;
			}

			JsonSchemaNonPrimitiveCollection schema1 = new JsonSchemaNonPrimitiveCollection();

			String langType = obj.getClass().getName();
			if (langType.endsWith("ListN")) {
				langType = "java.util.ArrayList";
			}

			JsonEnums.JsonSchemaNonPrimitiveCollectionTypes htType;

			try {
				htType = (JsonEnums.JsonSchemaNonPrimitiveCollectionTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType(langType);
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}

			schema1.setLangType(langType);
			schema1.setHtType(htType);
			schema1.setItems(listSchema);

		} else if (obj.getClass().getName().equals("org.springframework.messaging.MessageHeaders")) {
			visited.get().put(obj, path);

			LinkedHashMap<Object, JsonSchema> mapSchema = new LinkedHashMap<>();

			ArrayList<Map.Entry<?, ?>> sortedEntries = new ArrayList<>(((Map<?, ?>) obj).entrySet());

			sortedEntries.sort(Comparator.comparing(e -> e.getKey().toString()));

			for (Map.Entry<?, ?> entry : sortedEntries) {
				String keyPath = path.isEmpty() ? entry.getKey().toString() : path + "." + entry.getKey();

				mapSchema.put(entry.getKey(),
						JsonSchemaGenerator.generateSchemaInternal(entry.getValue(), includeValue, keyPath));
			}

			JsonSchemaNonPrimitiveObject schema1 = new JsonSchemaNonPrimitiveObject();

			String langType = obj.getClass().getName();

			JsonEnums.JsonSchemaNonPrimitiveObjectTypes htType;

			try {
				htType = (JsonEnums.JsonSchemaNonPrimitiveObjectTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType(langType);
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}

			schema1.setLangType(langType);
			schema1.setHtType(htType);
			schema1.setProperties(mapSchema);

		} else if (obj instanceof Map) {
			visited.get().put(obj, path);

			LinkedHashMap<Object, JsonSchema> mapSchema = new LinkedHashMap<>();

			// sort map entries by key for deterministic schema
			ArrayList<Map.Entry<?, ?>> sortedEntries = new ArrayList<>(((Map<?, ?>) obj).entrySet());

			sortedEntries.sort(Comparator.comparing(e -> e.getKey().toString()));

			for (Map.Entry<?, ?> entry : sortedEntries) {
				String keyPath = path.isEmpty() ? entry.getKey().toString() : path + "." + entry.getKey();

				mapSchema.put(entry.getKey(),
						JsonSchemaGenerator.generateSchemaInternal(entry.getValue(), includeValue, keyPath));
			}

			JsonSchemaNonPrimitiveObject schema1 = new JsonSchemaNonPrimitiveObject();

			String langType = obj.getClass().getName();
			if (langType.endsWith("MapN")) {
				langType = "java.util.HashMap";
			}

			JsonEnums.JsonSchemaNonPrimitiveObjectTypes htType;

			try {
				htType = (JsonEnums.JsonSchemaNonPrimitiveObjectTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType(langType);
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}

			schema1.setLangType(langType);
			schema1.setHtType(htType);
			schema1.setProperties(mapSchema);

		} else if (obj instanceof Set) {
			visited.get().put(obj, path);

			ArrayList<JsonSchema> setSchema = new ArrayList<>();
			int index = 0;

			for (Object e : (Set<?>) obj) {
				setSchema.add(JsonSchemaGenerator.generateSchemaInternal(e, includeValue, path + "[" + index + "]"));
				index++;
			}

			JsonSchemaNonPrimitiveCollection schema1 = new JsonSchemaNonPrimitiveCollection();

			String langType = obj.getClass().getName();
			if (langType.endsWith("SetN")) {
				langType = "java.util.HashSet";
			}

			JsonEnums.JsonSchemaNonPrimitiveCollectionTypes htType;

			try {
				htType = (JsonEnums.JsonSchemaNonPrimitiveCollectionTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType(langType);
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.UNORDERED_LIST;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}

			schema1.setLangType(langType);
			schema1.setHtType(htType);
			schema1.setItems(setSchema);

		} else if (obj.getClass().isArray()) {
			visited.get().put(obj, path);

			ArrayList<JsonSchema> arraySchema = new ArrayList<>();
			int length = Array.getLength(obj);

			for (int i = 0; i < length; i++) {
				Object element = Array.get(obj, i);
				arraySchema
						.add(JsonSchemaGenerator.generateSchemaInternal(element, includeValue, path + "[" + i + "]"));
			}

			String langType = obj.getClass().getName();
			if (langType.endsWith("ListN")) {
				langType = "java.util.ArrayList";
			}

			JsonSchemaNonPrimitiveCollection schema1 = new JsonSchemaNonPrimitiveCollection();

			JsonEnums.JsonSchemaNonPrimitiveCollectionTypes htType;

			try {
				htType = (JsonEnums.JsonSchemaNonPrimitiveCollectionTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType("Array");
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaNonPrimitiveCollectionTypes.ORDERED_LIST;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}

			schema1.setLangType(langType);
			schema1.setHtType(htType);
			schema1.setItems(arraySchema);

		} else if (obj instanceof OffsetDateTime) {
			JsonEnums.JsonSchemaPrimitiveTypes htType;
			OffsetDateTime dateTime = (OffsetDateTime) obj;
			schema = new JsonSchemaPrimitive();
			String langType = dateTime.getClass().getName();
			try {
				htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType("java.time.OffsetDateTime");
			} catch (Exception exception) {
				htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}
			String string = dateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
			((JsonSchemaPrimitive) schema).setLangType(langType);
			((JsonSchemaPrimitive) schema).setHtType(htType);
			if (includeValue) {
				((JsonSchemaPrimitive) schema).setValue(string);
			} else {
				((JsonSchemaPrimitive) schema).setValue(null);
			}
		} else if (obj instanceof LocalDateTime) {
			JsonEnums.JsonSchemaPrimitiveTypes htType;
			LocalDateTime dateTime = (LocalDateTime) obj;
			schema = new JsonSchemaPrimitive();
			String langType = dateTime.getClass().getName();
			try {
				htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType("LocalDateTime");
			} catch (Exception exception) {
				htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}
			String string = dateTime.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
			((JsonSchemaPrimitive) schema).setLangType(langType);
			((JsonSchemaPrimitive) schema).setHtType(htType);
			if (includeValue) {
				((JsonSchemaPrimitive) schema).setValue(string);
			} else {
				((JsonSchemaPrimitive) schema).setValue(null);
			}
		} else if (obj.getClass().getName().equals("java.sql.Date")) {
			JsonEnums.JsonSchemaPrimitiveTypes htType;
			schema = new JsonSchemaPrimitive();
			String langType = obj.getClass().getName();
			try {
				htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType(String.class.getName());
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}
			String value = obj.toString();
			((JsonSchemaPrimitive) schema).setLangType(langType);
			((JsonSchemaPrimitive) schema).setHtType(htType);
			if (includeValue) {
				((JsonSchemaPrimitive) schema).setValue(value);
			} else {
				((JsonSchemaPrimitive) schema).setValue(null);
			}
		} else if (obj.getClass().getName().equals("java.sql.Time")) {
			JsonEnums.JsonSchemaPrimitiveTypes htType;
			schema = new JsonSchemaPrimitive();
			String langType = obj.getClass().getName();
			try {
				htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType(String.class.getName());
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}
			String value = obj.toString();
			((JsonSchemaPrimitive) schema).setLangType(langType);
			((JsonSchemaPrimitive) schema).setHtType(htType);
			if (includeValue) {
				((JsonSchemaPrimitive) schema).setValue(value);
			} else {
				((JsonSchemaPrimitive) schema).setValue(null);
			}
		} else if (obj instanceof Instant) {
			JsonEnums.JsonSchemaPrimitiveTypes htType;
			schema = new JsonSchemaPrimitive();
			String langType = obj.getClass().getName();
			try {
				htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
						.getJsonSchemaType(String.class.getName());
			} catch (Exception e) {
				htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
				SdkLogger.err("Could not fetch htType for langType: " + langType);
			}
			String value = ((Instant) obj).atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
			((JsonSchemaPrimitive) schema).setLangType(langType);
			((JsonSchemaPrimitive) schema).setHtType(htType);
			if (includeValue) {
				((JsonSchemaPrimitive) schema).setValue(value);
			} else {
				((JsonSchemaPrimitive) schema).setValue(null);
			}
		} else {
			if ("java.sql.Timestamp".equals(obj.getClass().getName())) {
				JsonEnums.JsonSchemaPrimitiveTypes htType;
				schema = new JsonSchemaPrimitive();
				String langType = obj.getClass().getName();
				try {
					htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
							.getJsonSchemaType("java.time.OffsetDateTime");
				} catch (Exception e) {
					htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
					SdkLogger.err("Could not fetch htType for langType: " + langType);
				}
				try {
					Method toInstantMethod = obj.getClass().getMethod("toInstant", new Class[0]);
					Object object = toInstantMethod.invoke(obj, new Object[0]);
					Class<?> instantClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.time.Instant");
					Class<?> zoneOffsetClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(),
							"java.time.ZoneOffset");
					Field utcField = zoneOffsetClass.getField("UTC");
					Object utcOffset = utcField.get(null);
					Method atOffsetMethod = instantClass.getMethod("atOffset", zoneOffsetClass);
					Object offsetDateTime = atOffsetMethod.invoke(object, utcOffset);
					Class<?> offsetDateTimeClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(),
							"java.time.OffsetDateTime");
					Class<?> formatterClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(),
							"java.time.format.DateTimeFormatter");
					Field isoOffsetField = formatterClass.getField("ISO_OFFSET_DATE_TIME");
					Object isoOffsetFormatter = isoOffsetField.get(null);
					Method formatMethod = offsetDateTimeClass.getMethod("format", formatterClass);
					String value = (String) formatMethod.invoke(offsetDateTime, isoOffsetFormatter);
					((JsonSchemaPrimitive) schema).setLangType(langType);
					((JsonSchemaPrimitive) schema).setHtType(htType);
					((JsonSchemaPrimitive) schema).setValue(includeValue ? value : null);
				} catch (Exception e) {
					throw new RuntimeException("Failed to generate schema for java.sql.Timestamp", e);
				}
			}
			if (obj instanceof Date) {
				JsonEnums.JsonSchemaPrimitiveTypes htType;
				Date date = (Date) obj;
				schema = new JsonSchemaPrimitive();
				String langType = date.getClass().getName();
				try {
					htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
							.getJsonSchemaType(String.class.getName());
				} catch (Exception exception) {
					htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
					SdkLogger.err("Could not fetch htType for langType: " + langType);
				}
				String string = date.toInstant().atOffset(ZoneOffset.UTC)
						.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
				((JsonSchemaPrimitive) schema).setLangType(langType);
				((JsonSchemaPrimitive) schema).setHtType(htType);
				if (includeValue) {
					((JsonSchemaPrimitive) schema).setValue(string);
				} else {
					((JsonSchemaPrimitive) schema).setValue(null);
				}
			} else if (obj instanceof Optional) {
				visited.get().put(obj, path);

				Optional<?> optional = (Optional<?>) obj;
				JsonSchemaNonPrimitiveObject schema1 = new JsonSchemaNonPrimitiveObject();

				String langType = Optional.class.getName();
				JsonEnums.JsonSchemaNonPrimitiveObjectTypes htType;

				try {
					htType = (JsonEnums.JsonSchemaNonPrimitiveObjectTypes) JavaToJsonSchemaTypeMapping
							.getJsonSchemaType("Optional");
				} catch (Exception e) {
					htType = JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT;
					SdkLogger.err("Could not fetch htType for langType: " + langType);
				}

				Object value = optional.isPresent() ? optional.get() : null;

				LinkedHashMap<Object, JsonSchema> mapSchema = new LinkedHashMap<>();

				String valuePath = path.isEmpty() ? "value" : path + ".value";

				mapSchema.put("value", JsonSchemaGenerator.generateSchemaInternal(value, includeValue, valuePath));

				schema1.setLangType(langType);
				schema1.setHtType(htType);

				if (includeValue) {
					schema1.setProperties(mapSchema);
				} else {
					schema1.setProperties(null);
				}

			} else if (JsonSchemaStringConstants.JODA_CLASSES_WITH_PARSE_METHOD.contains(obj.getClass().getName())) {
				schema = new JsonSchemaPrimitive();
				String langType = obj.getClass().getName();
				JsonEnums.JsonSchemaPrimitiveTypes htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
				String value = obj.toString();
				((JsonSchemaPrimitive) schema).setLangType(langType);
				((JsonSchemaPrimitive) schema).setHtType(htType);
				((JsonSchemaPrimitive) schema).setValue(includeValue ? value : null);
			} else {
				if (JsonSchemaStringConstants.JODA_CLASSES_WITHOUT_PARSE_METHOD.contains(obj.getClass().getName())) {
					schema = new JsonSchemaPrimitive();
					String langType = obj.getClass().getName();
					JsonEnums.JsonSchemaPrimitiveTypes htType = JsonEnums.JsonSchemaPrimitiveTypes.NUMBER;
					try {
						String methodName = "get" + langType.substring(langType.lastIndexOf(46) + 1);
						Method method = obj.getClass().getMethod(methodName, new Class[0]);
						Object valueObj = method.invoke(obj, new Object[0]);
						String value = valueObj.toString();
						((JsonSchemaPrimitive) schema).setLangType(langType);
						((JsonSchemaPrimitive) schema).setHtType(htType);
						((JsonSchemaPrimitive) schema).setValue(includeValue ? value : null);
					} catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
						throw new RuntimeException("Could not fetch value for langType: " + langType, e);
					}
				}
				if (obj.getClass().getName().equals("org.joda.time.DateTimeZone")
						|| obj.getClass().getName().equals("org.joda.time.tz.CachedDateTimeZone")) {
					schema = new JsonSchemaPrimitive();
					String langType = obj.getClass().getName();
					JsonEnums.JsonSchemaPrimitiveTypes htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
					try {
						Method getIdMethod = obj.getClass().getMethod("getID", new Class[0]);
						Object object = getIdMethod.invoke(obj, new Object[0]);
						String value = object.toString();
						((JsonSchemaPrimitive) schema).setLangType(langType);
						((JsonSchemaPrimitive) schema).setHtType(htType);
						((JsonSchemaPrimitive) schema).setValue(includeValue ? value : null);
					} catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
						throw new RuntimeException("Could not fetch DateTimeZone ID for langType: " + langType, e);
					}
				}
				if (obj.getClass().getName().equals("org.joda.time.Partial")) {
					schema = new JsonSchemaNonPrimitiveObject();
					String langType = obj.getClass().getName();
					JsonEnums.JsonSchemaNonPrimitiveObjectTypes htType = JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT;
					try {
						Method getFieldTypesMethod = obj.getClass().getMethod("getFieldTypes", new Class[0]);
						Method method = obj.getClass().getMethod("getValue", Integer.TYPE);
						Object[] fieldTypes = (Object[]) getFieldTypesMethod.invoke(obj, new Object[0]);
						LinkedHashMap<Object, JsonSchema> partialValues = new LinkedHashMap<Object, JsonSchema>();
						for (int i = 0; i < fieldTypes.length; ++i) {
							String fieldName = fieldTypes[i].toString();
							int fieldValue = (Integer) method.invoke(obj, i);
							partialValues.put(fieldName, JsonSchemaGenerator.generateSchema(fieldValue, includeValue));
						}
						((JsonSchemaNonPrimitiveObject) schema).setLangType(langType);
						((JsonSchemaNonPrimitiveObject) schema).setHtType(htType);
						((JsonSchemaNonPrimitiveObject) schema).setProperties(partialValues);
					} catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
						throw new RuntimeException("Could not serialize Partial for langType: " + langType, e);
					}
				}
				if (obj instanceof UUID) {
					JsonEnums.JsonSchemaPrimitiveTypes htType;
					schema = new JsonSchemaPrimitive();
					String langType = UUID.class.getName();
					try {
						htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
								.getJsonSchemaType(langType);
					} catch (Exception e) {
						htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
						SdkLogger.err("Could not fetch htType for langType: " + langType);
					}
					String value = String.valueOf(obj);
					((JsonSchemaPrimitive) schema).setLangType(langType);
					((JsonSchemaPrimitive) schema).setHtType(htType);
					if (includeValue) {
						((JsonSchemaPrimitive) schema).setValue(value);
					} else {
						((JsonSchemaPrimitive) schema).setValue(null);
					}
				} else if (obj instanceof Class) {
					schema = new JsonSchemaPrimitive();
					String langType = obj.getClass().getName();
					JsonEnums.JsonSchemaPrimitiveTypes htType = JsonEnums.JsonSchemaPrimitiveTypes.UNDEFINED;
					((JsonSchemaPrimitive) schema).setLangType(langType);
					((JsonSchemaPrimitive) schema).setHtType(htType);
					((JsonSchemaPrimitive) schema).setValue(((Class) obj).getName());
				} else if (obj instanceof StringReader) {
					JsonEnums.JsonSchemaPrimitiveTypes htType;
					StringReader reader = (StringReader) obj;
					StringBuilder content = new StringBuilder();
					try {
						int charValue;
						reader.reset();
						while ((charValue = reader.read()) != -1) {
							content.append((char) charValue);
						}
						reader.reset();
					} catch (IOException e) {
						e.printStackTrace();
					}
					schema = new JsonSchemaPrimitive();
					try {
						htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
								.getJsonSchemaType(String.class.getName());
					} catch (Exception exception) {
						htType = JsonEnums.JsonSchemaPrimitiveTypes.STRING;
						SdkLogger.err("Could not fetch htType for langType: " + StringReader.class.getName());
					}
					((JsonSchemaPrimitive) schema).setLangType(String.class.getName());
					((JsonSchemaPrimitive) schema).setHtType(htType);
					((JsonSchemaPrimitive) schema).setValue(content.toString());
				} else if (obj instanceof Throwable) {
					Field[] declaredFields;
					Throwable[] suppressed;
					Throwable throwable = (Throwable) obj;
					JsonSchemaNonPrimitiveObject exceptionSchema = new JsonSchemaNonPrimitiveObject();
					exceptionSchema.setKeyLangSubType(JsonEnums.JsonSchemaNonPrimitiveObjectTypes.EXCEPTION.toString());
					String langType = obj.getClass().getName();
					LinkedHashMap<Object, JsonSchema> linkedHashMap = new LinkedHashMap<Object, JsonSchema>();
					linkedHashMap.put("message", JsonSchemaGenerator.generateSchemaInternal(throwable.getMessage(),
							includeValue, path + ".message"));
					linkedHashMap.put("localizedMessage", JsonSchemaGenerator.generateSchemaInternal(
							throwable.getLocalizedMessage(), includeValue, path + ".localizedMessage"));
					ArrayList stackTraceList = new ArrayList();
					for (StackTraceElement ste : throwable.getStackTrace()) {
						LinkedHashMap<String, Object> steData = new LinkedHashMap<String, Object>();
						steData.put("declaringClass", ste.getClassName());
						steData.put("methodName", ste.getMethodName());
						steData.put("fileName", ste.getFileName());
						steData.put("lineNumber", ste.getLineNumber());
						stackTraceList.add(steData);
					}
					linkedHashMap.put("stackTrace", JsonSchemaGenerator.generateSchemaInternal(stackTraceList,
							includeValue, path + ".stackTrace"));
					if (throwable.getCause() != null) {
						linkedHashMap.put("cause", JsonSchemaGenerator.generateSchemaInternal(throwable.getCause(),
								includeValue, path + ".cause"));
					}
					if ((suppressed = throwable.getSuppressed()) != null && suppressed.length > 0) {
						linkedHashMap.put("suppressed", JsonSchemaGenerator.generateSchemaInternal(suppressed,
								includeValue, path + ".suppressed"));
					}
					for (Field field : declaredFields = throwable.getClass().getDeclaredFields()) {
						if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic())
							continue;
						field.setAccessible(true);
						String fieldName = field.getName();
						if (linkedHashMap.containsKey(fieldName))
							continue;
						try {
							Object fieldValue = field.get(throwable);
							linkedHashMap.put(fieldName, JsonSchemaGenerator.generateSchemaInternal(fieldValue,
									includeValue, path + "." + fieldName));
						} catch (IllegalAccessException e) {
							SdkLogger.err("Could not access field: " + fieldName);
						}
					}
					exceptionSchema.setLangType(langType);
					exceptionSchema.setHtType(JsonEnums.JsonSchemaNonPrimitiveObjectTypes.OBJECT);
					exceptionSchema.setProperties(linkedHashMap);
					schema = exceptionSchema;
				} else {
					Class<?> clobClass = null;
					try {
						clobClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.sql.Clob");
					} catch (ClassNotFoundException | URISyntaxException e) {
						e.printStackTrace();
					}
					if (clobClass != null && clobClass.isInstance(obj)) {
						try {
							long length = (Long) clobClass.getMethod("length", new Class[0]).invoke(obj, new Object[0]);
							String string = (String) clobClass.getMethod("getSubString", Long.TYPE, Integer.TYPE)
									.invoke(obj, 1, (int) length);
							schema = new JsonSchemaPrimitive();
							JsonEnums.JsonSchemaPrimitiveTypes htType = (JsonEnums.JsonSchemaPrimitiveTypes) JavaToJsonSchemaTypeMapping
									.getJsonSchemaType(String.class.getName());
							((JsonSchemaPrimitive) schema).setLangType(String.class.getName());
							((JsonSchemaPrimitive) schema).setHtType(htType);
							((JsonSchemaPrimitive) schema).setValue(string.toString());
						} catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
							e.printStackTrace();
						}
					} else {
						visited.get().put(obj, path);
						LinkedHashMap<Object, JsonSchema> properties = new LinkedHashMap<Object, JsonSchema>();
						for (Class<?> clazz = obj.getClass(); !clazz.equals(Object.class)
								&& clazz != null; clazz = clazz.getSuperclass()) {
							Field[] sortedFields;
							Field[] fieldArray = clazz.getDeclaredFields();
							for (Field field : sortedFields = (Field[]) Arrays.stream(fieldArray)
									.sorted(Comparator.comparing(Field::getName)).toArray(Field[]::new)) {
								String fieldPath;
								if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic())
									continue;
								try {
									field.setAccessible(true);
								} catch (Exception e) {
									SdkLogger.err("Could not set field accessible: " + field.getName() + " in class: "
											+ clazz.getName());
									continue;
								}
								Object value = field.get(obj);
								String string = fieldPath = path.isEmpty() ? field.getName()
										: path + "." + field.getName();
								if (properties.containsKey(field.getName()))
									continue;
								properties.put(field.getName(),
										JsonSchemaGenerator.generateSchemaInternal(value, includeValue, fieldPath));
							}
						}
						schema = new JsonSchemaNonPrimitiveObject();
						String string = obj.getClass().getName();
						JsonEnums.JsonSchemaNonPrimitiveObjectTypes htType = (JsonEnums.JsonSchemaNonPrimitiveObjectTypes) JavaToJsonSchemaTypeMapping
								.getJsonSchemaType(string);
						((JsonSchemaNonPrimitiveObject) schema).setLangType(string);
						((JsonSchemaNonPrimitiveObject) schema).setHtType(htType);
						((JsonSchemaNonPrimitiveObject) schema).setProperties(properties);
					}
				}
			}
		}
		return schema;
	}
}
