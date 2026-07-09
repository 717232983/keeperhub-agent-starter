package com.wencheng.keeperhubstarter.model;

import java.util.List;

public record SubmissionPack(
        String projectTitle,
        String tagline,
        String shortDescription,
        String longDescription,
        List<String> features,
        List<String> judgingNotes,
        String repoUrl,
        String demoVideoUrl,
        String transactionUrl,
        String bountyStatement,
        String readmeChecklist
) {
}
