package com.batch.job.annotation;

import com.batch.job.JobParameterType;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({})
@Retention(RetentionPolicy.RUNTIME)
public @interface BatchJobParameterSpec {

    String key();

    JobParameterType type();

    boolean required() default false;

    String description() default "";

    boolean identifying() default true;

    String defaultValue() default "";
}
