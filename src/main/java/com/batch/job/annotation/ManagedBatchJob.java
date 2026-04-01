package com.batch.job.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ManagedBatchJob {

    String jobName();

    String displayName();

    String description();

    String jobGroup() default "DEFAULT";

    boolean active() default true;

    boolean restartable() default true;

    boolean allowParallel() default false;

    BatchJobParameterSpec[] parameters() default {};
}
