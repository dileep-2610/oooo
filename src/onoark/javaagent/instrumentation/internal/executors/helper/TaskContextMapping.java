package onoark.javaagent.instrumentation.internal.executors.helper;

import java.util.concurrent.ConcurrentHashMap;

import onoark.javaagent.instrumentation.internal.executors.helper.PropagatedContext;

public class TaskContextMapping {
	private static final ConcurrentHashMap<Object, PropagatedContext> contextMap = new ConcurrentHashMap();

	public static PropagatedContext getOrCreateContext(Object task) {
		return contextMap.computeIfAbsent(task, t2 -> new PropagatedContext());
	}

	public static PropagatedContext getContext(Object task) {
		return contextMap.get(task);
	}

	public static void removeContext(Object task) {
		contextMap.remove(task);
	}

	public static void clear() {
		contextMap.clear();
	}
}
