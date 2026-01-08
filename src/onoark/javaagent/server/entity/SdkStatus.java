package onoark.javaagent.server.entity;

import onoark.javaagent.mock.helper.MemoryStore;

public class SdkStatus {
    private final boolean isReady = MemoryStore.getInstance().isRootMockUpdated();
}

