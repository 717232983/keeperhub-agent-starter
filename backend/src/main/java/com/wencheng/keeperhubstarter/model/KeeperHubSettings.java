package com.wencheng.keeperhubstarter.model;

public record KeeperHubSettings(
        String apiBaseUrl,
        String mcpUrl,
        String workflowId,
        String walletAddress,
        String transactionUrl,
        String githubUrl,
        String demoVideoUrl,
        boolean apiKeyPresent
) {

    public static KeeperHubSettings defaults(String apiBaseUrl, boolean apiKeyPresent) {
        return new KeeperHubSettings(
                apiBaseUrl,
                "https://app.keeperhub.com/mcp",
                "",
                "",
                "",
                "",
                "",
                apiKeyPresent
        );
    }

    public KeeperHubSettings withApiKeyPresent(boolean value) {
        return new KeeperHubSettings(apiBaseUrl, mcpUrl, workflowId, walletAddress, transactionUrl, githubUrl, demoVideoUrl, value);
    }
}
