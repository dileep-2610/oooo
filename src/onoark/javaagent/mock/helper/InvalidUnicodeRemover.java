package onoark.javaagent.mock.helper;

import java.lang.reflect.Type;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

public class InvalidUnicodeRemover implements JsonSerializer<String> {
	@Override
	public JsonElement serialize(String src, Type typeOfSrc, JsonSerializationContext context) {
		if (src.indexOf("\u0000") != -1) {
			return new JsonPrimitive(src.replace("\u0000", ""));
		}
		return new JsonPrimitive(src);
	}
}
