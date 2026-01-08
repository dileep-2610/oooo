package onoark.javaagent.bootstrap;

public class EnumManager {

	public static enum InterceptorSignatureType {
		TYPE1, TYPE2;

	}

	public static enum TagType {
		LABEL("label"), CASE("case"), ANNOTATION("annotation");

		private final String value;

		private TagType(String value) {
			this.value = value;
		}

		public String getValue() {
			return this.value;
		}
	}

	public static enum CreationSource {
		SDK, DASHBOARD;

	}

	public static enum HtAmqpMessageType {
		JSON, TEXT, RAW, UNKNOWN;

	}

	public static enum AppHealthStatus {
		UP, DOWN;

	}

	public static enum HtFileEncoding {
		UTF8, BASE64;

	}

	public static enum OutputStatus {
		OKAY, ERROR;

	}

	public static enum RequestType {
		UNKNOWN, ROOT_MOCK, HTTP, HTTP_2, GRAPHQL, GRPC, KAFKA, RABBITMQ;

	}

	public static enum OA_MODES {
		RECORD, REPLAY, DENOISE, DISABLED;

	}

	public static enum HtRawEncoding {
		NONE, UTF8, BASE64;

	}

	public static enum YesNoEnum {
		y, n;

	}

	public static enum FunctionTypeEnum {
		SYNC, ASYNC, CALLBACK, NA;

	}

	public static enum HtHttpBodyType {
		JSON, TEXT, MULTIPART, RAW, HTML, YAML, XML, X_WWW_URL_FORM_URLENCODED, UNSPECIFIED, NONE, OCTET_STREAM;

	}

	public static enum HttpMethodEnum {
		GET, HEAD, POST, PUT, DELETE, CONNECT, OPTIONS, TRACE, PATCH;

	}

	public static enum SdkType {
		Node, Python, Java;

	}

	public static enum MockType {
		INSTRUMENTATION, MANUAL_MOCK, OA_CASE, HTTP, HTTP_2, GRAPHQL, GRPC, KAFKA, AMQP, OA_TAG;

	}

	public static enum InstrumentationName {
		EXECUTORS("oa_executors_instrumentation"), HTTP_URL_CONNECTION("oa_http_url_connection_instrumentation"),
		APACHE_HTTP_CLIENT("oa_apache_http_client_instrumentation"),
		JAVA_HTTP_CLIENT("oa_java_http_client_instrumentation"), JDBC("oa_jdbc_instrumentation"),
		TOMCAT("oa_tomcat_instrumentation"), LAMBDA("oa_lambda_instrumentation"),
		AMQP("oa_amqp_client_instrumentation"), JEDIS("oa_jedis_instrumentation"), OKHTTP("oa_okhttp_instrumentation"),
		LINKED_BLOCKING_QUEUE("oa_linked_blocking_queue_instrumentation"), KAFKA("oa_kafka_clients_instrumentation"),
		REDISSON("oa_redisson_instrumentation"), JPA("oa_jpa_instrumentation"), MONGO("oa_mongo_instrumentation"),
		MANUAL_MOCK("oa_manual_mock-v2"), SKIP_INSTRUMENTATION("oa_skip_instrumentation"),
		SPRING_KAFKA("oa_spring_kafka_instrumentation"), LETTUCE("oa_lettuce_instrumentation"),
		NIMBUS("oa_nimbus_instrumentation"), SPRING_JWT("oa_spring_jwt_instrumentation"),
		SPRING_CACHE("oa_spring_cache_instrumentation"), REACTOR_NETTY_HTTP("oa_reactor_netty_http_instrumentation"),
		AEROSPIKE("oa_aerospike_instrumentation");

		private final String key;

		private InstrumentationName(String key) {
			this.key = key;
		}

		public String getKey() {
			return this.key;
		}
	}
}
