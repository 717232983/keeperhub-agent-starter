package com.wencheng.keeperhubstarter.api;

import com.wencheng.keeperhubstarter.core.ExecutionService;
import com.wencheng.keeperhubstarter.model.ExecutionRun;
import com.wencheng.keeperhubstarter.model.RunAnnotationRequest;
import com.wencheng.keeperhubstarter.model.RunRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/runs")
public class ExecutionController {
    private final ExecutionService executionService;

    public ExecutionController(ExecutionService executionService) {
        this.executionService = executionService;
    }

    @GetMapping
    public List<ExecutionRun> list() {
        return executionService.list();
    }

    @PostMapping("/dry-run")
    public ExecutionRun dryRun(@RequestBody RunRequest request) {
        return executionService.dryRun(request);
    }

    @PostMapping("/live")
    public ExecutionRun live(@RequestBody RunRequest request) {
        return executionService.liveRun(request);
    }

    @PatchMapping("/{id}/transaction")
    public ExecutionRun annotate(@PathVariable String id, @RequestBody RunAnnotationRequest request) {
        return executionService.annotate(id, request.transactionUrl());
    }
}
