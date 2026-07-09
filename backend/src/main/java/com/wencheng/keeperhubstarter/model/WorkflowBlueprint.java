package com.wencheng.keeperhubstarter.model;

import java.util.List;
import java.util.Map;

public record WorkflowBlueprint(
        String name,
        String goal,
        List<String> steps,
        Map<String, Object> keeperHubWorkflowDraft,
        String aiGeneratePrompt,
        McpConfig mcpConfig
) {
}
