package com.wencheng.keeperhubstarter.core;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String dataPath,
        KeeperHub keeperhub
) {

    public record KeeperHub(
            String apiBaseUrl,
            String apiKey
    ) {
    }
}
