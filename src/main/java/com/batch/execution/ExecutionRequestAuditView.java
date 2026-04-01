package com.batch.execution;

import java.time.LocalDateTime;
import java.util.Map;

public record ExecutionRequestAuditView(
        String requestType,
        String requestedBy,
        LocalDateTime requestedAt,
        Map<String, String> rawParameters
) {
}
