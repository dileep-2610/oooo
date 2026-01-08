///*
// * Decompiled with CFR 0.152.
// * 
// * Could not load the following classes:
// *  org.apache.kafka.clients.producer.ProducerRecord
// *  org.apache.kafka.clients.producer.RecordMetadata
// *  org.apache.kafka.common.TopicPartition
// */
//package onoark.javaagent.instrumentation.kafkaClients;
//
//importio.opentelemetry.context.Context;
//
//import onoark.javaagent.bootstrao.util.StringConstantsUtils;
//import onoark.javaagent.bootstrap.hooks.httpDto.ReadableOutput;
//import onoark.javaagent.mock.helper.MockConstantsHelper;
//import onoark.javaagent.mock.helper.OASpanUtils;
//import onoark.javaagent.tooling.instrumentation.TypeInstrumentation;
//import onoark.javaagent.tooling.instrumentation.TypeTransformer;
//import net.bytebuddy.description.type.TypeDescription;
//import net.bytebuddy.matcher.ElementMatcher;
//import net.bytebuddy.matcher.ElementMatchers;
//import java.lang.reflect.Constructor;
//import java.util.concurrent.Callable;
//import java.util.concurrent.CompletableFuture;
//import java.util.concurrent.Future;
//
//import org.apache.kafka.clients.producer.ProducerRecord;
//import org.apache.kafka.clients.producer.RecordMetadata;
//import org.apache.kafka.common.TopicPartition;
//
//import io.opentelemetry.context.Context;
//
//public class ProducerInstrumentation implements TypeInstrumentation {
//	@Override
//	public ElementMatcher<TypeDescription> typeMatcher() {
//		return ElementMatchers.named("org.apache.kafka.clients.producer.KafkaProducer");
//	}
//
//	@Override
//	public void transform(TypeTransformer transformer) {
//		transformer.applyMethodDelegationToMethod(ElementMatchers.named("send").and(ElementMatchers.takesArguments(2)),
//				HtProducerInterceptor.class.getName());
//		transformer.applyMethodDelegationToMethod(
//				ElementMatchers.named("initTransactions").and(ElementMatchers.takesArguments(0)),
//				HtProducerInterceptor.class.getName());
//		transformer.applyMethodDelegationToMethod(
//				ElementMatchers.named("beginTransaction").and(ElementMatchers.takesArguments(0)),
//				HtProducerInterceptor.class.getName());
//		transformer.applyMethodDelegationToMethod(
//				ElementMatchers.named("commitTransaction").and(ElementMatchers.takesArguments(0)),
//				HtProducerInterceptor.class.getName());
//		transformer.applyMethodDelegationToMethod(
//				ElementMatchers.named("abortTransaction").and(ElementMatchers.takesArguments(0)),
//				HtProducerInterceptor.class.getName());
//	}
//
//	public static class HtProducerInterceptor {
//		public static Object send(Callable<?> callable, Object[] args, Object object) throws Exception {
//			String requestId;
//			ProducerRecord producerRecord = (ProducerRecord) args[0];
//			if (!OASpanUtils.isRootTraceFn()
//					&& (requestId = Context.current().get(MockConstantsHelper.OA_REQUEST_ID)) != null) {
//				producerRecord.headers().add(StringConstantsUtils.PARENT_REQUEST_HEADER, requestId.getBytes());
//			}
//			if (StringConstantsUtils.MODE.equals("RECORD")) {
//				ProducerSendMock producerSendMock = ProducerSendMock
//						.setReadableInput((ProducerRecord<Object, Object>) producerRecord);
//				Future future = (Future) callable.call();
//				ProducerSendMock.recordData(producerSendMock, future);
//				return future;
//			}
//			if (StringConstantsUtils.MODE.equals("REPLAY")) {
//				RecordMetadata recordMetadata;
//				InstrumentationMockReplayValue<Object, Object> replayValue = ProducerSendMock
//						.replayData((ProducerRecord<Object, Object>) producerRecord);
//				if (replayValue == null) {
//					recordMetadata = new RecordMetadata(null, 0L, 0L, 0L, Long.valueOf(0L), 0, 0);
//				} else {
//					ReadableOutput output = (ReadableOutput) replayValue.getOutput();
//					Metadata metaData = output.getRecordMetadata();
//					try {
//						recordMetadata = new RecordMetadata(
//								new TopicPartition(metaData.getTopic(), metaData.getPartition()), metaData.getOffset(),
//								0, metaData.getTimestamp(), metaData.getSerializedKeySize(),
//								metaData.getSerializedValueSize());
//					} catch (NoSuchMethodError e) {
//						Constructor constructor = RecordMetadata.class.getConstructor(TopicPartition.class, Long.TYPE,
//								Long.TYPE, Long.TYPE, Long.class, Integer.TYPE, Integer.TYPE);
//						recordMetadata = (RecordMetadata) constructor.newInstance(
//								new TopicPartition(metaData.getTopic(), metaData.getPartition()), metaData.getOffset(),
//								0, metaData.getTimestamp(), null, metaData.getSerializedKeySize(),
//								metaData.getSerializedValueSize());
//					}
//				}
//				return CompletableFuture.completedFuture(recordMetadata);
//			}
//			return callable.call();
//		}
//
//		public static void initTransactions(Callable<?> callable, Object[] args, Object object) throws Exception {
//			if (!StringConstantsUtils.MODE.equals("REPLAY")) {
//				callable.call();
//			}
//		}
//
//		public static void beginTransaction(Callable<?> callable, Object[] args, Object object) throws Exception {
//			if (!StringConstantsUtils.MODE.equals("REPLAY")) {
//				callable.call();
//			}
//		}
//
//		public static void commitTransaction(Callable<?> callable, Object[] args, Object object) throws Exception {
//			if (!StringConstantsUtils.MODE.equals("REPLAY")) {
//				callable.call();
//			}
//		}
//
//		public static void abortTransaction(Callable<?> callable, Object[] args, Object object) throws Exception {
//			if (!StringConstantsUtils.MODE.equals("REPLAY")) {
//				callable.call();
//			}
//		}
//	}
//}
