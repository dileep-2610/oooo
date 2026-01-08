package onoark.javaagent.mock.helper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.jacoco.agent.rt.internal_b5a7c08.core.data.ExecutionDataStore;

import onoark.javaagent.bootstrap.EnumManager;
import onoark.javaagent.mock.entity.AmqpRequestReplayResult;
import onoark.javaagent.mock.entity.HTTPRequestReplayResult;
import onoark.javaagent.mock.entity.HtMockMemoryMap;
import onoark.javaagent.mock.entity.HtReplayMockObj;
import onoark.javaagent.mock.entity.ReplayMockSchemaMap;
import onoark.javaagent.mock.entity.SpanMetadata;
import onoark.javaagent.mock.helper.MemoryStore;
import onoark.javaagent.mock.helper.MemoryStore.ProbeAndClass;
import onoark.javaagent.tooling.htTags.Tag;

public class MemoryStore {
    private static volatile MemoryStore instance = null;
    private final Map<String, List<Tag>> htRequestIdTags;
    private final List<Tag> rootTags = new CopyOnWriteArrayList<Tag>();
    private Map<String, AmqpRequestReplayResult> amqpRequestReplayResultMap;
    private Map<String, AmqpRequestReplayResult> kafkaRequestReplayResultMap;
    private Map<String, String> traceIdMap = new ConcurrentHashMap<String, String>();
    private Map<String, HtMockMemoryMap> rootMockMap = new ConcurrentHashMap<String, HtMockMemoryMap>();
    private Map<String, HtMockMemoryMap> requestMockMap;
    private Map<String, List<String>> spansChecksumArrMap;
    private Map<String, ReplayMockSchemaMap> rootReplayMockMap;
    private Map<String, ReplayMockSchemaMap> requestReplayMockMap;
    private Map<String, ExecutionDataStore> executionDataStoreMap;
    private Map<String, HTTPRequestReplayResult> httpRequestReplayResultMap;
    private Set<String> discardedHtRequestIds = Collections.newSetFromMap(new ConcurrentHashMap());
    private volatile boolean rootMockUpdated = false;
    private volatile EnumManager.AppHealthStatus appHealthStatus;
    private Map<String, Map<String, Object>> userMetaMap;
    private Map<String, List<String>> terminatedSpansArrMap;
    private Map<String, Map<String, SpanMetadata>> spanMetadataMap;
    private Map<String, ArrayList<ProbeAndClass>> probeExecutionOrderMap;

