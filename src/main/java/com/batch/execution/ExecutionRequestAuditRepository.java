package com.batch.execution;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExecutionRequestAuditRepository extends JpaRepository<ExecutionRequestAudit, Long> {

    Optional<ExecutionRequestAudit> findByJobExecutionId(Long jobExecutionId);
}
