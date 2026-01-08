package onoark.javaagent.mock.entity;

public class SpanMetadata {
    private String submoduleName;
    private String packageName;
    private Object readableInput;
    private String instrumentationName;

    public SpanMetadata() {
    }

    public SpanMetadata(String submoduleName, String packageName, Object readableInput, String instrumentationName) {
        this.submoduleName = submoduleName;
        this.packageName = packageName;
        this.readableInput = readableInput;
        this.instrumentationName = instrumentationName;
    }

    public void merge(SpanMetadata other) {
        if (other.submoduleName != null) {
            this.submoduleName = other.submoduleName;
        }
        if (other.packageName != null) {
            this.packageName = other.packageName;
        }
        if (other.readableInput != null) {
            this.readableInput = other.readableInput;
        }
    }

    public String getSubmoduleName() {
        return this.submoduleName;
    }

    public void setSubmoduleName(String submoduleName) {
        this.submoduleName = submoduleName;
    }

    public String getPackageName() {
        return this.packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public Object getReadableInput() {
        return this.readableInput;
    }

    public void setReadableInput(Object readableInput) {
        this.readableInput = readableInput;
    }

    public String getInstrumentationName() {
        return this.instrumentationName;
    }

    public void setInstrumentationName(String instrumentationName) {
        this.instrumentationName = instrumentationName;
    }
}