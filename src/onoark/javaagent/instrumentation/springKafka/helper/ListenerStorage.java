package onoark.javaagent.instrumentation.springKafka.helper;

import java.util.concurrent.ConcurrentHashMap;

public class ListenerStorage {
    private static final ConcurrentHashMap<String, Object> storage = new ConcurrentHashMap();

    public static void put(String key, Object value) {
        storage.put(key, value);
    }

    public static Object get(String key) {
        return storage.get(key);
    }

    public static void remove(String key) {
        storage.remove(key);
    }

    public static ConcurrentHashMap<String, Object> getStorage() {
        return storage;
    }
}
