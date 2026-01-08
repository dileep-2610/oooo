package onoark.javaagent.mock.helper;

import java.util.List;

import io.opentelemetry.context.ContextKey;

public class MockConstantsHelper {
	public static final ContextKey<Boolean> IS_ROOT_TRACE_KEY = ContextKey.named("IS ROOT TRACE KEY");
	public static final ContextKey<String> OLD_OA_REQUEST_ID = ContextKey.named("Old onoark Request Id");
	public static final ContextKey<String> OA_REQUEST_ID = ContextKey.named("onoark Request Id");
	public static final ContextKey<Boolean> DONT_RECORD_FURTHER = ContextKey.named("dontRecordFurther");
	public static final ContextKey<String> ALREADY_PATCHED_SYMBOL = ContextKey.named("alreadyPatchedSymbol");
	public static final ContextKey<String> SAMPLING_MODE_CONTEXT_KEY = ContextKey.named("samplingMode");
	public static final ContextKey<List<String>> UNMOCKED_INSTRUMENTATIONS_KEY = ContextKey
			.named("onoark.skipInstrumentations");
	public static final String DEFAULT_ENV_NAME_SDK = "development";
	public static final String OA_TRACE_ID = "oaTraceId";
	public static final String ROOT_MOCK_KEY = "ROOT_MOCK_KEY";
	public static final String MULTIPART_FORM_DATA_HEADER = "multipart/form-data";
}