package onoark.javaagent.server.rootmocks.entity;

import java.util.List;
import java.util.Map;

public class AddRequestMocksForReplayPayload {
    private List<MockArrPayload> mocks;
    private String timestamp;
    private Map<String, Object> userMeta;

    public List<MockArrPayload> getMocks() {
        return this.mocks;
    }

    public void setMocks(List<MockArrPayload> mocks) {
        this.mocks = mocks;
    }

    public String getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, Object> getUserMeta() {
        return this.userMeta;
    }

    public void setUserMeta(Map<String, Object> userMeta) {
        this.userMeta = userMeta;
    }
}
