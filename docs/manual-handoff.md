# Manual Handoff Steps

These steps are intentionally left for the account owner because they create external side effects, handle credentials, or require wallet approval.

## GitHub

1. Sign in to GitHub in Chrome.
2. Create a public repository named `keeperhub-agent-starter`.
3. Share the repository URL here so the local project can be committed and pushed with `/usr/bin/git`.

Suggested repository description:

```text
A zero-to-first-transaction onboarding kit for AI agents using KeeperHub MCP.
```

## KeeperHub

1. Sign in at `https://app.keeperhub.com`.
2. Create an organization API key from Settings > API Keys > Organisation.
3. Do not paste the key into chat. Export it locally before starting the backend:

```bash
export KEEPERHUB_API_KEY=kh_your_organization_key
```

4. Use the dashboard prompt or Claude Code MCP to create a safe Sepolia or testnet workflow, or use KeeperHub Direct Execution API for a minimal proof transaction.
5. If using a workflow, copy the workflow id into the dashboard and run `Live Run`.
6. If using Direct Execution, record the execution id and transaction explorer URL in the dashboard.
7. Review any wallet/signature approval yourself.

## DoraHacks

1. Use the committed demo video URL: `https://github.com/717232983/keeperhub-agent-starter/blob/main/docs/keeperhub-demo.mp4`. If DoraHacks rejects GitHub-hosted video, upload `docs/keeperhub-demo.mp4` to an unlisted public video host and use that URL.
2. Open `https://dorahacks.io/hackathon/agents-onchain/detail`.
3. Fill GitHub URL, demo video URL, transaction proof URL, and the copy from `docs/dorahacks-submission.md`.
4. Select `Best Onboarding UX Improvement` as the bounty target.
5. Review everything and click the final submit button yourself.