    private MemoryStore() {
        this.spansChecksumArrMap = new ConcurrentHashMap<String, List<String>>();
        this.requestMockMap = new ConcurrentHashMap<String, HtMockMemoryMap>();
        this.rootReplayMockMap = new ConcurrentHashMap<String, ReplayMockSchemaMap>();
        this.requestReplayMockMap = new ConcurrentHashMap<String, ReplayMockSchemaMap>();
        this.httpRequestReplayResultMap = new ConcurrentHashMap<String, HTTPRequestReplayResult>();
        this.amqpRequestReplayResultMap = new ConcurrentHashMap<String, AmqpRequestReplayResult>();
        this.kafkaRequestReplayResultMap = new ConcurrentHashMap<String, AmqpRequestReplayResult>();
        this.appHealthStatus = EnumManager.AppHealthStatus.DOWN;
        this.htRequestIdTags = new ConcurrentHashMap<String, List<Tag>>();
        this.userMetaMap = new ConcurrentHashMap<String, Map<String, Object>>();
        this.executionDataStoreMap = new ConcurrentHashMap<String, ExecutionDataStore>();
        this.terminatedSpansArrMap = new ConcurrentHashMap<String, List<String>>();
        this.spanMetadataMap = new ConcurrentHashMap<String, Map<String, SpanMetadata>>();
        this.probeExecutionOrderMap = new ConcurrentHashMap<String, ArrayList<ProbeAndClass>>();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static MemoryStore getInstance() {
        if (instance != null) return instance;
        Class<MemoryStore> clazz = MemoryStore.class;
        synchronized (MemoryStore.class) {
            if (instance != null) return instance;
            instance = new MemoryStore();
            // ** MonitorExit[var0] (shouldn't be in output)
            return instance;
        }
    }

    public List<Tag> getRootTags() {
        return this.rootTags;
    }

    public void pushRootTags(Tag tag) {
        this.rootTags.add(tag);
    }

    public void setTraceId(String currentTraceId, String mainTraceId) {
        if (mainTraceId != null) {
            this.traceIdMap.put(currentTraceId, mainTraceId);
        } else {
            this.traceIdMap.put(currentTraceId, currentTraceId);
        }
    }

    public void setTraceId(String currentTraceId) {
        this.traceIdMap.put(currentTraceId, currentTraceId);
    }

    public String getTraceId(String currentTraceId) {
        return this.traceIdMap.get(currentTraceId);
    }

    public void addDiscardedHtRequestId(String htRequestId) {
        this.discardedHtRequestIds.add(htRequestId);
    }

    public boolean removeDiscardedHtRequestId(String htRequestId) {
        return this.discardedHtRequestIds.remove(htRequestId);
    }

    public boolean setHtRequestIdTags(String htRequestId, Tag payload) {
        String currReqId = htRequestId != null && !htRequestId.isEmpty() ? htRequestId : "root";
        List<Tag> tagsForRequest = this.htRequestIdTags.get(currReqId);
        if (tagsForRequest != null) {
            for (Tag tag : tagsForRequest) {
                if (!tag.getName().equals(payload.getName()) || !tag.getValue().equals(payload.getValue())) continue;
                return false;
            }
            tagsForRequest.add(payload);
        } else {
            tagsForRequest = new ArrayList<Tag>();
            tagsForRequest.add(payload);
            this.htRequestIdTags.put(currReqId, tagsForRequest);
        }
        return true;
    }

    public void addSpanToChecksumArr(String requestId, String spanId) {
        List<String> spansChecksumArr = this.spansChecksumArrMap.get(requestId);
        if (spansChecksumArr != null) {
            spansChecksumArr.add(spanId);
        } else {
            spansChecksumArr = new CopyOnWriteArrayList<String>();
            spansChecksumArr.add(spanId);
            this.spansChecksumArrMap.put(requestId, spansChecksumArr);
        }
    }

    public List<String> getSpansChecksumArr(String requestId) {
        return this.spansChecksumArrMap.get(requestId);
    }

    public HtMockMemoryMap getRootMock() {
        return this.rootMockMap.get("ROOT_MOCK_KEY");
    }

    public void setRootMock(HtMockMemoryMap value) {
        this.rootMockMap.put("ROOT_MOCK_KEY", value);
        this.rootMockUpdated = true;
    }

    public boolean isRootMockUpdated() {
        return this.rootMockUpdated;
    }

    public void setRequestMock(String requestId, HtMockMemoryMap value) {
        this.requestMockMap.put(requestId, value);
    }

    public HtMockMemoryMap getRequestMock(String requestId) {
        return this.requestMockMap.get(requestId);
    }

    public void deleteRequestMock(String requestId) {
        this.requestMockMap.remove(requestId);
    }

    public ReplayMockSchemaMap getRootReplayMock() {
        return this.rootReplayMockMap.get("ROOT_MOCK_KEY");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void setRootReplayMock(String instrumentationName, String submoduleName, HtReplayMockObj replayMock) {
        Map<String, ReplayMockSchemaMap> map = this.rootReplayMockMap;
        synchronized (map) {
            ReplayMockSchemaMap storedObject = this.getRootReplayMock();
            if (storedObject == null) {
                storedObject = new ReplayMockSchemaMap();
                storedObject.setHtReplayMockObj(new ConcurrentHashMap<String, Map<String, List<HtReplayMockObj>>>());
            }
            Map subModuleMap = storedObject.getHtReplayMockObj().getOrDefault(instrumentationName, new ConcurrentHashMap());
            List replayMocks = (List) subModuleMap.getOrDefault(submoduleName, new CopyOnWriteArrayList());
            replayMocks.add(replayMock);
            subModuleMap.put(submoduleName, replayMocks);
            storedObject.getHtReplayMockObj().put(instrumentationName, subModuleMap);
            this.rootReplayMockMap.put("ROOT_MOCK_KEY", storedObject);
        }
    }

    public void deleteRootReplayMock() {
        this.rootReplayMockMap.remove("ROOT_MOCK_KEY");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void setRequestReplayMock(String requestId, String instrumentationName, String submoduleName, HtReplayMockObj replayMock) {
        Map<String, ReplayMockSchemaMap> map = this.requestReplayMockMap;
        synchronized (map) {
            ReplayMockSchemaMap storedObject = this.getRequestReplayMock(requestId);
            if (storedObject == null) {
                storedObject = new ReplayMockSchemaMap();
                storedObject.setHtReplayMockObj(new ConcurrentHashMap<String, Map<String, List<HtReplayMockObj>>>());
            }
            Map subModuleMap = storedObject.getHtReplayMockObj().getOrDefault(instrumentationName, new ConcurrentHashMap());
            List replayMocks = (List) subModuleMap.getOrDefault(submoduleName, new CopyOnWriteArrayList());
            replayMocks.add(replayMock);
            subModuleMap.put(submoduleName, replayMocks);
            storedObject.getHtReplayMockObj().put(instrumentationName, subModuleMap);
            this.requestReplayMockMap.put(requestId, storedObject);
        }
    }

    public ReplayMockSchemaMap getRequestReplayMock(String requestId) {
        return this.requestReplayMockMap.get(requestId);
    }

    public void deleteRequestReplayMock(String requestId) {
        this.requestReplayMockMap.remove(requestId);
    }

    public void setHttpRequestReplayResult(String requestId, HTTPRequestReplayResult httpRequestReplayResult) {
        this.httpRequestReplayResultMap.put(requestId, httpRequestReplayResult);
    }

    public HTTPRequestReplayResult getHttpRequestReplayResult(String requestId) {
        return this.httpRequestReplayResultMap.get(requestId);
    }

    public void deleteHttpRequestReplayResult(String requestId) {
        this.httpRequestReplayResultMap.remove(requestId);
    }

    public void setAmqpRequestReplayResult(String requestId, AmqpRequestReplayResult amqpRequestReplayResult) {
        this.amqpRequestReplayResultMap.put(requestId, amqpRequestReplayResult);
    }

    public AmqpRequestReplayResult getAmqpRequestReplayResult(String requestId) {
        return this.amqpRequestReplayResultMap.get(requestId);
    }

    public void setKafkaRequestReplayResult(String requestId, AmqpRequestReplayResult amqpRequestReplayResult) {
        this.kafkaRequestReplayResultMap.put(requestId, amqpRequestReplayResult);
    }

    public AmqpRequestReplayResult getKafkaRequestReplayResult(String requestId) {
        return this.kafkaRequestReplayResultMap.get(requestId);
    }

    public void deleteKafkaRequestReplayResult(String requestId) {
        this.kafkaRequestReplayResultMap.remove(requestId);
    }

    public void deleteAmqpRequestReplayResult(String requestId) {
        this.amqpRequestReplayResultMap.remove(requestId);
    }

    public EnumManager.AppHealthStatus getAppHealthStatus() {
        return this.appHealthStatus;
    }

    public void setAppHealthStatus(EnumManager.AppHealthStatus appHealthStatus) {
        this.appHealthStatus = appHealthStatus;
    }

    public Map<String, Object> getUserMeta(String requestId) {
        return this.userMetaMap.get(requestId);
    }

    public void setUserMeta(String requestId, Map<String, Object> userMetaMap) {
        this.userMetaMap.put(requestId, userMetaMap);
    }

    public void removeUserMeta(String requestId) {
        this.userMetaMap.remove(requestId);
    }

    public void deleteExecutionDataStoreMap(String requestId) {
        this.executionDataStoreMap.remove(requestId);
    }

    public ExecutionDataStore getExecutionDataStoreMap(String requestId) {
        ExecutionDataStore executionDataStore = this.executionDataStoreMap.get(requestId);
        if (executionDataStore != null) {
            return executionDataStore;
        }
        ExecutionDataStore newExecutionDataStore = new ExecutionDataStore();
        this.executionDataStoreMap.put(requestId, newExecutionDataStore);
        return newExecutionDataStore;
    }

    public void deleteProbeExecutionOrder(String requestId) {
        this.probeExecutionOrderMap.remove(requestId);
    }

    public ArrayList<ProbeAndClass> getProbeExecutionOrder(String requestId) {
        ArrayList<ProbeAndClass> probeExecutionOrder = this.probeExecutionOrderMap.get(requestId);
        if (probeExecutionOrder != null) {
            return probeExecutionOrder;
        }
        probeExecutionOrder = new ArrayList();
        this.probeExecutionOrderMap.put(requestId, probeExecutionOrder);
        return probeExecutionOrder;
    }

    public void addProbeIdToExecutionOrder(String requestId, String className, Integer probeId) {
        ArrayList<ProbeAndClass> probeExecutionOrder = this.getProbeExecutionOrder(requestId);
        probeExecutionOrder.add(new ProbeAndClass(probeId, className));
    }

    public void addSpanToTerminatedSpansArr(String requestId, String spanId) {
        List<String> terminatedSpansArr = this.terminatedSpansArrMap.get(requestId);
        if (terminatedSpansArr != null) {
            terminatedSpansArr.add(spanId);
        } else {
            terminatedSpansArr = new CopyOnWriteArrayList<String>();
            terminatedSpansArr.add(spanId);
            this.terminatedSpansArrMap.put(requestId, terminatedSpansArr);
        }
    }

    public void initialiseTerminatedSpansArr(String requestId) {
        if (!this.terminatedSpansArrMap.containsKey(requestId)) {
            this.terminatedSpansArrMap.put(requestId, new CopyOnWriteArrayList());
        }
    }

    public List<String> getTerminatedSpansArr(String requestId) {
        return this.terminatedSpansArrMap.get(requestId);
    }

    public void setSpanMetadata(String htRequestId, String spanId, SpanMetadata data) {
        Map spanMetadataForRequest = this.spanMetadataMap.computeIfAbsent(htRequestId, k -> new ConcurrentHashMap());
        spanMetadataForRequest.compute(spanId, (k, existingMetadata) -> {
            if (existingMetadata != null) {
                ((SpanMetadata) existingMetadata).merge(data);
                return existingMetadata;
            }
            return data;
        });
    }

    public SpanMetadata getSpanMetadata(String htRequestId, String spanId) {
        Map<String, SpanMetadata> spanMetadataForRequest = this.spanMetadataMap.get(htRequestId);
        if (spanMetadataForRequest != null) {
            return spanMetadataForRequest.get(spanId);
        }
        return null;
    }

    public List<String> getUnterminatedSpans(String requestId) {
        List<String> spansChecksumArr = this.getSpansChecksumArr(requestId);
        List<String> terminatedSpansArr = this.getTerminatedSpansArr(requestId);
        if (spansChecksumArr == null) {
            return new ArrayList<String>();
        }
        HashSet<String> terminatedSpansSet = new HashSet<String>();
        if (terminatedSpansArr != null) {
            terminatedSpansSet.addAll(terminatedSpansArr);
        }
        ArrayList<String> unterminatedSpans = new ArrayList<String>();
        for (String spanId : spansChecksumArr) {
            if (terminatedSpansSet.contains(spanId)) continue;
            unterminatedSpans.add(spanId);
        }
        return unterminatedSpans;
    }

    public static class ProbeAndClass {
        public int probeId;
        public String className;

        ProbeAndClass(int probeId, String className) {
            this.probeId = probeId;
            this.className = className;
        }
    }
}

