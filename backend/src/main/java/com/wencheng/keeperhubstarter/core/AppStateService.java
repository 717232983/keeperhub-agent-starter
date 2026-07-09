package com.wencheng.keeperhubstarter.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wencheng.keeperhubstarter.model.AppState;
import com.wencheng.keeperhubstarter.model.ExecutionRun;
import com.wencheng.keeperhubstarter.model.KeeperHubSettings;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class AppStateService {
    private final ObjectMapper objectMapper;
    private final AppProperties properties;
    private final Path statePath;
    private AppState cachedState;

    public AppStateService(ObjectMapper objectMapper, AppProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.statePath = Path.of(properties.dataPath()).toAbsolutePath().normalize();
    }

    public synchronized AppState state() {
        if (cachedState != null) {
            refreshSecretFlag(cachedState);
            return cachedState;
        }
        if (Files.exists(statePath)) {
            try {
                cachedState = objectMapper.readValue(statePath.toFile(), AppState.class);
            } catch (IOException ex) {
                throw new IllegalStateException("Cannot read local state: " + statePath, ex);
            }
        } else {
            cachedState = new AppState();
        }
        if (cachedState.getSettings() == null) {
            cachedState.setSettings(KeeperHubSettings.defaults(properties.keeperhub().apiBaseUrl(), apiKeyPresent()));
        }
        if (cachedState.getRuns() == null) {
            cachedState.setRuns(new ArrayList<>());
        }
        refreshSecretFlag(cachedState);
        return cachedState;
    }

    public synchronized KeeperHubSettings settings() {
        return state().getSettings();
    }

    public synchronized KeeperHubSettings saveSettings(KeeperHubSettings incoming) {
        AppState state = state();
        KeeperHubSettings next = normalizeSettings(incoming);
        state.setSettings(next);
        save(state);
        return next;
    }

    public synchronized List<ExecutionRun> runs() {
        return state().getRuns().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(ExecutionRun::createdAt).reversed())
                .toList();
    }

    public synchronized ExecutionRun appendRun(ExecutionRun run) {
        AppState state = state();
        List<ExecutionRun> runs = new ArrayList<>(state.getRuns());
        runs.add(run);
        state.setRuns(runs);
        save(state);
        return run;
    }

    public synchronized ExecutionRun replaceRun(ExecutionRun run) {
        AppState state = state();
        List<ExecutionRun> runs = new ArrayList<>(state.getRuns());
        for (int i = 0; i < runs.size(); i++) {
            if (runs.get(i).id().equals(run.id())) {
                runs.set(i, run);
                state.setRuns(runs);
                save(state);
                return run;
            }
        }
        runs.add(run);
        state.setRuns(runs);
        save(state);
        return run;
    }

    public synchronized ExecutionRun findRun(String id) {
        return state().getRuns().stream()
                .filter(run -> run.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Run not found: " + id));
    }

    private void save(AppState state) {
        try {
            Files.createDirectories(statePath.getParent());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(statePath.toFile(), state);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot write local state: " + statePath, ex);
        }
    }

    private KeeperHubSettings normalizeSettings(KeeperHubSettings incoming) {
        KeeperHubSettings current = settings();
        String apiBaseUrl = blankIfNull(incoming.apiBaseUrl());
        if (apiBaseUrl.isBlank()) {
            apiBaseUrl = properties.keeperhub().apiBaseUrl();
        }
        String mcpUrl = blankIfNull(incoming.mcpUrl());
        if (mcpUrl.isBlank()) {
            mcpUrl = "https://app.keeperhub.com/mcp";
        }
        // Clearable fields are intentionally persisted as empty strings when the UI clears them.
        return new KeeperHubSettings(
                apiBaseUrl,
                mcpUrl,
                blankIfNull(incoming.workflowId()),
                blankIfNull(incoming.walletAddress()),
                blankIfNull(incoming.transactionUrl()),
                blankIfNull(incoming.githubUrl()),
                blankIfNull(incoming.demoVideoUrl()),
                apiKeyPresent()
        );
    }

    private void refreshSecretFlag(AppState state) {
        state.setSettings(state.getSettings().withApiKeyPresent(apiKeyPresent()));
    }

    private boolean apiKeyPresent() {
        return properties.keeperhub().apiKey() != null && !properties.keeperhub().apiKey().isBlank();
    }

    private String blankIfNull(String value) {
        return value == null ? "" : value.trim();
    }
}
