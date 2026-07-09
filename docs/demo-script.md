# Demo Video Script

Target length: 3 to 5 minutes.

## Scene 1: Project Context

Show the dashboard and state:

```text
This is KeeperHub Agent Starter + Execution Monitor, a zero-to-first-transaction onboarding kit for AI agents using KeeperHub MCP.
```

Show the left checklist: API key, workflow id, GitHub URL, demo video URL, transaction proof.

## Scene 2: MCP Setup

Open the Plan tab.

Show:

- Claude MCP command
- HTTP MCP JSON with `https://app.keeperhub.com/mcp`
- Agent prompt

Voiceover:

```text
The builder gets a ready-to-copy MCP setup and a workflow prompt that asks the agent to call list_action_schemas first, choose a safe testnet write action, and return execution proof.
```

## Scene 3: Dry Run

Open the Execute tab and click `Dry Run`.

Voiceover:

```text
Dry-run mode lets builders validate the local monitor and submission pack before they have KeeperHub credentials.
```

Show the new audit row.

## Scene 4: Live KeeperHub Execution

Before recording this scene, export a real org API key and restart the backend:

```bash
export KEEPERHUB_API_KEY=kh_your_key
```

Create a safe testnet KeeperHub workflow by using the generated MCP prompt in Claude Code or KeeperHub dashboard.

Copy the workflow id into the dashboard, then click `Live Run`.

Show:

- workflow id
- execution id
- status
- transaction hash or explorer URL

Voiceover:

```text
The live path calls KeeperHub's workflow execute endpoint, waits for the execution receipt, and captures the transaction proof for DoraHacks.
```

## Scene 5: Submission Pack

Open the Submit tab.

Show:

- project title
- long description
- bounty statement
- checklist

Voiceover:

```text
The final tab produces copy-ready submission material so the builder can submit GitHub, demo video, and transaction proof without losing context.
```

## Final Shot

Open the transaction explorer URL and the GitHub README.

Voiceover:

```text
This project improves KeeperHub onboarding by turning scattered setup, execution, proof, and submission steps into one repeatable flow.
```
