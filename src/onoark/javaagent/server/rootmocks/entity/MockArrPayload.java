package onoark.javaagent.server.rootmocks.entity;

import java.util.Date;
import onoark.javaagent.bootstrap.EnumManager;

public class MockArrPayload {
	private String id;
	private EnumManager.SdkType sdkType;
	private EnumManager.MockType mockType;
	private int mockVersion;
	private boolean isRootMock;
	private boolean isImportant;
	private String instrumentationName;
	private String packageName;
	private String moduleName;
	private String submoduleName;
	private String functionType;
	private Object readableInput;
	private Object inputMeta;
	private Object processedInput;
	private Object similarityObj;
	private Object processedInputSchema;
	private Object inputValueHashWithoutLangType;
	private EnumManager.OutputStatus outputStatus;
	private Object readableOutput;
	private Object realOutput;
	private Object outputValueHashWithoutLangType;
	private Object outputMeta;
	private Object processedOutputSchema;
	private Object err;
	private Object syncCallbackRetVal;
	private Object syncCallbackError;
	private String dedupHash;
	private String inputSchemaHash;
	private String inputValueHash;
	private String outputSchemaHash;
	private String outputValueHash;
	private String timestamp;
	private String htSpanGenerationId;
	private Date htSpanGenerationTimestamp;
	private Date lastMockUpdatedAt;
	private String httpRequestId;
	private String htRequestId;
	private String serviceId;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public EnumManager.SdkType getSdkType() {
		return this.sdkType;
	}

	public void setSdkType(EnumManager.SdkType sdkType) {
		this.sdkType = sdkType;
	}

	public EnumManager.MockType getMockType() {
		return this.mockType;
	}

	public void setMockType(EnumManager.MockType mockType) {
		this.mockType = mockType;
	}

	public int getMockVersion() {
		return this.mockVersion;
	}

	public void setMockVersion(int mockVersion) {
		this.mockVersion = mockVersion;
	}

	public boolean isRootMock() {
		return this.isRootMock;
	}

	public void setRootMock(boolean rootMock) {
		this.isRootMock = rootMock;
	}

	public boolean isImportant() {
		return this.isImportant;
	}

	public void setImportant(boolean important) {
		this.isImportant = important;
	}

	public String getInstrumentationName() {
		return this.instrumentationName;
	}

	public void setInstrumentationName(String instrumentationName) {
		this.instrumentationName = instrumentationName;
	}

	public String getModuleName() {
		return this.moduleName;
	}

	public void setModuleName(String moduleName) {
		this.moduleName = moduleName;
	}

	public String getSubmoduleName() {
		return this.submoduleName;
	}

	public void setSubmoduleName(String submoduleName) {
		this.submoduleName = submoduleName;
	}

	public String getFunctionType() {
		return this.functionType;
	}

	public void setFunctionType(String functionType) {
		this.functionType = functionType;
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

	public Object getSimilarityObj() {
		return this.similarityObj;
	}

	public void setSimilarityObj(Object similarityObj) {
		this.similarityObj = similarityObj;
	}

	public Object getProcessedInputSchema() {
		return this.processedInputSchema;
	}

	public void setProcessedInputSchema(Object processedInputSchema) {
		this.processedInputSchema = processedInputSchema;
	}

	public EnumManager.OutputStatus getOutputStatus() {
		return this.outputStatus;
	}

	public void setOutputStatus(EnumManager.OutputStatus outputStatus) {
		this.outputStatus = outputStatus;
	}

	public Object getReadableOutput() {
		return this.readableOutput;
	}

	public void setReadableOutput(Object readableOutput) {
		this.readableOutput = readableOutput;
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

	public String getDedupHash() {
		return this.dedupHash;
	}

	public void setDedupHash(String dedupHash) {
		this.dedupHash = dedupHash;
	}

	public String getInputSchemaHash() {
		return this.inputSchemaHash;
	}

	public void setInputSchemaHash(String inputSchemaHash) {
		this.inputSchemaHash = inputSchemaHash;
	}

	public String getInputValueHash() {
		return this.inputValueHash;
	}

	public void setInputValueHash(String inputValueHash) {
		this.inputValueHash = inputValueHash;
	}

	public String getOutputSchemaHash() {
		return this.outputSchemaHash;
	}

	public void setOutputSchemaHash(String outputSchemaHash) {
		this.outputSchemaHash = outputSchemaHash;
	}

	public String getOutputValueHash() {
		return this.outputValueHash;
	}

	public void setOutputValueHash(String outputValueHash) {
		this.outputValueHash = outputValueHash;
	}

	public String getTimestamp() {
		return this.timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	public String getHtSpanGenerationId() {
		return this.htSpanGenerationId;
	}

	public void setHtSpanGenerationId(String htSpanGenerationId) {
		this.htSpanGenerationId = htSpanGenerationId;
	}

	public Date getHtSpanGenerationTimestamp() {
		return this.htSpanGenerationTimestamp;
	}

	public void setHtSpanGenerationTimestamp(Date htSpanGenerationTimestamp) {
		this.htSpanGenerationTimestamp = htSpanGenerationTimestamp;
	}

	public Date getLastMockUpdatedAt() {
		return this.lastMockUpdatedAt;
	}

	public void setLastMockUpdatedAt(Date lastMockUpdatedAt) {
		this.lastMockUpdatedAt = lastMockUpdatedAt;
	}

	public String getHttpRequestId() {
		return this.httpRequestId;
	}

	public void setHttpRequestId(String httpRequestId) {
		this.httpRequestId = httpRequestId;
	}

	public String getHtRequestId() {
		return this.htRequestId;
	}

	public void setHtRequestId(String htRequestId) {
		this.htRequestId = htRequestId;
	}

	public String getServiceId() {
		return this.serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public String getPackageName() {
		return this.packageName;
	}

	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}

	public Object getOutputValueHashWithoutLangType() {
		return this.outputValueHashWithoutLangType;
	}

	public void setOutputValueHashWithoutLangType(Object outputValueHashWithoutLangType) {
		this.outputValueHashWithoutLangType = outputValueHashWithoutLangType;
	}

	public Object getInputValueHashWithoutLangType() {
		return this.inputValueHashWithoutLangType;
	}

	public void setInputValueHashWithoutLangType(Object inputValueHashWithoutLangType) {
		this.inputValueHashWithoutLangType = inputValueHashWithoutLangType;
	}
}
