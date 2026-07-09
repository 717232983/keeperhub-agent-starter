package com.wencheng.keeperhubstarter.model;

import java.util.ArrayList;
import java.util.List;

public class AppState {
    private KeeperHubSettings settings;
    private List<ExecutionRun> runs = new ArrayList<>();

    public KeeperHubSettings getSettings() {
        return settings;
    }

    public void setSettings(KeeperHubSettings settings) {
        this.settings = settings;
    }

    public List<ExecutionRun> getRuns() {
        return runs;
    }

    public void setRuns(List<ExecutionRun> runs) {
        this.runs = runs == null ? new ArrayList<>() : runs;
    }
}
