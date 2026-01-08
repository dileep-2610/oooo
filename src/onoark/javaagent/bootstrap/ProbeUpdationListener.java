package onoark.javaagent.bootstrap;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Set;

import org.jacoco.agent.rt.internal_b5a7c08.core.data.ExecutionData;
import org.jacoco.agent.rt.internal_b5a7c08.core.data.ExecutionDataStore;

import io.opentelemetry.context.Context;
import io.opentelemetry.context.ContextKey;

public class ProbeUpdationListener {

	static Method isRootTraceFn = null;
	static ContextKey<String> OA_REQUEST_ID = null;
	static Object memoryStoreInst = null;
	static Method getExecutionDataStoreMap = null;
	static Method addProbeIdToExecutionOrder = null;
	static HashMap<String, HashMap<Integer, Set<Integer>>> probesToLineNumbersMap;

	public static void listener(long classId, int probeId, String className, boolean[] probes) {

		try {
			if (isRootTraceFn == null || OA_REQUEST_ID == null || memoryStoreInst == null
					|| getExecutionDataStoreMap == null || addProbeIdToExecutionOrder == null
					|| probesToLineNumbersMap == null) {
				return;
			}

			if ((Boolean) isRootTraceFn.invoke(null)) {
				return;
			}

			HashMap<Integer, Set<Integer>> classProbeMap = probesToLineNumbersMap.get(className);
			if (classProbeMap == null) {
				return;
			}

			String requestId = Context.current().get(OA_REQUEST_ID);
			if (requestId == null) {
				return;
			}

			ExecutionDataStore executionDataStore = (ExecutionDataStore) getExecutionDataStoreMap
					.invoke(memoryStoreInst, requestId);

			if (executionDataStore == null) {
				return;
			}

			ExecutionData executionData = executionDataStore.get(classId, className, probes.length);

			executionData.getProbes()[probeId] = true;

			addProbeIdToExecutionOrder.invoke(memoryStoreInst, requestId, className, probeId);

		} catch (Exception e) {
			System.err.println(
					"[OnoArk] Failed to update probe coverage for class: " + className + ", probeId: " + probeId);
		}
	}

	static {
		try {
			Class<?> htSpanUtils = AgentClassLoaderWrapper.loadClass(AgentJar.get(),
					"hypertest.javaagent.mock.helper.HtSpanUtils");

			isRootTraceFn = htSpanUtils.getMethod("isRootTraceFn");

			Class<?> mockConstantsHelper = AgentClassLoaderWrapper.loadClass(AgentJar.get(),
					"hypertest.javaagent.mock.helper.MockConstantsHelper");

			OA_REQUEST_ID = (ContextKey<String>) mockConstantsHelper.getField("OA_REQUEST_ID").get(null);

			Class<?> memoryStoreClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(),
					"hypertest.javaagent.mock.helper.MemoryStore");

			memoryStoreInst = memoryStoreClass.getMethod("getInstance").invoke(null);

			getExecutionDataStoreMap = memoryStoreClass.getMethod("getExecutionDataStoreMap", String.class);

			addProbeIdToExecutionOrder = memoryStoreClass.getMethod("addProbeIdToExecutionOrder", String.class,
					String.class, Integer.class);

			Class<?> coverageHelperClass = AgentClassLoaderWrapper.loadClass(AgentJar.get(),
					"hypertest.javaagent.tooling.CoverageHelper");

			probesToLineNumbersMap = (HashMap<String, HashMap<Integer, Set<Integer>>>) coverageHelperClass
					.getField("probesToLineNumbersMap").get(null);

		} catch (Exception e) {
			System.err.println("[OnoAgent] Failed to initialize ProbeUpdationListener");
		}
	}
}
