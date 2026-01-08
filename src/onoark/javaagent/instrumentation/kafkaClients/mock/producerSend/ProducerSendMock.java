//package onoark.javaagent.instrumentation.kafkaClients.mock.producerSend;
//
//import java.security.NoSuchAlgorithmException;
//import java.util.concurrent.CompletableFuture;
//import java.util.concurrent.Executors;
//import java.util.concurrent.Future;
//
//import onoark.javaagent.instrumentation.amqpClient.mock.producer.common.OutputMeta;
//import onoark.javaagent.bootstrap.EnumManager;
//import onoark.javaagent.bootstrap.SdkLogger;
//import onoark.javaagent.bootstrap.jsonschema.JsonSchemaGenerator;
//import onoark.javaagent.tooling.instrumentation.InstrumentationModule;
//import org.apache.kafka.clients.producer.ProducerRecord;
//import org.apache.kafka.clients.producer.RecordMetadata;
//
//public class ProducerSendMock
//extends HtInstrumentationMockAbstract<InputMeta, ReadableInput, ProcessedInput, ProcessedInputSchema, OutputMeta, ReadableOutput, ReadableOutput, ProcessedOutputSchema> {
//    public static final String mockSymbol = "KafkaSendMock";
//    public static final String submoduleName = "producer-send";
//    public static final int mockVersion = 1;
//
//    public ProducerSendMock(InstrumentationModule module, String moduleName) {
//        super(module, EnumManager.MockType.INSTRUMENTATION, submoduleName, moduleName, EnumManager.FunctionTypeEnum.NA, true, false, 1, mockSymbol);
//    }
//
//    public static InstrumentationMockReplayValue<Object, Object> replayData(ProducerRecord<Object, Object> producerRecord) {
//        try {
//            ProducerSendMock mock = ProducerSendMock.setReadableInput(producerRecord);
//            return mock.getReplayValue();
//        }
//        catch (Exception e) {
//            SdkLogger.err("Error in replaying data: " + e.getMessage());
//            return null;
//        }
//    }
//
//    public static void recordData(ProducerSendMock mock, Future<RecordMetadata> futureResult) {
//        try {
//            CompletableFuture<RecordMetadata> completableFuture = ProducerSendMock.makeCompletableFuture(futureResult);
//            completableFuture.thenAcceptAsync(metadata -> {
//                ReadableOutput readableOutput = new ReadableOutput();
//                readableOutput.setRecordMetadata((RecordMetadata)metadata);
//                try {
//                    mock.setOutput(readableOutput, new OutputMeta());
//                    mock.save();
//                }
//                catch (Exception e) {
//                    SdkLogger.err("Error in recording data: " + e.getMessage());
//                }
//            });
//        }
//        catch (Exception e) {
//            SdkLogger.err("Error in recording data: " + e.getMessage());
//        }
//    }
//
//    public static ProducerSendMock setReadableInput(ProducerRecord<Object, Object> producerRecord) throws NoSuchAlgorithmException {
//        KafkaClientsInstrumentationModule module = new KafkaClientsInstrumentationModule();
//        ProducerSendMock mock = new ProducerSendMock(module, "kafkajs");
//        ReadableInput readableInput = new ReadableInput();
//        readableInput.setRecord(producerRecord);
//        mock.setReadableInput(readableInput, new InputMeta());
//        return mock;
//    }
//
//    private static <T> CompletableFuture<T> makeCompletableFuture(Future<T> future) {
//        CompletableFuture completableFuture = new CompletableFuture();
//        Executors.newSingleThreadExecutor().submit(() -> {
//            try {
//                completableFuture.complete(future.get());
//            }
//            catch (Exception e) {
//                completableFuture.completeExceptionally(e);
//            }
//        });
//        return completableFuture;
//    }
//
//    @Override
//    public ProcessedInput generateProcessedInput() {
//        ProcessedInput processedInput = new ProcessedInput();
//        Record record = ((ReadableInput)this.readableInput).getRecord();
//        Record newRecord = new Record(record.getTopic(), record.getPartition(), null, record.getKey(), record.getValue(), record.getTimestamp());
//        processedInput.setRecord(newRecord);
//        return processedInput;
//    }
//
//    @Override
//    public ProcessedInputSchema generateProcessedInputSchema() {
//        ProcessedInputSchema processedInputSchema = new ProcessedInputSchema();
//        try {
//            processedInputSchema.setRecord(JsonSchemaGenerator.generateSchema(((ReadableInput)this.readableInput).getRecord(), false));
//        }
//        catch (IllegalAccessException e) {
//            SdkLogger.err("Error in generating processed input schema: " + e.getMessage());
//        }
//        return processedInputSchema;
//    }
//
//    @Override
//    public ReadableOutput generateReadableOutput(ReadableOutput readableOutput) {
//        return readableOutput;
//    }
//
//    @Override
//    public ProcessedOutputSchema generateProcessedOutputSchema(ReadableOutput readableOutput) {
//        ProcessedOutputSchema processedOutputSchema = new ProcessedOutputSchema();
//        try {
//            processedOutputSchema.setRecordMetaData(JsonSchemaGenerator.generateSchema(readableOutput.getRecordMetadata(), false));
//        }
//        catch (IllegalAccessException e) {
//            SdkLogger.err("Error in generating processed output schema: " + e.getMessage());
//        }
//        return processedOutputSchema;
//    }
//}
