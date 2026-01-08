//package onoark.javaagent.instrumentation.amqpClient.mock.producer.basicPublish;
//
//import java.security.NoSuchAlgorithmException;
//import java.util.List;
//
//import com.rabbitmq.client.AMQP;
//
//import onoark.javaagent.bootstrap.EnumManager;
//import onoark.javaagent.bootstrap.SdkLogger;
//import onoark.javaagent.bootstrap.hooks.httpDto.ReadableOutput;
//import onoark.javaagent.bootstrap.jsonschema.JsonSchemaGenerator;
//import onoark.javaagent.instrumentation.amqpClient.mock.consumer.hanlder.handleDelivery.AmqpClientInstrumentationModule;
//import onoark.javaagent.instrumentation.tomcat.mock.entity.ProcessedOutputSchema;
//import onoark.javaagent.tooling.instrumentation.InstrumentationModule;
//
//public class BasicPublishMock extends
//		OaInstrumentationMockAbstract<InputMeta, ReadableInput, ProcessedInput, ProcessedInputSchema, OutputMeta, ReadableOutput, ReadableOutput, ProcessedOutputSchema> {
//	public static final String mockSymbol = "AmqpClientBasicPublishMock";
//	public static final String submoduleName = "basicPublish";
//	public static final int mockVersion = 1;
//
//	public BasicPublishMock(InstrumentationModule module, String moduleName) {
//		super(module, EnumManager.MockType.INSTRUMENTATION, submoduleName, moduleName,
//				EnumManager.FunctionTypeEnum.SYNC, true, false, 1, mockSymbol, List.of("properties"));
//	}
//
//	public static void recordData(String exchange, String routingKey, boolean mandatory, boolean immediate,
//			AMQP.BasicProperties properties, byte[] message) {
//		try {
//			BasicPublishMock mock = BasicPublishMock.getBasicPublishMock(exchange, routingKey, mandatory, immediate,
//					properties, message);
//			mock.setOutput(new ReadableOutput(), new OutputMeta());
//			mock.save();
//		} catch (Exception e) {
//			SdkLogger.err("Error in saving basic publish data: " + e.getMessage());
//		}
//	}
//
//	public static void replayValue(String exchange, String routingKey, boolean mandatory, boolean immediate,
//			AMQP.BasicProperties properties, byte[] message) {
//		try {
//			BasicPublishMock mock = BasicPublishMock.getBasicPublishMock(exchange, routingKey, mandatory, immediate,
//					properties, message);
//			mock.getReplayValue();
//		} catch (Exception e) {
//			SdkLogger.err("Error in getting replay value for basicPublish " + e.getMessage());
//		}
//	}
//
//	private static BasicPublishMock getBasicPublishMock(String exchange, String routingKey, boolean mandatory,
//			boolean immediate, AMQP.BasicProperties properties, byte[] message) throws NoSuchAlgorithmException {
//		AmqpClientInstrumentationModule module = new AmqpClientInstrumentationModule();
//		BasicPublishMock mock = new BasicPublishMock(module, "amqpClient");
//		String contentType = properties.getContentType();
//		ReadableInput input = new ReadableInput();
//		input.setExchange(exchange);
//		input.setRoutingKey(routingKey);
//		input.setMandatory(mandatory);
//		input.setImmediate(immediate);
//		input.setProperties(properties);
//		AmqpMessageParser.ParsedMessage parsedMessage = AmqpMessageParser.bytesToString(message, contentType);
//		input.setMessage(parsedMessage.getContent());
//		input.setMessageType(parsedMessage.getMessageType());
//		mock.setReadableInput(input, new InputMeta(parsedMessage.getContentBufferBase64()));
//		return mock;
//	}
//
//	@Override
//	public ProcessedInput generateProcessedInput() {
//		ProcessedInput processedInput = new ProcessedInput();
//		processedInput.setExchange(((ReadableInput) this.readableInput).getExchange());
//		if (((ReadableInput) this.readableInput).getRoutingKey().startsWith("amq.gen-")) {
//			processedInput.setRoutingKey("amq.gen-default");
//		} else {
//			processedInput.setRoutingKey(((ReadableInput) this.readableInput).getRoutingKey());
//		}
//		processedInput.setMandatory(((ReadableInput) this.readableInput).isMandatory());
//		processedInput.setImmediate(((ReadableInput) this.readableInput).isImmediate());
//		AMQP.BasicProperties properties = ((ReadableInput) this.readableInput).getProperties();
//		if (properties != null && properties.getHeaders() != null) {
//			AMQP.BasicProperties.Builder builder = properties.builder();
//			builder.headers(null);
//			processedInput.setProperties(builder.build());
//		} else {
//			processedInput.setProperties(properties);
//		}
//		processedInput.setMessage(((ReadableInput) this.readableInput).getMessage());
//		processedInput.setMessageType(((ReadableInput) this.readableInput).getMessageType());
//		return processedInput;
//	}
//
//	@Override
//	public ProcessedInputSchema generateProcessedInputSchema() {
//		ProcessedInputSchema processedInputSchema = new ProcessedInputSchema();
//		try {
//			processedInputSchema.setExchange(((ReadableInput) this.readableInput).getExchange());
//			processedInputSchema.setRoutingKey(((ReadableInput) this.readableInput).getRoutingKey());
//			processedInputSchema.setMessage(
//					JsonSchemaGenerator.generateSchema(((ReadableInput) this.readableInput).getMessage(), false));
//			processedInputSchema.setMessageType(JsonSchemaGenerator
//					.generateSchema((Object) ((ReadableInput) this.readableInput).getMessageType(), false));
//		} catch (IllegalAccessException e) {
//			SdkLogger.err("Error in generating processed input schema: " + e.getMessage());
//		}
//		return processedInputSchema;
//	}
//
//	@Override
//	public ReadableOutput generateReadableOutput(ReadableOutput readableOutput) {
//		return readableOutput;
//	}
//
//	@Override
//	public ProcessedOutputSchema generateProcessedOutputSchema(ReadableOutput readableOutput) {
//		return new ProcessedOutputSchema();
//	}
//}
