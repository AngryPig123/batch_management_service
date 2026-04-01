package com.batch.job;

import java.util.Map;
import org.springframework.batch.core.Job;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobRegistrationValidator {

    @Bean
    ApplicationRunner validateRegisteredJobs(JobMetadataRegistry jobMetadataRegistry, Map<String, Job> jobs) {
        return args -> {
            for (BatchJobDefinition definition : jobMetadataRegistry.getDefinitions()) {
                if (!jobs.containsKey(definition.jobName())) {
                    throw new IllegalStateException("ManagedBatchJob definition exists without matching Job bean: " + definition.jobName());
                }
            }
        };
    }
}
