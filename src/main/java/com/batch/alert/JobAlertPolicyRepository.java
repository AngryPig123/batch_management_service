package com.batch.alert;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobAlertPolicyRepository extends JpaRepository<JobAlertPolicy, Long> {

    Optional<JobAlertPolicy> findByJobName(String jobName);
}
