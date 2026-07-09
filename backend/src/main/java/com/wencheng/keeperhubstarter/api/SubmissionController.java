package com.wencheng.keeperhubstarter.api;

import com.wencheng.keeperhubstarter.core.SubmissionService;
import com.wencheng.keeperhubstarter.model.SubmissionPack;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/submission")
public class SubmissionController {
    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @GetMapping
    public SubmissionPack get() {
        return submissionService.build();
    }
}
