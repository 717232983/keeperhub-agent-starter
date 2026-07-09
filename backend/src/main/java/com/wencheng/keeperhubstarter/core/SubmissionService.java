package com.wencheng.keeperhubstarter.core;

import com.wencheng.keeperhubstarter.model.ExecutionRun;
import com.wencheng.keeperhubstarter.model.KeeperHubSettings;
import com.wencheng.keeperhubstarter.model.SubmissionPack;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubmissionService {
    private final AppStateService stateService;

    public SubmissionService(AppStateService stateService) {
        this.stateService = stateService;
    }

    public SubmissionPack build() {
        KeeperHubSettings settings = stateService.settings();
        String txUrl = firstNonBlank(settings.transactionUrl(), stateService.runs().stream()
                .map(ExecutionRun::transactionUrl)
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .orElse(""));
        return new SubmissionPack(
                "KeeperHub Agent Starter + Execution Monitor",
                "A zero-to-first-transaction kit for AI agents using KeeperHub MCP.",
                "KeeperHub Agent Starter helps a new builder connect an AI agent to KeeperHub, generate a safe workflow or direct execution proof, execute it once, and preserve the transaction proof, status, logs, and submission-ready materials in one place.",
                """
                KeeperHub Agent Starter + Execution Monitor is a developer onboarding kit for the KeeperHub Agents Onchain Hackathon.

                The project focuses on the hard first mile: getting from an empty setup to a verifiable onchain execution through KeeperHub. It provides a Spring Boot API, a Vue dashboard, MCP configuration output, a workflow blueprint, execution tracking, and DoraHacks-ready submission copy. Builders can start in dry-run mode, then add a KeeperHub organization API key and workflow id to execute a real workflow through KeeperHub's REST API, use the Direct Execution API for a lightweight proof, or use the generated MCP prompt in Claude Code.

                The monitor records workflow or direct execution id, status, transaction hashes, explorer links, and notes so judges can see both the working transaction and the onboarding improvements. It targets the Best Onboarding UX Improvement bounty while also satisfying the main hackathon requirement that an agent executes onchain through KeeperHub.
                """.trim(),
                List.of(
                        "Generated KeeperHub MCP configuration for Claude Code and API-key based agents",
                        "Workflow blueprint for a safe Sepolia or testnet onchain write",
                        "Dry-run mode for builders without credentials",
                        "Live execution path using /api/workflows/{workflowId}/execute and execution wait polling",
                        "Direct Execution API proof path using /api/execute/transfer",
                        "Execution audit table with transaction hash and explorer URL capture",
                        "Submission pack generator for DoraHacks title, description, bounty statement, and demo notes"
                ),
                List.of(
                        "It directly improves the zero-to-first-transaction path for KeeperHub builders.",
                        "It treats transaction proof, logs, and error visibility as first-class UX.",
                        "It avoids storing KeeperHub API keys in local state; keys are read from environment variables.",
                        "It can be used as a starter template, tutorial companion, and demo monitoring console.",
                        "The onchain proof is a sponsored zero-value Ethereum Sepolia self-transfer, chosen to avoid real asset movement while still proving KeeperHub execution."
                ),
                settings.githubUrl(),
                settings.demoVideoUrl(),
                txUrl,
                "This project is submitted for the Best Onboarding UX Improvement bounty because it reduces the steps, uncertainty, and missing context between installing KeeperHub MCP and producing the first verifiable onchain transaction.",
                """
                Final checklist:
                - Public GitHub repository is available.
                - README includes setup, dry-run, live KeeperHub execution, Direct Execution proof, and safety notes.
                - Demo video shows MCP config, workflow generation, execution monitor, and transaction link.
                - DoraHacks submission includes GitHub link, demo video link, and KeeperHub transaction proof.
                - No private keys, wallet secrets, API keys, or auth tokens are committed.
                """.trim()
        );
    }

    private String firstNonBlank(String first, String second) {
        return first != null && !first.isBlank() ? first : second == null ? "" : second;
    }
}
