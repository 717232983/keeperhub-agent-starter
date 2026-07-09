package com.wencheng.keeperhubstarter.api;

import com.wencheng.keeperhubstarter.core.AppStateService;
import com.wencheng.keeperhubstarter.core.WorkflowBlueprintService;
import com.wencheng.keeperhubstarter.model.WorkflowBlueprint;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/blueprint")
public class WorkflowController {
    private final AppStateService stateService;
    private final WorkflowBlueprintService blueprintService;

    public WorkflowController(AppStateService stateService, WorkflowBlueprintService blueprintService) {
        this.stateService = stateService;
        this.blueprintService = blueprintService;
    }

    @GetMapping
    public WorkflowBlueprint get() {
        return blueprintService.build(stateService.settings());
    }
}
