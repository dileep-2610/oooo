package onoark.javaagent.bootstrap.hooks.httpDto;

public interface HttpResponseHooks {
    default public HookHttpResponseData beforeRecord(HookHttpResponseData res) {
        return res;
    }

    default public HookHttpResponseData beforeReplay(HookHttpResponseData res) {
        return res;
    }
}
