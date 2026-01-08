package onoark.javaagent.instrumentation.springKafka.mock.entity;

public class ExtraMeta {
    private Object realMessage;

    public Object getRealMessage() {
        return this.realMessage;
    }

    public void setRealMessage(Object realMessage) {
        this.realMessage = realMessage;
    }
}