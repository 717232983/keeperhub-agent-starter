package com.wencheng.keeperhubstarter.core;

import com.wencheng.keeperhubstarter.model.KeeperHubSettings;
import com.wencheng.keeperhubstarter.model.McpConfig;
import com.wencheng.keeperhubstarter.model.WorkflowBlueprint;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class WorkflowBlueprintService {

    public WorkflowBlueprint build(KeeperHubSettings settings) {
        String workflowGoal = "Create a manual KeeperHub workflow that performs one safe testnet onchain write, waits for completion, and exposes execution logs and transaction hashes for a new builder.";
        Map<String, Object> draft = Map.of(
                "name", "Zero-to-First KeeperHub Agent Execution",
                "description", "A hackathon starter workflow for proving that an AI agent can execute and audit an onchain action via KeeperHub.",
                "enabled", false,
                "notes", List.of(
                        "Use list_action_schemas first in MCP to choose the exact Web3 action type available in your org.",
                        "Prefer Sepolia for the demo so the transaction is visible without real funds.",
                        "Keep amount at zero or the smallest testnet-safe value supported by the selected action."
                ),
                "nodes", List.of(
                        Map.of("id", "manual-trigger", "type", "trigger.manual", "label", "Manual demo trigger"),
                        Map.of("id", "preflight", "type", "system.http_or_template", "label", "Validate recipient and amount"),
                        Map.of("id", "onchain-write", "type", "web3.transaction", "label", "Execute safe onchain write"),
                        Map.of("id", "audit", "type", "system.template", "label", "Return transaction hash and run metadata")
                ),
                "edges", List.of(
                        Map.of("from", "manual-trigger", "to", "preflight"),
                        Map.of("from", "preflight", "to", "onchain-write"),
                        Map.of("from", "onchain-write", "to", "audit")
                )
        );
        String prompt = """
                You are using the KeeperHub MCP server. Build a hackathon demo workflow named "Zero-to-First KeeperHub Agent Execution".

                Requirements:
                1. Use list_action_schemas first and pick the safest available Web3 write action for Sepolia or another testnet available in this org.
                2. Create a manual-trigger workflow that performs one real onchain write with minimal or zero economic value.
                3. Add a clear audit step that returns execution id, status, transaction hash, chain id, and any error.
                4. Keep the workflow disabled until I explicitly approve enabling it.
                5. After creation, execute it once, wait for receipt, and return the transaction hash plus explorer URL.

                Inputs:
                - recipient: use my own wallet or a test recipient I provide.
                - memo: "KeeperHub Agents Onchain hackathon onboarding demo".

                Output:
                - workflow id
                - execution id
                - transaction hash
                - explorer URL
                - any setup issues a new builder should know about
                """;
        McpConfig config = new McpConfig(
                "claude mcp add --transport http keeperhub " + settings.mcpUrl(),
                """
                {
                  "mcpServers": {
                    "keeperhub": {
                      "type": "http",
                      "url": "%s",
                      "headers": {
                        "Authorization": "Bearer ${KEEPERHUB_API_KEY}"
                      }
                    }
                  }
                }
                """.formatted(settings.mcpUrl()).trim(),
                prompt.trim()
        );
        return new WorkflowBlueprint(
                "Zero-to-First KeeperHub Agent Execution",
                workflowGoal,
                List.of(
                        "Create or connect a KeeperHub org API key with the kh_ prefix.",
                        "Install the MCP server in Claude Code or another MCP-capable agent.",
                        "Generate a safe Sepolia workflow with KeeperHub's action schemas.",
                        "Execute the workflow once and copy the transaction link into this monitor.",
                        "Submit GitHub, demo video, and transaction proof on DoraHacks."
                ),
                draft,
                prompt.trim(),
                config
        );
    }
}
