package onoark.javaagent.instrumentation.tomcat.mock.entity;

import onoark.javaagent.bootstrap.EnumManager;

public class ProcessedOutputSchema {
    private int statusCode;
    private EnumManager.HtHttpBodyType bodyType;
    private boolean hasBodyParsingError;
    private Object jsonBodySchema;

    public int getStatusCode() {
        return this.statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public EnumManager.HtHttpBodyType getBodyType() {
        return this.bodyType;
    }

    public void setBodyType(EnumManager.HtHttpBodyType bodyType) {
        this.bodyType = bodyType;
    }

    public boolean isHasBodyParsingError() {
        return this.hasBodyParsingError;
    }

    public void setHasBodyParsingError(boolean hasBodyParsingError) {
        this.hasBodyParsingError = hasBodyParsingError;
    }

    public Object getJsonBodySchema() {
        return this.jsonBodySchema;
    }

    public void setJsonBodySchema(Object jsonBodySchema) {
        this.jsonBodySchema = jsonBodySchema;
    }
}
