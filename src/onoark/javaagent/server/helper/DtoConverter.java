package onoark.javaagent.server.helper;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import onoark.javaagent.bootstrap.EnumManager;
import onoark.javaagent.bootstrap.hooks.httpDto.HookHttpRequestData;
import onoark.javaagent.bootstrap.hooks.httpDto.HttpMeta;
import onoark.javaagent.bootstrap.hooks.httpDto.ReadableInput;
import onoark.javaagent.instrumentation.tomcat.mock.entity.MultipartHttpMeta;
import onoark.javaagent.instrumentation.tomcat.mock.entity.RawHttpMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DtoConverter {
	public static String createHttpDbRowObj(HookHttpRequestData requestData) {
		Gson gson = new Gson();
		JsonObject root = new JsonObject();
		ReadableInput input = requestData.getReadableInput();
		root.add("i_headers", gson.toJsonTree(input.getHeaders()));
		root.addProperty("i_path", input.getPath());
		root.addProperty("i_clusterPath", input.getClusterPath());
		root.addProperty("i_host", input.getHost());
		root.addProperty("i_method", input.getMethod().toString());
		root.add("i_query", gson.toJsonTree(input.getQuery()));
		root.addProperty("i_bodyType", input.getBodyType().toString());
		Object jsonBodyObj = input.getJsonBody();
		if (jsonBodyObj != null) {
			String jsonBodyStr = gson.toJson(jsonBodyObj);
			JsonElement jsonBodyElement = JsonParser.parseString(jsonBodyStr);
			root.add("i_jsonBody", jsonBodyElement);
		} else {
			root.add("i_jsonBody", JsonNull.INSTANCE);
		}
		root.addProperty("i_hasBodyParsingError", input.isHasBodyParsingError());
		HttpMeta meta = requestData.getInputMeta();
		if (meta instanceof RawHttpMeta) {
			RawHttpMeta raw = (RawHttpMeta) meta;
			root.addProperty("im_rawBody", raw.getRawBody());
			root.addProperty("im_rawEncoding", raw.getRawBodyEncoding().toString());
			root.add("im_multipartFiles", new JsonArray());
		} else if (meta instanceof MultipartHttpMeta) {
			MultipartHttpMeta multipart = (MultipartHttpMeta) meta;
			root.add("im_multipartFiles", gson.toJsonTree(multipart.getMultipartFiles()));
			root.addProperty("im_rawBody", "");
			root.addProperty("im_rawEncoding", "NONE");
		} else {
			root.addProperty("im_rawBody", "");
			root.addProperty("im_rawEncoding", "NONE");
			root.add("im_multipartFiles", new JsonArray());
		}
		root.add("userMeta", gson.toJsonTree(requestData.getUserMeta()));
		return gson.toJson(root);
	}

	public static HookHttpRequestData createHttpReadableInputAndMeta(String payloadJson) {
		HttpMeta httpMeta;
		boolean hasBodyParsingError;
		Gson gson = new Gson();
		JsonObject root = JsonParser.parseString(payloadJson).getAsJsonObject();
		Map headers = (Map) gson.fromJson(root.get("i_headers"), new TypeToken<Map<String, String>>() {
		}.getType());
		String path = root.has("i_path") ? root.get("i_path").getAsString() : null;
		String clusterPath = root.has("i_clusterPath") ? root.get("i_clusterPath").getAsString() : null;
		String host = root.has("i_host") ? root.get("i_host").getAsString() : null;
		EnumManager.HttpMethodEnum method = EnumManager.HttpMethodEnum.valueOf(root.get("i_method").getAsString());
		EnumManager.HtHttpBodyType bodyType = EnumManager.HtHttpBodyType.valueOf(root.get("i_bodyType").getAsString());
		Map query = (Map) gson.fromJson(root.get("i_query"), new TypeToken<Map<String, Object>>() {
		}.getType());
		JsonElement jsonBody = root.get("i_jsonBody");
		boolean bl = hasBodyParsingError = root.has("i_hasBodyParsingError")
				&& root.get("i_hasBodyParsingError").getAsBoolean();
		if (!root.get("im_rawBody").getAsString().isEmpty()) {
			RawHttpMeta rawHttpMeta = new RawHttpMeta();
			rawHttpMeta.setRawBody(root.get("im_rawBody").getAsString());
			EnumManager.HtRawEncoding encoding = EnumManager.HtRawEncoding
					.valueOf(root.get("im_rawEncoding").getAsString());
			rawHttpMeta.setRawBodyEncoding(encoding);
			httpMeta = rawHttpMeta;
		} else if (!root.get("im_multipartFiles").getAsJsonArray().isEmpty()) {
			MultipartHttpMeta multipartHttpMeta = new MultipartHttpMeta();
			List multipartFiles = (List) gson.fromJson((JsonElement) root.get("im_multipartFiles").getAsJsonArray(),
					new TypeToken<List<String>>() {
					}.getType());
			multipartHttpMeta.setMultipartFiles(multipartFiles);
			multipartHttpMeta.setBodyType(EnumManager.HtHttpBodyType.MULTIPART.name());
			httpMeta = multipartHttpMeta;
		} else {
			httpMeta = new HttpMeta();
		}
		JsonElement userMetaElem = root.get("userMeta");
		HashMap<String, Object> userMeta = userMetaElem != null && !userMetaElem.isJsonNull()
				? (HashMap<String, Object>) gson.fromJson(userMetaElem, new TypeToken<Map<String, Object>>() {
				}.getType())
				: new HashMap<String, Object>();
		ReadableInput input = new ReadableInput(headers, path, clusterPath, host, method, query, bodyType, jsonBody,
				hasBodyParsingError);
		return new HookHttpRequestData(httpMeta, input, userMeta);
	}
}
