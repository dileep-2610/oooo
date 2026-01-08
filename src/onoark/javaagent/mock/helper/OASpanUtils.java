package onoark.javaagent.mock.helper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.context.Context;
import onoark.javaagent.bootstrap.SdkLogger;
import onoark.javaagent.bootstrap.jsonschema.JsonSchema;
import onoark.javaagent.bootstrap.jsonschema.JsonSchemaGenerator;
import onoark.javaagent.mock.helper.InvalidUnicodeRemover;
import onoark.javaagent.mock.helper.MemoryStore;
import onoark.javaagent.mock.helper.MockConstantsHelper;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

public class OASpanUtils {
	public static boolean isUtf8(byte[] input) {
		Charset charset = Charset.forName("UTF-8");
		String decoded = new String(input, charset);
		byte[] encoded = decoded.getBytes(charset);
		return Arrays.equals(input, encoded);
	}

	public static String getCurrTraceId() {
		Span currentSpan = Span.fromContext(Context.current());
		SpanContext spanContext = currentSpan.getSpanContext();
		return spanContext.getTraceId();
	}

	public static boolean isRootTraceFn() {
		Boolean isRootTrace = Context.current().get(MockConstantsHelper.IS_ROOT_TRACE_KEY);
		return isRootTrace == null || isRootTrace != false;
	}

	public static Context generateCtxWithHtRequestId(String preCalculatedHtRequestId) {
		Context currentContext = Context.current();
		String currentHtRequestId = Context.current().get(MockConstantsHelper.OA_REQUEST_ID);
		if (currentHtRequestId != null) {
			MemoryStore.getInstance().addDiscardedHtRequestId(currentHtRequestId);
		}
		String htRequestId = preCalculatedHtRequestId != null ? preCalculatedHtRequestId : UUID.randomUUID().toString();
		String oldHtRequestId = Context.current().get(MockConstantsHelper.OLD_OA_REQUEST_ID) != null
				? Context.current().get(MockConstantsHelper.OLD_OA_REQUEST_ID)
				: null;
		Context newContext = currentContext.with(MockConstantsHelper.IS_ROOT_TRACE_KEY, false)
				.with(MockConstantsHelper.OA_REQUEST_ID, htRequestId)
				.with(MockConstantsHelper.OLD_OA_REQUEST_ID, oldHtRequestId);
		return newContext;
	}

	public static String bufferToString(byte[] buffer) {
		String bufferStr;
		String encoding;
		if (OASpanUtils.isUtf8(buffer)) {
			encoding = "UTF8";
			bufferStr = new String(buffer, StandardCharsets.UTF_8);
		} else {
			encoding = "BASE64";
			bufferStr = Base64.getEncoder().encodeToString(buffer);
		}
		return encoding + "," + bufferStr;
	}

	public static String getObjectHash(Object obj) throws NoSuchAlgorithmException {
		if (obj == null) {
			return OASpanUtils.sha1("null");
		}
		String stableString = OASpanUtils.stableStringify(obj, true);
		return OASpanUtils.sha1(stableString);
	}

	public static String getSchemaHash(JsonSchema obj) throws NoSuchAlgorithmException {
		HashMap objCopy = new HashMap((Map) ((Object) obj));
		if (objCopy.get("value") instanceof String) {
			objCopy.remove("value");
		}
		String stableString = OASpanUtils.stableStringify(objCopy, false);
		return OASpanUtils.sha1(stableString);
	}

	public static JsonSchema getHtJsonSchema(Object obj) {
		if (obj == null) {
			return null;
		}
		JsonSchema htJsonSchema = null;
		try {
			htJsonSchema = JsonSchemaGenerator.generateSchema(obj, true);
		} catch (IllegalAccessException e) {
			SdkLogger.err("Error in OASpanUtils - getOaJsonSchema() : " + String.valueOf(e));
		}
		return htJsonSchema;
	}

	public static String generateDedupHashForInstrumentation(String instrumentationName, String submoduleName,
			String inputSchemaHash, String outputSchemaHash, String outputStatus) throws NoSuchAlgorithmException {
		String combinedString = instrumentationName + submoduleName + inputSchemaHash + outputSchemaHash + outputStatus;
		return OASpanUtils.sha1(combinedString);
	}

