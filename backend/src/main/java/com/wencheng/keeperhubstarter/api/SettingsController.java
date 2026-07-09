package com.wencheng.keeperhubstarter.api;

import com.wencheng.keeperhubstarter.core.AppStateService;
import com.wencheng.keeperhubstarter.model.KeeperHubSettings;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {
    private final AppStateService stateService;

    public SettingsController(AppStateService stateService) {
        this.stateService = stateService;
    }

    @GetMapping
    public KeeperHubSettings get() {
        return stateService.settings();
    }

    @PutMapping
    public KeeperHubSettings save(@RequestBody KeeperHubSettings settings) {
        return stateService.saveSettings(settings);
    }
}
