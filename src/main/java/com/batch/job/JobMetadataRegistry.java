package com.batch.job;

import com.batch.job.annotation.BatchJobParameterSpec;
import com.batch.job.annotation.ManagedBatchJob;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class JobMetadataRegistry {

    private final Map<String, BatchJobDefinition> definitionsByName;

    public JobMetadataRegistry(ApplicationContext applicationContext) {
        this.definitionsByName = applicationContext.getBeansWithAnnotation(ManagedBatchJob.class)
                .values()
                .stream()
                .map(this::toDefinition)
                .collect(java.util.stream.Collectors.toUnmodifiableMap(BatchJobDefinition::jobName, Function.identity()));
    }

    public List<BatchJobDefinition> getDefinitions() {
        return definitionsByName.values().stream()
                .sorted(Comparator.comparing(BatchJobDefinition::jobName))
                .toList();
    }

    public BatchJobDefinition getDefinition(String jobName) {
        BatchJobDefinition definition = definitionsByName.get(jobName);
        if (definition == null) {
            throw new IllegalArgumentException("Unknown job: " + jobName);
        }
        return definition;
    }

    private BatchJobDefinition toDefinition(Object bean) {
        Class<?> targetClass = AopUtils.getTargetClass(bean);
        ManagedBatchJob annotation = targetClass.getAnnotation(ManagedBatchJob.class);
        List<JobParameterDefinition> parameters = java.util.Arrays.stream(annotation.parameters())
                .map(this::toParameterDefinition)
                .toList();
        return new BatchJobDefinition(
                annotation.jobName(),
                annotation.displayName(),
                annotation.description(),
                annotation.jobGroup(),
                annotation.active(),
                annotation.restartable(),
                annotation.allowParallel(),
                parameters
        );
    }

    private JobParameterDefinition toParameterDefinition(BatchJobParameterSpec spec) {
        return new JobParameterDefinition(
                spec.key(),
                spec.type(),
                spec.required(),
                spec.description(),
                spec.identifying(),
                spec.defaultValue()
        );
    }
}
