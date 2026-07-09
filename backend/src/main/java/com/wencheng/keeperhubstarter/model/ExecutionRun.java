package com.wencheng.keeperhubstarter.model;

import java.time.OffsetDateTime;
import java.util.List;

public record ExecutionRun(
        String id,
        String mode,
        String status,
        String workflowId,
        String executionId,
        List<TransactionHash> transactionHashes,
        String transactionUrl,
        String message,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
