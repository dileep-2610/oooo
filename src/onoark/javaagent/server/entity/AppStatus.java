package onoark.javaagent.server.entity;

public class AppStatus {
    private final boolean isReady;
    private final long pid;
    private final long ppid;

    public AppStatus() {
        String appStatus = System.getProperty("APP_STATUS");
        this.isReady = appStatus != null && appStatus.equals("UP");
        this.pid = ProcessHandle.current().pid();
        this.ppid = ProcessHandle.current().parent().map(ProcessHandle::pid).orElse(-1L);
    }
}
