package com.wencheng.keeperhubstarter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.wencheng.keeperhubstarter.core.AppProperties;
import com.wencheng.keeperhubstarter.core.AppStateService;
import com.wencheng.keeperhubstarter.model.KeeperHubSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class AppStateServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void clearedFieldsArePersistedAsBlankValues() {
        AppStateService service = newService();

        service.saveSettings(new KeeperHubSettings(
                "https://app.keeperhub.com/api",
                "https://app.keeperhub.com/mcp",
                "wf_demo",
                "0xabc",
                "https://sepolia.etherscan.io/tx/0x123",
                "https://github.com/example/repo",
                "https://youtu.be/demo",
                false
        ));

        service.saveSettings(new KeeperHubSettings(
                "https://app.keeperhub.com/api",
                "https://app.keeperhub.com/mcp",
                "",
                "",
                "",
                "",
                "",
                true
        ));

        AppStateService reloaded = newService();
        KeeperHubSettings settings = reloaded.settings();
        assertThat(settings.workflowId()).isEmpty();
        assertThat(settings.walletAddress()).isEmpty();
        assertThat(settings.transactionUrl()).isEmpty();
        assertThat(settings.githubUrl()).isEmpty();
        assertThat(settings.demoVideoUrl()).isEmpty();
    }

    @Test
    void apiKeyIsReportedFromEnvironmentConfigurationOnly() {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        Path statePath = tempDir.resolve("state-with-key.json");
        AppProperties properties = new AppProperties(
                statePath.toString(),
                new AppProperties.KeeperHub("https://app.keeperhub.com/api", "kh_test_key")
        );
        AppStateService service = new AppStateService(mapper, properties);

        assertThat(service.settings().apiKeyPresent()).isTrue();
    }

    private AppStateService newService() {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        Path statePath = tempDir.resolve("state.json");
        AppProperties properties = new AppProperties(
                statePath.toString(),
                new AppProperties.KeeperHub("https://app.keeperhub.com/api", "")
        );
        return new AppStateService(mapper, properties);
    }
}
