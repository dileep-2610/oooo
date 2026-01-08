package onoark.javaagent.mock.entity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HtMockMemoryMap {
    private Map<String, Map<String, List<HtMockMemoryObj>>> htMockMemoryMap;

    public HtMockMemoryMap(Map<String, Map<String, List<HtMockMemoryObj>>> htMockMemoryMap) {
        this.htMockMemoryMap = htMockMemoryMap;
    }

    public HtMockMemoryMap() {
        this.htMockMemoryMap = new HashMap<String, Map<String, List<HtMockMemoryObj>>>();
    }

    public Map<String, Map<String, List<HtMockMemoryObj>>> getHtMockMemoryMap() {
        return this.htMockMemoryMap;
    }

    public void setHtMockMemoryMap(Map<String, Map<String, List<HtMockMemoryObj>>> htMockMemoryMap) {
        this.htMockMemoryMap = htMockMemoryMap;
    }
}
