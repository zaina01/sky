package com.sky.base.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME) // 注解保留到运行时
@Target(ElementType.FIELD)
public @interface ColumnInfo {
    String value();
    boolean primaryKey() default false;
    String width() default "100";
    String align() default "center";
    boolean required() default false;
}
