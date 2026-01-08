package onoark.javaagent.mock.entity;

import onoark.javaagent.bootstrap.EnumManager;

public class InstrumentationMockSchema {
	private int mockVersion;
	private int globalMockVersion;
	private EnumManager.FunctionTypeEnum functionType;
	private EnumManager.MockType mockType;
	private Object readableInput;
	private Object inputMeta;
	private Object processedInput;
	private Object processedInputSchema;
	private Object realOutput;
	private Object outputMeta;
	private Object readableOutput;
	private Object processedOutputSchema;
	private Object err;
	private Object syncCallbackRetVal;
	private Object syncCallbackError;
	private EnumManager.OutputStatus outputStatus;
	private Object similarityObj;

	public InstrumentationMockSchema(int mockVersion, EnumManager.FunctionTypeEnum functionType,
			EnumManager.MockType mockType, Object readableInput, Object inputMeta, Object processedInput,
			Object processedInputSchema, Object realOutput, Object outputMeta, Object readableOutput,
			Object processedOutputSchema, Object err, Object syncCallbackRetVal, Object syncCallbackError,
			EnumManager.OutputStatus outputStatus, int globalMockVersion) {
		this.mockVersion = mockVersion;
		this.globalMockVersion = globalMockVersion;
		this.functionType = functionType;
		this.mockType = mockType;
		this.readableInput = readableInput;
		this.inputMeta = inputMeta;
		this.processedInput = processedInput;
		this.processedInputSchema = processedInputSchema;
		this.realOutput = realOutput;
		this.outputMeta = outputMeta;
		this.readableOutput = readableOutput;
		this.processedOutputSchema = processedOutputSchema;
		this.err = err;
		this.syncCallbackRetVal = syncCallbackRetVal;
		this.syncCallbackError = syncCallbackError;
		this.outputStatus = outputStatus;
	}

	public InstrumentationMockSchema() {
	}

	public int getMockVersion() {
		return this.mockVersion;
	}

	public void setMockVersion(int mockVersion) {
		this.mockVersion = mockVersion;
	}

	public EnumManager.FunctionTypeEnum getFunctionType() {
		return this.functionType;
	}

	public void setFunctionType(EnumManager.FunctionTypeEnum functionType) {
		this.functionType = functionType;
	}

	public EnumManager.MockType getMockType() {
		return this.mockType;
	}

	public void setMockType(EnumManager.MockType mockType) {
		this.mockType = mockType;
	}

	public Object getReadableInput() {
		return this.readableInput;
	}

	public void setReadableInput(Object readableInput) {
		this.readableInput = readableInput;
	}

	public Object getInputMeta() {
		return this.inputMeta;
	}

	public void setInputMeta(Object inputMeta) {
		this.inputMeta = inputMeta;
	}

	public Object getProcessedInput() {
		return this.processedInput;
	}

	public void setProcessedInput(Object processedInput) {
		this.processedInput = processedInput;
	}

	public Object getProcessedInputSchema() {
		return this.processedInputSchema;
	}

	public void setProcessedInputSchema(Object processedInputSchema) {
		this.processedInputSchema = processedInputSchema;
	}

	public Object getRealOutput() {
		return this.realOutput;
	}

	public void setRealOutput(Object realOutput) {
		this.realOutput = realOutput;
	}

	public Object getOutputMeta() {
		return this.outputMeta;
	}

	public void setOutputMeta(Object outputMeta) {
		this.outputMeta = outputMeta;
	}

	public Object getReadableOutput() {
		return this.readableOutput;
	}

	public void setReadableOutput(Object readableOutput) {
		this.readableOutput = readableOutput;
	}

	public Object getProcessedOutputSchema() {
		return this.processedOutputSchema;
	}

	public void setProcessedOutputSchema(Object processedOutputSchema) {
		this.processedOutputSchema = processedOutputSchema;
	}

	public Object getErr() {
		return this.err;
	}

	public void setErr(Object err) {
		this.err = err;
	}

	public Object getSyncCallbackRetVal() {
		return this.syncCallbackRetVal;
	}

	public void setSyncCallbackRetVal(Object syncCallbackRetVal) {
		this.syncCallbackRetVal = syncCallbackRetVal;
	}

	public Object getSyncCallbackError() {
		return this.syncCallbackError;
	}

	public void setSyncCallbackError(Object syncCallbackError) {
		this.syncCallbackError = syncCallbackError;
	}

	public EnumManager.OutputStatus getOutputStatus() {
		return this.outputStatus;
	}

	public void setOutputStatus(EnumManager.OutputStatus outputStatus) {
		this.outputStatus = outputStatus;
	}

	public Object getSimilarityObj() {
		return this.similarityObj;
	}

	public void setSimilarityObj(Object similarityObj) {
		this.similarityObj = similarityObj;
	}
}
