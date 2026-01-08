package onoark.javaagent.bootstarp.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import onoark.javaagent.bootstrap.EnumManager;

@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.METHOD})
public @interface OASkipInstrumentation {
    public EnumManager.InstrumentationName[] value();
}
