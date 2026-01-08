package onoark.javaagent.bootstrap.jsonschema;

import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URISyntaxException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.internal.LinkedTreeMap;
import onoark.javaagent.bootstrap.AgentClassLoader;
import onoark.javaagent.bootstrap.AgentClassLoaderWrapper;
import onoark.javaagent.bootstrap.AgentJar;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaParser;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaStringConstants;
import onoark.javaagent.bootstrap.jsonschema.JsonEnums;

public class JsonSchemaParser {
    private final Map<String, Object> referencePaths = new HashMap<String, Object>();

    private static Object createObjectUsingTraditionalWay(Class<?> targetClass) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        Constructor<?> constructor;
        Object obj = null;
        Constructor<?>[] constructors = targetClass.getConstructors();
        if (constructors.length == 0) {
            constructors = targetClass.getDeclaredConstructors();
        }
        if ((constructor = constructors[0]).getParameterCount() > 0) {
            Object[] args = new Object[constructor.getParameterCount()];
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            for (int i = 0; i < constructor.getParameterCount(); ++i) {
                Class<?> type = parameterTypes[i];
                if (type == Integer.TYPE || type == Double.TYPE || type == Float.TYPE || type == Long.TYPE || type == Short.TYPE || type == Byte.TYPE) {
                    args[i] = 0;
                    continue;
                }
                if (type == Boolean.TYPE) {
                    args[i] = false;
                    continue;
                }
                if (type == Character.TYPE) {
                    args[i] = Character.valueOf('\u0000');
                    continue;
                }
                if (type == List.class) {
                    args[i] = new ArrayList();
                    continue;
                }
                if (type == Map.class) {
                    args[i] = new HashMap();
                    continue;
                }
                if (type == Set.class) {
                    args[i] = new HashSet();
                    continue;
                }
                if (type == String.class) {
                    args[i] = "";
                    continue;
                }
                if (type.toString().equals("interface org.springframework.data.domain.Pageable")) {
                    try {
                        Class<?> pageRequestClass = AgentClassLoader.loadApplicationClass("org.springframework.data.domain.PageRequest");
                        Method ofMethod = pageRequestClass.getDeclaredMethod("of", Integer.TYPE, Integer.TYPE);
                        ofMethod.setAccessible(true);
                        args[i] = ofMethod.invoke(null, 0, Integer.MAX_VALUE);
                    }
                    catch (Exception e) {
                        args[i] = null;
                    }
                    continue;
                }
                args[i] = null;
            }
            constructor.setAccessible(true);
            obj = constructor.newInstance(args);
        } else {
            constructor.setAccessible(true);
            obj = constructor.newInstance(new Object[0]);
        }
        return obj;
    }

    private static Object createObjectUsingUnsafe(Class<?> c) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field f = unsafeClass.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            Object unsafe = f.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return allocateInstance.invoke(unsafe, c);
        }
        catch (Exception unsafeClass) {
            try {
                Method getConstructorId = ObjectStreamClass.class.getDeclaredMethod("getConstructorId", Class.class);
                getConstructorId.setAccessible(true);
                int constructorId = (Integer)getConstructorId.invoke(null, Object.class);
                Method newInstance = ObjectStreamClass.class.getDeclaredMethod("newInstance", Class.class, Integer.TYPE);
                newInstance.setAccessible(true);
                return newInstance.invoke(null, c, constructorId);
            }
            catch (Exception getConstructorId) {
                Method newInstance = ObjectInputStream.class.getDeclaredMethod("newInstance", Class.class, Class.class);
                newInstance.setAccessible(true);
                return newInstance.invoke(null, c, Object.class);
            }
        }
    }

    public Object generateObjectFromJsonSchema(String jsonSchema) throws Exception {
        Gson gson = new Gson();
        if (Objects.equals(jsonSchema, "null") || jsonSchema.isEmpty()) {
            return null;
        }
        JsonObject schemaObject = gson.fromJson(jsonSchema, JsonObject.class);
        return this.generateObjectFromSchema(schemaObject, "");
    }

    /*
     * WARNING - void declaration
     */
    public Object generateObjectFromSchema(JsonObject schema, String path) throws Exception {
        Class<?> targetClass;
        String keyLangSubType;
        if (schema.has("ref")) {
            String refPath = schema.get("ref").getAsString();
            if (this.referencePaths.containsKey(refPath)) {
                return this.referencePaths.get(refPath);
            }
            throw new IllegalArgumentException("Reference path not found: " + refPath);
        }
        String langType = schema.get("langType").getAsString();
        String string = keyLangSubType = schema.get("keyLangSubType") != null ? schema.get("keyLangSubType").getAsString() : "";
        if (langType.equals("null")) {
            return null;
        }
        if (langType.contains(".")) {
            try {
                targetClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), langType);
            }
            catch (Exception e) {
                targetClass = AgentClassLoader.loadApplicationClass(langType);
            }
        } else {
            targetClass = Class.forName(langType);
        }
        Object obj = null;
        if (langType.equals("java.lang.Byte[]")) {
            JsonArray items = schema.getAsJsonObject().getAsJsonArray("items");
            Byte[] byteObjectArray = new Byte[items.size()];
            this.referencePaths.put(path, byteObjectArray);
            if (items.isEmpty()) {
                return byteObjectArray;
            }
            for (int i = 0; i < items.size(); ++i) {
                JsonElement jsonElement = items.get(i);
                Class<?> clazz = this.getClassFromJsonElement(jsonElement);
                if (clazz == null || !clazz.equals(Byte.class)) continue;
                Object object = this.generateObjectFromSchema((JsonObject)jsonElement, path + "[" + i + "]");
                if (object instanceof Byte) {
                    byteObjectArray[i] = (Byte)object;
                    continue;
                }
                if (object == null) {
                    byteObjectArray[i] = null;
                    continue;
                }
                throw new IllegalArgumentException("Expected a Byte object but got " + object.getClass().getName());
            }
            return byteObjectArray;
        }
        if (langType.equals("org.springframework.messaging.MessageHeaders")) {
            JsonObject properties = schema.getAsJsonObject("properties");
            LinkedHashMap<String, Object> headerMap = new LinkedHashMap<String, Object>();
            this.referencePaths.put(path, headerMap);
            ArrayList<Map.Entry<String, JsonElement>> sortedEntries = new ArrayList<Map.Entry<String, JsonElement>>(properties.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            for (Map.Entry entry : sortedEntries) {
                String key = (String)entry.getKey();
                Object value = this.generateObjectFromSchema(((JsonElement)entry.getValue()).getAsJsonObject(), path + "." + key);
                headerMap.put(key, value);
            }
            try {
                Class<?> clazz = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "org.springframework.messaging.MessageHeaders");
                Constructor<?> constructor = clazz.getConstructor(Map.class);
                Object messageHeaders = constructor.newInstance(headerMap);
                this.referencePaths.put(path, messageHeaders);
                return messageHeaders;
            }
            catch (Exception exception) {
                SdkLogger.err("Could not instantiate MessageHeaders: " + exception.getMessage());
                return headerMap;
            }
        }
        if (langType.startsWith("[")) {
            JsonArray items = schema.getAsJsonObject().getAsJsonArray("items");
            Object array = Array.newInstance(targetClass.getComponentType(), items.size());
            this.referencePaths.put(path, array);
            for (int i = 0; i < items.size(); ++i) {
                JsonElement jsonElement = items.get(i);
                Object object = this.generateObjectFromSchema((JsonObject)jsonElement, path + "[" + i + "]");
                Array.set(array, i, object);
            }
            return array;
        }
        if (langType.equals("java.util.ArrayList") || langType.equals("java.util.Arrays$ArrayList")) {
            JsonArray items = schema.getAsJsonObject().getAsJsonArray("items");
            ArrayList list = new ArrayList();
            this.referencePaths.put(path, list);
            if (items.isEmpty()) {
                return langType.equals("java.util.Arrays$ArrayList") ? Arrays.asList(new Object[0]) : list;
            }
            int index = 0;
            for (JsonElement jsonElement : items) {
                Class<?> itemClass = this.getClassFromJsonElement(jsonElement);
                if (itemClass == null) {
                    list.add(null);
                    continue;
                }
                Object object = this.generateObjectFromSchema((JsonObject)jsonElement, path + "[" + index + "]");
                list.add(itemClass.cast(object));
                ++index;
            }
            return langType.equals("java.util.Arrays$ArrayList") ? Arrays.asList(list) : list;
        }
        if (langType.equals("java.util.HashMap")) {
            JsonObject properties = schema.getAsJsonObject("properties");
            HashMap map = new HashMap();
            this.referencePaths.put(path, map);
            if (properties.isEmpty()) {
                return map;
            }
            ArrayList<Map.Entry<String, JsonElement>> sortedEntries = new ArrayList<Map.Entry<String, JsonElement>>(properties.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            for (Map.Entry entry : sortedEntries) {
                Class<?> keyClass = ((String)entry.getKey()).getClass();
                Class<?> valueClass = this.getClassFromJsonElement((JsonElement)entry.getValue());
                if (valueClass == null) continue;
                Object key = keyClass.cast(entry.getKey());
                Object value = this.generateObjectFromSchema((JsonObject)entry.getValue(), path + "." + (String)entry.getKey());
                map.put(key, value);
            }
            return map;
        }
        if (langType.equals("java.util.concurrent.ConcurrentHashMap")) {
            JsonObject properties = schema.getAsJsonObject("properties");
            ConcurrentHashMap map = new ConcurrentHashMap();
            this.referencePaths.put(path, map);
            if (properties.isEmpty()) {
                return map;
            }
            ArrayList<Map.Entry<String, JsonElement>> sortedEntries = new ArrayList<Map.Entry<String, JsonElement>>(properties.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            for (Map.Entry entry : sortedEntries) {
                Class<?> keyClass = ((String)entry.getKey()).getClass();
                Class<?> valueClass = this.getClassFromJsonElement((JsonElement)entry.getValue());
                if (valueClass == null) continue;
                Object key = keyClass.cast(entry.getKey());
                Object value = this.generateObjectFromSchema((JsonObject)entry.getValue(), path + "." + (String)entry.getKey());
                map.put(key, value);
            }
            return map;
        }
        if (langType.equals("java.lang.Class")) {
            String className = schema.get("value").getAsString();
            return AgentClassLoader.loadApplicationClass(className);
        }
        if (langType.equals("java.util.LinkedList")) {
            JsonArray items = schema.getAsJsonObject().getAsJsonArray("items");
            LinkedList list = new LinkedList();
            this.referencePaths.put(path, list);
            if (items.isEmpty()) {
                return list;
            }
            int index = 0;
            for (JsonElement jsonElement : items) {
                Class<?> itemClass = this.getClassFromJsonElement(jsonElement);
                if (itemClass == null) {
                    list.add(null);
                    continue;
                }
                Object object = this.generateObjectFromSchema((JsonObject)jsonElement, path + "[" + index + "]");
                list.add(itemClass.cast(object));
                ++index;
            }
            return list;
        }
        if (langType.equals("java.util.TreeSet")) {
            JsonArray items = schema.getAsJsonObject().getAsJsonArray("items");
            TreeSet set = new TreeSet();
            this.referencePaths.put(path, set);
            if (items.isEmpty()) {
                return set;
            }
            int index = 0;
            for (JsonElement jsonElement : items) {
                Class<?> itemClass = this.getClassFromJsonElement(jsonElement);
                if (itemClass == null) continue;
                Object object = this.generateObjectFromSchema((JsonObject)jsonElement, path + "[" + index + "]");
                set.add(itemClass.cast(object));
                ++index;
            }
            return set;
        }
        if (langType.equals("java.util.TreeMap")) {
            JsonObject properties = schema.getAsJsonObject("properties");
            TreeMap map = new TreeMap();
            this.referencePaths.put(path, map);
            if (properties.isEmpty()) {
                return map;
            }
            ArrayList<Map.Entry<String, JsonElement>> sortedEntries = new ArrayList<Map.Entry<String, JsonElement>>(properties.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            for (Map.Entry entry : sortedEntries) {
                Class<?> keyClass = ((String)entry.getKey()).getClass();
                Class<?> valueClass = this.getClassFromJsonElement((JsonElement)entry.getValue());
                if (valueClass == null) continue;
                Object key = keyClass.cast(entry.getKey());
                Object value = this.generateObjectFromSchema((JsonObject)entry.getValue(), path + "." + (String)entry.getKey());
                map.put(key, value);
            }
            return map;
        }
        if (langType.equals("java.util.LinkedHashMap")) {
            JsonObject properties = schema.getAsJsonObject("properties");
            LinkedHashMap map = new LinkedHashMap();
            this.referencePaths.put(path, map);
            if (properties.isEmpty()) {
                return map;
            }
            ArrayList<Map.Entry<String, JsonElement>> sortedEntries = new ArrayList<Map.Entry<String, JsonElement>>(properties.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            for (Map.Entry entry : sortedEntries) {
                Class<?> keyClass = ((String)entry.getKey()).getClass();
                Class<?> valueClass = this.getClassFromJsonElement((JsonElement)entry.getValue());
                if (valueClass == null) continue;
                Object key = keyClass.cast(entry.getKey());
                Object value = this.generateObjectFromSchema((JsonObject)entry.getValue(), path + "." + (String)entry.getKey());
                map.put(key, value);
            }
            return map;
        }
        if (langType.equals("java.util.LinkedHashSet")) {
            JsonArray items = schema.getAsJsonObject().getAsJsonArray("items");
            LinkedHashSet set = new LinkedHashSet();
            this.referencePaths.put(path, set);
            if (items.isEmpty()) {
                return set;
            }
            int index = 0;
            for (JsonElement jsonElement : items) {
                Class<?> itemClass = this.getClassFromJsonElement(jsonElement);
                if (itemClass == null) continue;
                Object object = this.generateObjectFromSchema((JsonObject)jsonElement, path + "[" + index + "]");
                set.add(itemClass.cast(object));
                ++index;
            }
            return set;
        }
        if (langType.equals("java.util.Collections$UnmodifiableMap")) {
            JsonObject properties = schema.getAsJsonObject("properties");
            LinkedHashMap map = new LinkedHashMap();
            this.referencePaths.put(path, map);
            if (properties.isEmpty()) {
                return Collections.unmodifiableMap(map);
            }
            ArrayList<Map.Entry<String, JsonElement>> sortedEntries = new ArrayList<Map.Entry<String, JsonElement>>(properties.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            for (Map.Entry entry : sortedEntries) {
                Class<?> keyClass = ((String)entry.getKey()).getClass();
                Class<?> valueClass = this.getClassFromJsonElement((JsonElement)entry.getValue());
                if (valueClass == null) continue;
                Object key = keyClass.cast(entry.getKey());
                Object value = this.generateObjectFromSchema((JsonObject)entry.getValue(), path + "." + (String)entry.getKey());
                map.put(key, value);
            }
            return Collections.unmodifiableMap(map);
        }
		if (targetClass.isEnum()) {
			String enumValue = schema.get("value").getAsString();

			@SuppressWarnings("unchecked")
			Class<? extends Enum> enumClass = (Class<? extends Enum>) targetClass;

			return Enum.valueOf(enumClass, enumValue);
		}

        if (langType.startsWith("[L")) {
            JsonArray items = schema.getAsJsonObject().getAsJsonArray("items");
            Object array = Array.newInstance(targetClass.getComponentType(), items.size());
            this.referencePaths.put(path, array);
            for (int i = 0; i < items.size(); ++i) {
                Array.set(array, i, this.generateObjectFromSchema(items.get(i).getAsJsonObject(), path + "[" + i + "]"));
            }
            return array;
        }
        
		if (langType.endsWith("[]")) {

			JsonArray listValue = schema.getAsJsonObject().getAsJsonArray("items");

			if (listValue == null || listValue.isEmpty()) {
				return Array.newInstance(targetClass.getComponentType(), 0);
			}

			Class<?> componentType = targetClass.getComponentType();
			Object array = Array.newInstance(componentType, listValue.size());

			this.referencePaths.put(path, array);

			for (int i = 0; i < listValue.size(); i++) {
				Object element = this.generateObjectFromSchema(listValue.get(i).getAsJsonObject(),
						path + "[" + i + "]");
				Array.set(array, i, element);
			}

			return array;
		}

        if (langType.equals("Optional")) {
            JsonObject properties = schema.getAsJsonObject("properties");
            Object valuePath = path.isEmpty() ? "value" : path + ".value";
            Object optional = this.generateObjectFromSchema((JsonObject)properties.get("value"), (String)valuePath);
            return Optional.ofNullable(optional);
        }
        if (langType.equals("java.lang.String")) {
            return schema.get("value").getAsString();
        }
        if (langType.equals("java.util.UUID")) {
            return UUID.fromString(schema.get("value").getAsString());
        }
        if ("java.time.OffsetDateTime".equals(langType)) {
            return OffsetDateTime.parse(schema.get("value").getAsString());
        }
        if ("java.time.LocalDateTime".equals(langType)) {
            return OffsetDateTime.parse(schema.get("value").getAsString()).toLocalDateTime();
        }
        if ("java.time.Instant".equals(langType)) {
            String value = schema.get("value").getAsString();
            Class<?> instantClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.time.Instant");
            Method parseMethod = instantClass.getMethod("parse", CharSequence.class);
            return parseMethod.invoke(null, value);
        }
        if ("java.sql.Timestamp".equals(langType)) {
            String valueStr = schema.get("value").getAsString();
            Class<?> instantClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.time.Instant");
            Method parseMethod = instantClass.getMethod("parse", CharSequence.class);
            Object object = parseMethod.invoke(null, valueStr);
            Class<?> clazz = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.time.ZoneId");
            Method systemDefaultMethod = clazz.getMethod("systemDefault", new Class[0]);
            Object systemZone = systemDefaultMethod.invoke(null, new Object[0]);
            Class<?> zonedDateTimeClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.time.ZonedDateTime");
            Method ofInstantMethod = zonedDateTimeClass.getMethod("ofInstant", instantClass, clazz);
            Object zonedDateTime = ofInstantMethod.invoke(null, object, systemZone);
            Class<?> localDateTimeClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.time.LocalDateTime");
            Method toLocalDateTimeMethod = zonedDateTimeClass.getMethod("toLocalDateTime", new Class[0]);
            Object localDateTime = toLocalDateTimeMethod.invoke(zonedDateTime, new Object[0]);
            Class<?> timestampClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.sql.Timestamp");
            Method valueOfMethod = timestampClass.getMethod("valueOf", localDateTimeClass);
            return valueOfMethod.invoke(null, localDateTime);
        }
        if (langType.equals("java.sql.Date")) {
            try {
                Class<?> dateClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.sql.Date");
                Method valueOfMethod = dateClass.getMethod("valueOf", String.class);
                return valueOfMethod.invoke(null, schema.get("value").getAsString());
            }
            catch (Exception e) {
                throw new RuntimeException("Failed to parse date using reflection: " + schema.get("value").getAsString(), e);
            }
        }
        if (langType.equals("java.util.Date")) {
            try {
                Class<?> instantClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.time.Instant");
                Method parse = instantClass.getMethod("parse", CharSequence.class);
                Object instant = parse.invoke(null, schema.get("value").getAsString());
                Class<?> clazz = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.util.Date");
                Method method = clazz.getMethod("from", instantClass);
                return method.invoke(null, instant);
            }
            catch (Exception e) {
                throw new RuntimeException("Failed to parse date using reflection: " + schema.get("value").getAsString(), e);
            }
        }
        if ("java.sql.Time".equals(langType)) {
            Class<?> timeClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(), "java.sql.Time");
            Method valueOfMethod = timeClass.getMethod("valueOf", String.class);
            return valueOfMethod.invoke(null, schema.get("value").getAsString());
        }
        if (JsonSchemaStringConstants.JODA_CLASSES_WITH_PARSE_METHOD.contains(langType)) {
            Class<?> jodaClass = AgentClassLoader.loadApplicationClass(langType);
            Method parseMethod = jodaClass.getMethod("parse", String.class);
            return parseMethod.invoke(null, schema.get("value").getAsString());
        }
        if (JsonSchemaStringConstants.JODA_CLASSES_WITHOUT_PARSE_METHOD.contains(langType)) {
            try {
                int intValue = Integer.parseInt(schema.get("value").getAsString());
                Class<?> jodaClass = AgentClassLoader.loadApplicationClass(langType);
                Method factoryMethod = jodaClass.getMethod(langType.substring(langType.lastIndexOf(46) + 1).toLowerCase(), Integer.TYPE);
                return factoryMethod.invoke(null, intValue);
            }
            catch (Exception e) {
                throw new RuntimeException("Could not deserialize Joda-Time class: " + langType, e);
            }
        }
        if (langType.equals("org.joda.time.DateTimeZone") || langType.equals("org.joda.time.tz.CachedDateTimeZone")) {
            try {
                Class<?> jodaClass = AgentClassLoader.loadApplicationClass(langType);
                Method forIdMethod = jodaClass.getMethod("forID", String.class);
                return forIdMethod.invoke(null, schema.get("value").getAsString());
            }
            catch (Exception e) {
                throw new RuntimeException("Could not deserialize DateTimeZone for langType: " + langType, e);
            }
        }
		if (langType.equals("org.joda.time.Partial")) {
			try {
				Class<?> jodaClass = AgentClassLoader.loadApplicationClass("org.joda.time.Partial");

				Class<?> fieldTypeClass = AgentClassLoader.loadApplicationClass("org.joda.time.DateTimeFieldType");

				Method withMethod = jodaClass.getMethod("with", fieldTypeClass, int.class);

				JsonObject properties = schema.getAsJsonObject("properties");

				Object partial = jodaClass.getDeclaredConstructor().newInstance();

				this.referencePaths.put(path, partial);

				for (Map.Entry<String, JsonElement> entry : properties.entrySet()) {

					String fieldName = entry.getKey();

					Object fieldValue = this.generateObjectFromSchema(entry.getValue().getAsJsonObject(),
							path + "." + fieldName);

					Method fieldTypeMethod = fieldTypeClass.getMethod(fieldName);
					Object fieldType = fieldTypeMethod.invoke(null);

					partial = withMethod.invoke(partial, fieldType, fieldValue);
				}

				return partial;

			} catch (Exception e) {
				throw new RuntimeException("Could not deserialize Partial for langType: " + langType, e);
			}
		}

        if ("java.lang.Number".equals(langType)) {
            return Double.parseDouble(schema.get("value").getAsString());
        }
        if ("java.lang.Character".equals(langType) || "char".equals(langType)) {
            return Character.valueOf(schema.get("value").getAsString().charAt(0));
        }
        if (langType.equals("java.lang.Integer") || langType.equals("int")) {
            return Integer.parseInt(schema.get("value").getAsString());
        }
        if (langType.equals("java.lang.Float") || langType.equals("float")) {
            return Float.valueOf(Float.parseFloat(schema.get("value").getAsString()));
        }
        if (langType.equals("java.lang.Double") || langType.equals("double")) {
            return Double.parseDouble(schema.get("value").getAsString());
        }
        if (langType.equals("java.lang.Long") || langType.equals("long")) {
            return Long.parseLong(schema.get("value").getAsString());
        }
        if (langType.equals("java.lang.Short") || langType.equals("short")) {
            return Short.parseShort(schema.get("value").getAsString());
        }
        if (langType.equals("java.lang.Byte") || langType.equals("byte")) {
            return Byte.parseByte(schema.get("value").getAsString());
        }
        if (langType.equals("java.lang.Boolean") || langType.equals("boolean")) {
            return Boolean.parseBoolean(schema.get("value").getAsString());
        }
        if (langType.equals("java.math.BigDecimal") || langType.equals("bigDecimal")) {
            return schema.get("value").getAsBigDecimal();
        }
        if (langType.equals("java.math.BigInteger") || langType.equals("bigInteger")) {
            return schema.get("value").getAsBigInteger();
        }
        if (langType.equals("hypertest.com.google.gson.internal.LinkedTreeMap")) {
            JsonObject properties = schema.getAsJsonObject("properties");
            LinkedTreeMap linkedTreeMap = new LinkedTreeMap();
            this.referencePaths.put(path, linkedTreeMap);
            if (properties.isEmpty()) {
                return linkedTreeMap;
            }
            ArrayList<Map.Entry<String, JsonElement>> sortedEntries = new ArrayList<Map.Entry<String, JsonElement>>(properties.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            for (Map.Entry entry : sortedEntries) {
                Class<?> keyClass = ((String)entry.getKey()).getClass();
                Class<?> valueClass = this.getClassFromJsonElement((JsonElement)entry.getValue());
                if (valueClass == null) continue;
                Object key = keyClass.cast(entry.getKey());
                Object value = this.generateObjectFromSchema((JsonObject)entry.getValue(), path + "." + (String)entry.getKey());
                linkedTreeMap.put(key, value);
            }
            return linkedTreeMap;
        }
        if (langType.equals("java.util.ImmutableCollections$List12")) {
            ArrayList list = new ArrayList();
            this.referencePaths.put(path, list);
            JsonArray items = schema.getAsJsonObject().getAsJsonArray("items");
            if (items.isEmpty()) {
                return list;
            }
            int index = 0;
            for (JsonElement jsonElement : items) {
                Class<?> itemClass = this.getClassFromJsonElement(jsonElement);
                if (itemClass == null) {
                    list.add(null);
                    continue;
                }
                Object object = this.generateObjectFromSchema((JsonObject)jsonElement, path + "[" + index + "]");
                list.add(itemClass.cast(object));
                ++index;
            }
            return List.copyOf(list);
        }
        if (langType.equals("java.util.Collections$SingletonList")) {
            JsonArray items = schema.getAsJsonObject().getAsJsonArray("items");
            if (items.isEmpty()) {
                return Collections.singletonList(null);
            }
            JsonElement item = items.get(0);
            Class<?> itemClass = this.getClassFromJsonElement(item);
            if (itemClass == null) {
                return Collections.singletonList(null);
            }
            Object object = this.generateObjectFromSchema((JsonObject)item, path + "[0]");
            return Collections.singletonList(itemClass.cast(object));
        }
        if ("java.util.HashSet".equals(langType)) {
            JsonArray listValue = schema.getAsJsonObject().getAsJsonArray("items");
            HashSet set = new HashSet();
            this.referencePaths.put(path, set);
            if (listValue.isEmpty()) {
                return set;
            }
            int index = 0;
            for (JsonElement jsonElement : listValue) {
                Class<?> itemClass = this.getClassFromJsonElement(jsonElement);
                if (itemClass == null) continue;
                Object hashSet = this.generateObjectFromSchema((JsonObject)jsonElement, path + "[" + index + "]");
                set.add(itemClass.cast(hashSet));
                ++index;
            }
            return set;
        }
        if (this.isExceptionSchema(langType, keyLangSubType)) {
            JsonElement jsonElement;
            Object suppressedObject;
            int length;
            JsonElement jsonElement2;
            Object stackTraceObject;
            JsonObject properties = schema.getAsJsonObject("properties");
            String message = null;
            if (properties.has("message") && !properties.get("message").isJsonNull()) {
                JsonElement messageElement = properties.get("message");
                Object object = this.generateObjectFromSchema(messageElement.getAsJsonObject(), path + ".message");
                message = object == null ? null : object.toString();
            }
            Throwable cause = properties.has("cause") && !properties.get("cause").isJsonNull() ? (Throwable)this.generateObjectFromSchema(properties.getAsJsonObject("cause"), path + ".cause") : null;
            Throwable throwable = this.instantiateException(langType, message, cause);
            if (properties.has("stackTrace") && !properties.get("stackTrace").isJsonNull() && (stackTraceObject = this.generateObjectFromSchema((jsonElement2 = properties.get("stackTrace")).getAsJsonObject(), path + ".stackTrace")) != null && stackTraceObject.getClass().isArray()) {
                length = Array.getLength(stackTraceObject);
                StackTraceElement[] stackTraceElements = new StackTraceElement[length];
                for (int i = 0; i < length; ++i) {
                    Object element = Array.get(stackTraceObject, i);
                    if (element instanceof HashMap) {
                        HashMap stackTraceMap = (HashMap)element;
                        String declaringClass = (String)stackTraceMap.get("declaringClass");
                        String methodName = (String)stackTraceMap.get("methodName");
                        String fileName = (String)stackTraceMap.get("fileName");
                        Object lineNumberObj = stackTraceMap.get("lineNumber");
                        int lineNumber = lineNumberObj instanceof Number ? ((Number)lineNumberObj).intValue() : 0;
                        stackTraceElements[i] = new StackTraceElement(declaringClass, methodName, fileName, lineNumber);
                        continue;
                    }
                    SdkLogger.err("Invalid stack trace element type at index " + i);
                }
                throwable.setStackTrace(stackTraceElements);
            }
            if (properties.has("suppressed") && !properties.get("suppressed").isJsonNull() && (suppressedObject = this.generateObjectFromSchema((jsonElement = properties.get("suppressed")).getAsJsonObject(), path + ".suppressed")) != null && suppressedObject.getClass().isArray()) {
                length = Array.getLength(suppressedObject);
                for (int i = 0; i < length; ++i) {
                    Object element = Array.get(suppressedObject, i);
                    if (element instanceof Throwable) {
                        throwable.addSuppressed((Throwable)element);
                        continue;
                    }
                    SdkLogger.err("Non-Throwable suppressed exception at index " + i);
                }
            }
            for (Map.Entry<String, JsonElement> entry : properties.entrySet()) {
                String fieldName = entry.getKey();
                if (fieldName.equals("message") || fieldName.equals("cause") || fieldName.equals("stackTrace") || fieldName.equals("suppressed")) continue;
                try {
                    Field field = throwable.getClass().getDeclaredField(fieldName);
                    field.setAccessible(true);
                    Object value = this.generateObjectFromSchema(entry.getValue().getAsJsonObject(), path + "." + fieldName);
                    field.set(throwable, value);
                }
                catch (IllegalAccessException | NoSuchFieldException e) {
                    SdkLogger.err("Could not set field '" + fieldName + "': " + e.getMessage());
                }
            }
            return throwable;
        }
        try {
            obj = JsonSchemaParser.createObjectUsingTraditionalWay(targetClass);
        }
        catch (Exception e) {
            obj = JsonSchemaParser.createObjectUsingUnsafe(targetClass);
        }
        this.referencePaths.put(path, obj);
        JsonObject properties = schema.getAsJsonObject("properties");
        if (properties != null) {
            ArrayList<Map.Entry<String, JsonElement>> sortedEntries = new ArrayList<Map.Entry<String, JsonElement>>(properties.entrySet());
            sortedEntries.sort(Map.Entry.comparingByKey());
            for (Map.Entry entry : sortedEntries) {
                String string2 = (String)entry.getKey();
                JsonObject propertySchema = ((JsonElement)entry.getValue()).getAsJsonObject();
                Field field = this.findFieldInHierarchy(targetClass, string2);
                try {
                    field.setAccessible(true);
                }
                catch (Exception e) {
                    SdkLogger.err("Could not set field accessible in json parser: " + field.getName() + " in class: " + targetClass.getName());
                    continue;
                }
                String fieldPath = path.isEmpty() ? field.getName() : path + "." + field.getName();
                Object value = this.generateObjectFromSchema(propertySchema, fieldPath);
                field.set(obj, value);
            }
        }
        return obj;
    }

    private boolean isExceptionSchema(String langType, String keyLangSubType) {
        if (keyLangSubType.equals(JsonEnums.JsonSchemaNonPrimitiveObjectTypes.EXCEPTION.toString())) {
            return true;
        }
        try {
            Class<?> clazz = Class.forName(langType);
            return Throwable.class.isAssignableFrom(clazz);
        }
        catch (ClassNotFoundException e) {
            return false;
        }
    }

    private Throwable instantiateException(String langType, String message, Throwable cause) {
        try {
            Class<?> clazz = AgentClassLoader.loadApplicationClass(langType);
            if (!Throwable.class.isAssignableFrom(clazz)) {
                throw new IllegalArgumentException("Not a Throwable class: " + langType);
            }
            Class<Throwable> throwableClazz = (Class<Throwable>) clazz.asSubclass(Throwable.class);
            try {
                Constructor<Throwable> ctor = throwableClazz.getConstructor(String.class, Throwable.class);
                return ctor.newInstance(message, cause);
            }
            catch (NoSuchMethodException ctor) {
                try {
                    Constructor<Throwable> ctor2 = throwableClazz.getConstructor(String.class);
                    Throwable ex = ctor2.newInstance(message);
                    if (cause != null) {
                        ex.initCause(cause);
                    }
                    return ex;
                }
                catch (NoSuchMethodException ctor2) {
                    try {
                        Constructor<Throwable> ctor3 = throwableClazz.getConstructor(Throwable.class);
                        return ctor3.newInstance(cause);
                    }
                    catch (NoSuchMethodException ctor3) {
                        try {
                            Constructor<Throwable> ctor4 = throwableClazz.getConstructor(new Class[0]);
                            Throwable ex = ctor4.newInstance(new Object[0]);
                            if (message != null) {
                                Field detailMessage = Throwable.class.getDeclaredField("detailMessage");
                                detailMessage.setAccessible(true);
                                detailMessage.set(ex, message);
                            }
                            if (cause != null) {
                                ex.initCause(cause);
                            }
                            return ex;
                        }
                        catch (NoSuchMethodException e) {
                            try {
                                Throwable ex = (Throwable)JsonSchemaParser.createObjectUsingUnsafe(throwableClazz);
                                if (message != null) {
                                    Field detailMessage = Throwable.class.getDeclaredField("detailMessage");
                                    detailMessage.setAccessible(true);
                                    detailMessage.set(ex, message);
                                }
                                if (cause != null) {
                                    ex.initCause(cause);
                                }
                                return ex;
                            }
                            catch (Exception unsafeEx) {
                                SdkLogger.err("Failed to instantiate exception using Unsafe: " + unsafeEx.getMessage());
                            }
                        }
                        catch (IllegalAccessException | NoSuchFieldException e) {
                            SdkLogger.err("Reflection failed to set message: " + e.getMessage());
                        }
                        return new Exception(message, cause);
                    }
                }
            }
        }
        catch (Exception e) {
            SdkLogger.err("Exception instantiation failed: " + e.getMessage());
            return new Exception(message, cause);
        }
    }

    Field findFieldInHierarchy(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        while (clazz != null && !clazz.equals(Object.class)) {
            try {
                return clazz.getDeclaredField(fieldName);
            }
            catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
    }

    private Class<?> getClassFromJsonElement(JsonElement element) throws ClassNotFoundException, URISyntaxException {
        String className = element.getAsJsonObject().get("langType").getAsString();
        if (className.equals("null")) {
            return null;
        }
        try {
            return AgentClassLoaderWrapper.loadClass(AgentJar.get(), className);
        }
        catch (ClassNotFoundException e) {
            return AgentClassLoader.loadApplicationClass(className);
        }
    }
}
