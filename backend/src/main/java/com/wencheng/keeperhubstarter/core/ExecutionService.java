package com.wencheng.keeperhubstarter.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.wencheng.keeperhubstarter.model.ExecutionRun;
import com.wencheng.keeperhubstarter.model.RunRequest;
import com.wencheng.keeperhubstarter.model.TransactionHash;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ExecutionService {
    private final AppStateService stateService;
    private final KeeperHubClient keeperHubClient;

    public ExecutionService(AppStateService stateService, KeeperHubClient keeperHubClient) {
        this.stateService = stateService;
        this.keeperHubClient = keeperHubClient;
    }

    public List<ExecutionRun> list() {
        return stateService.runs();
    }

    public ExecutionRun dryRun(RunRequest request) {
        OffsetDateTime now = OffsetDateTime.now();
        ExecutionRun run = new ExecutionRun(
                "run_" + UUID.randomUUID(),
                "DRY_RUN",
                "success",
                request.workflowId(),
                "dry_" + UUID.randomUUID(),
                List.of(),
                "",
                "Dry-run created. Configure KEEPERHUB_API_KEY and a real workflow id for live execution.",
                now,
                now
        );
        return stateService.appendRun(run);
    }

    public ExecutionRun liveRun(RunRequest request) {
        OffsetDateTime startedAt = OffsetDateTime.now();
        String localId = "run_" + UUID.randomUUID();
        try {
            String apiBaseUrl = stateService.settings().apiBaseUrl();
            JsonNode execute = keeperHubClient.executeWorkflow(apiBaseUrl, request.workflowId(), request.input());
            String executionId = textAt(execute, "executionId", "id");
            String initialStatus = textAt(execute, "status");
            JsonNode receipt = executionId.isBlank()
                    ? execute
                    : keeperHubClient.waitForExecution(apiBaseUrl, executionId, 30000);
            String status = textAt(receipt, "status");
            if (status.isBlank()) {
                status = initialStatus.isBlank() ? "submitted" : initialStatus;
            }
            List<TransactionHash> hashes = transactionHashes(receipt);
            String txUrl = hashes.isEmpty() ? "" : explorerUrl(hashes.getFirst());
            ExecutionRun run = new ExecutionRun(
                    localId,
                    "LIVE",
                    status,
                    request.workflowId(),
                    executionId,
                    hashes,
                    txUrl,
                    "KeeperHub workflow executed. Add the explorer URL to DoraHacks if the transaction is terminal.",
                    startedAt,
                    OffsetDateTime.now()
            );
            return stateService.appendRun(run);
        } catch (RuntimeException ex) {
            ExecutionRun run = new ExecutionRun(
                    localId,
                    "LIVE",
                    "error",
                    request.workflowId(),
                    "",
                    List.of(),
                    "",
                    ex.getMessage(),
                    startedAt,
                    OffsetDateTime.now()
            );
            return stateService.appendRun(run);
        }
    }

    public ExecutionRun annotate(String id, String transactionUrl) {
        ExecutionRun current = stateService.findRun(id);
        ExecutionRun next = new ExecutionRun(
                current.id(),
                current.mode(),
                current.status(),
                current.workflowId(),
                current.executionId(),
                current.transactionHashes(),
                transactionUrl == null ? "" : transactionUrl.trim(),
                current.message(),
                current.createdAt(),
                OffsetDateTime.now()
        );
        return stateService.replaceRun(next);
    }

    private List<TransactionHash> transactionHashes(JsonNode node) {
        JsonNode hashesNode = node.path("transactionHashes");
        List<TransactionHash> hashes = new ArrayList<>();
        if (!hashesNode.isArray()) {
            return hashes;
        }
        for (JsonNode item : hashesNode) {
            if (item.isTextual()) {
                hashes.add(new TransactionHash(item.asText(), "", "", null));
            } else {
                hashes.add(new TransactionHash(
                        item.path("hash").asText(""),
                        item.path("nodeId").asText(""),
                        item.path("chainId").asText(""),
                        item.hasNonNull("loopIndex") ? item.path("loopIndex").asInt() : null
                ));
            }
        }
        return hashes;
    }

    private String textAt(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.path(name);
            if (value.isTextual() && !value.asText().isBlank()) {
                return value.asText();
            }
        }
        return "";
    }

    private String explorerUrl(TransactionHash hash) {
        if (hash.hash() == null || hash.hash().isBlank()) {
            return "";
        }
        Map<String, String> explorers = Map.of(
                "1", "https://etherscan.io/tx/",
                "11155111", "https://sepolia.etherscan.io/tx/",
                "8453", "https://basescan.org/tx/",
                "84532", "https://sepolia.basescan.org/tx/",
                "137", "https://polygonscan.com/tx/",
                "42161", "https://arbiscan.io/tx/"
        );
        String base = explorers.getOrDefault(hash.chainId(), "https://etherscan.io/tx/");
        return base + hash.hash();
    }
}
