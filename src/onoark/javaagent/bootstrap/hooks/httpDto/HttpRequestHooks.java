package onoark.javaagent.bootstrap.hooks.httpDto;

public interface HttpRequestHooks {
	default public HookHttpRequestData beforeRecord(HookHttpRequestData req) {
		return req;
	}

	default public HookHttpRequestData beforeReplay(HookHttpRequestData req) {
		return req;
	}
}
