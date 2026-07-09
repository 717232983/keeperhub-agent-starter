# KeeperHub Agent Starter + Execution Monitor

KeeperHub Agent Starter is a hackathon-ready onboarding kit for the KeeperHub Agents Onchain Hackathon. It helps a builder go from an empty setup to a verifiable KeeperHub onchain execution with a clean audit trail, MCP configuration, workflow prompt, demo checklist, and DoraHacks submission copy.

The project targets the **Best Onboarding UX Improvement** bounty while still supporting the main requirement: a working agent execution through KeeperHub with transaction proof.

## Why This Exists

KeeperHub already exposes the powerful pieces: MCP tools, workflow execution, execution status, logs, transaction hashes, and an agentic wallet path. The first-time builder experience can still feel scattered across setup, workflow design, execution, proof capture, and submission packaging.

This starter brings those steps into one focused workspace:

- generate MCP configuration for Claude Code or any HTTP MCP-capable agent
- draft a safe testnet workflow prompt
- run local dry-runs before credentials are available
- execute a KeeperHub workflow through the REST API once a `kh_` organization API key is configured
- capture a KeeperHub Direct Execution API proof when a lightweight testnet transaction is the safest path
- record workflow id, execution id, transaction hash, and explorer URL
- generate DoraHacks-ready submission text

## Official KeeperHub Surfaces Used

- MCP endpoint: `https://app.keeperhub.com/mcp`
- REST base URL: `https://app.keeperhub.com/api`
- Workflow execution: `POST /api/workflows/{workflowId}/execute`
- Execution wait receipt: `GET /api/workflows/executions/{executionId}/wait?timeoutMs=30000`
- Execution logs: `GET /api/workflows/executions/{executionId}/logs`
- Direct transfer proof: `POST /api/execute/transfer`
- Direct execution status: `GET /api/execute/{executionId}/status`
- API key type: organization-scoped `kh_` key

References:

- KeeperHub MCP Server docs: https://docs.keeperhub.com/ai-tools/mcp-server
- KeeperHub API docs: https://docs.keeperhub.com/api
- KeeperHub authentication docs: https://docs.keeperhub.com/api/authentication
- KeeperHub agentic wallet docs: https://docs.keeperhub.com/ai-tools/agentic-wallet

## Architecture

```text
frontend/  Vue + Vite dashboard
backend/   Spring Boot REST API and KeeperHub client
data/      local JSON state created at runtime
docs/      submission copy, demo script, final checklist
scripts/   local helper scripts
```

No database is used. Runtime state is stored in `data/state.json`, and the KeeperHub API key is never persisted. The backend reads it from `KEEPERHUB_API_KEY`.

## Run Locally

Backend:

```bash
cd backend
/Applications/开发/IntelliJ\ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

Open:

```text
http://127.0.0.1:5178
```

Or run both:

```bash
./scripts/start-dev.sh
```

## Dry-Run Flow

1. Open the dashboard.
2. Save any draft workflow id, GitHub URL, demo URL, and wallet address you have.
3. Click `Dry Run`.
4. Confirm the execution audit table records a dry-run.
5. Copy the generated MCP command, MCP JSON, and workflow prompt.

## Live KeeperHub Flow

You need a KeeperHub organization API key with the `kh_` prefix.

```bash
export KEEPERHUB_API_KEY=kh_your_key
export KEEPERHUB_API_BASE_URL=https://app.keeperhub.com/api
```

Then restart the backend and save your real `workflowId` in the dashboard.

Live run path:

1. Use KeeperHub MCP or the dashboard prompt to create a safe testnet workflow.
2. Copy the workflow id into this dashboard.
3. Click `Live Run`.
4. The backend calls `POST /api/workflows/{workflowId}/execute`.
5. The backend waits on `GET /api/workflows/executions/{executionId}/wait?timeoutMs=30000`.
6. Copy or verify the returned transaction explorer URL.

If the transaction URL is not returned automatically, use `Add link` in the execution audit table and paste the explorer URL from KeeperHub logs.

## KeeperHub Proof For This Submission

The submitted onchain proof uses KeeperHub Direct Execution API for a zero-value Ethereum Sepolia self-transfer. This keeps the proof safe while still producing a public transaction hash.

- Execution ID: `44yum4wea8ezdpxyre7m0`
- Transaction: `https://sepolia.etherscan.io/tx/0x4d265e7475c83adb30ccc46ea0949112750d4b6065ed6e8847ebefcf65aee059`
- Details: `docs/keeperhub-proof.md`

## Demo Video

- GitHub viewer: `https://github.com/717232983/keeperhub-agent-starter/blob/main/docs/keeperhub-demo.mp4`
- Direct MP4: `https://raw.githubusercontent.com/717232983/keeperhub-agent-starter/main/docs/keeperhub-demo.mp4`

## MCP Setup

Claude Code:

```bash
claude mcp add --transport http keeperhub https://app.keeperhub.com/mcp
```

HTTP MCP configuration with API key:

```json
{
  "mcpServers": {
    "keeperhub": {
      "type": "http",
      "url": "https://app.keeperhub.com/mcp",
      "headers": {
        "Authorization": "Bearer ${KEEPERHUB_API_KEY}"
      }
    }
  }
}
```

## Suggested Agent Prompt

```text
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
```

## Safety Notes

- Do not commit `KEEPERHUB_API_KEY`.
- Use `.env.example` as the shape of local environment variables, not as a place for real secrets.
- Do not commit wallet files, private keys, seed phrases, browser cookies, or OAuth tokens.
- Use Sepolia or another testnet for the demo whenever possible.
- Keep production value at zero or the smallest safe amount.
- If a wallet approval or transaction signature appears, the user must review and approve it manually.

## Final Submission

The copy-ready DoraHacks material lives in `docs/dorahacks-submission.md`.
The account-owner handoff steps live in `docs/manual-handoff.md`.
The final pre-submit checklist lives in `docs/final-submit-checklist.md`.

## Tests

Backend:

```bash
cd backend
/Applications/开发/IntelliJ\ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn test
```

Frontend:

```bash
cd frontend
npm run build
```

The backend test suite covers clearable form persistence: existing values can be cleared and remain blank after reload.