	private static String sha1(String input) throws NoSuchAlgorithmException {
		MessageDigest mDigest = MessageDigest.getInstance("SHA1");
		byte[] result = mDigest.digest(input.getBytes());
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < result.length; ++i) {
			sb.append(Integer.toString((result[i] & 0xFF) + 256, 16).substring(1));
		}
		return sb.toString();
	}

	public static String stableStringify(Object obj, boolean shouldRemoveInvalidUnicode) {
		Gson gson;
		if (shouldRemoveInvalidUnicode) {
			InvalidUnicodeRemover invalidUnicodeRemover = new InvalidUnicodeRemover();
			gson = new GsonBuilder().registerTypeAdapter((Type) ((Object) String.class), invalidUnicodeRemover)
					.create();
		} else {
			gson = new Gson();
		}
		JsonElement jsonElement = gson.toJsonTree(obj);
		TreeMap<String, Object> sortedMap = new TreeMap<String, Object>();
		OASpanUtils.convertJsonElementToSortedMap(jsonElement, sortedMap);
		return gson.toJson(sortedMap);
	}

	public static void convertJsonElementToSortedMap(JsonElement jsonElement, Map<String, Object> map) {
		for (Map.Entry<String, JsonElement> entry : jsonElement.getAsJsonObject().entrySet()) {
			if (entry.getValue().isJsonObject()) {
				TreeMap<String, Object> subMap = new TreeMap<String, Object>();
				OASpanUtils.convertJsonElementToSortedMap(entry.getValue(), subMap);
				map.put(entry.getKey(), subMap);
				continue;
			}
			map.put(entry.getKey(), entry.getValue());
		}
	}

	public static Map<String, Object> getObjectData(Object obj) {
		Field[] fields;
		HashMap<String, Object> map = new HashMap<String, Object>();
		for (Field field : fields = obj.getClass().getDeclaredFields()) {
			try {
				field.setAccessible(true);
				map.put(field.getName(), field.get(obj));
			} catch (IllegalAccessException e) {
				SdkLogger.err("Error accessing field " + field.getName());
			}
		}
		return map;
	}

	public static int calculateSimilarityScore(Object similarityObjSource, Object similarityObjTarget, int depth) {
		return OASpanUtils.calculateSimilarityScoreHelper(similarityObjSource, similarityObjTarget, 0, depth);
	}

	private static int calculateSimilarityScoreHelper(Object similarityObjSource, Object similarityObjTarget,
			int currentDepth, int depth) {
		if (depth != -1 && currentDepth > depth) {
			return 0;
		}
		if (similarityObjSource == null || similarityObjTarget == null) {
			return similarityObjSource == similarityObjTarget ? 1 : -1;
		}
		if (similarityObjSource.getClass().getName() != similarityObjTarget.getClass().getName()) {
			return -1;
		}
		if (similarityObjSource instanceof List) {
			List sourceList = (List) similarityObjSource;
			List targetList = (List) similarityObjTarget;
			int similarityScore = 0;
			for (int i = 0; i < sourceList.size(); ++i) {
				similarityScore += OASpanUtils.calculateSimilarityScoreHelper(sourceList.get(i), targetList.get(i),
						currentDepth + 1, depth);
			}
			return similarityScore;
		}
		if (similarityObjSource instanceof Map && similarityObjTarget instanceof Map) {

			Map<?, ?> sourceMap = (Map<?, ?>) similarityObjSource;
			Map<?, ?> targetMap = (Map<?, ?>) similarityObjTarget;

			int similarityScore = 0;

			for (Map.Entry<?, ?> entry : sourceMap.entrySet()) {
				similarityScore += OASpanUtils.calculateSimilarityScoreHelper(entry.getValue(),
						targetMap.get(entry.getKey()), currentDepth + 1, depth);
			}

			return similarityScore;
		}

		if (similarityObjSource instanceof Set) {
			Set sourceSet = (Set) similarityObjSource;
			Set targetSet = (Set) similarityObjTarget;
			int similarityScore = 0;
			Iterator itSource = sourceSet.iterator();
			Iterator itTarget = targetSet.iterator();
			while (itSource.hasNext() && itTarget.hasNext()) {
				similarityScore += OASpanUtils.calculateSimilarityScoreHelper(itSource.next(), itTarget.next(),
						currentDepth + 1, depth);
			}
			return similarityScore;
		}
		if (similarityObjSource instanceof String || similarityObjSource instanceof Number
				|| similarityObjSource instanceof Boolean || similarityObjSource instanceof Character
				|| similarityObjSource instanceof Enum) {
			return similarityObjSource.equals(similarityObjTarget) ? 1 : -1;
		}
		if (similarityObjSource instanceof Object) {
			Map<String, Object> sourceMap = OASpanUtils.getObjectData(similarityObjSource);
			Map<String, Object> targetMap = OASpanUtils.getObjectData(similarityObjTarget);
			int similarityScore = 0;
			for (Map.Entry<String, Object> entry : sourceMap.entrySet()) {
				similarityScore += OASpanUtils.calculateSimilarityScoreHelper(entry.getValue(),
						targetMap.get(entry.getKey()), currentDepth + 1, depth);
			}
			return similarityScore;
		}
		return -1;
	}
}
