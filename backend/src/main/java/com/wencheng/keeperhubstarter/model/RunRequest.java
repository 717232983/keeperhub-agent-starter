package com.wencheng.keeperhubstarter.model;

import java.util.Map;

public record RunRequest(
        String workflowId,
        Map<String, Object> input
) {
}
