package onoark.javaagent.tooling.htTags;

import onoark.javaagent.bootstrap.EnumManager;

public class Tag {
    String name;
    String value;
    EnumManager.TagType type;

    public Tag(String name, String value, EnumManager.TagType type) {
        this.name = name;
        this.value = value;
        this.type = type;
    }

    public Tag() {
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public EnumManager.TagType getType() {
        return this.type;
    }

    public void setType(EnumManager.TagType type) {
        this.type = type;
    }
}