# DoraHacks Submission Draft

## Project Title

KeeperHub Agent Starter + Execution Monitor

## Tagline

A zero-to-first-transaction kit for AI agents using KeeperHub MCP.

## Short Description

KeeperHub Agent Starter helps a new builder connect an AI agent to KeeperHub, generate a safe workflow, execute it once, and preserve the transaction proof, status, logs, and submission-ready materials in one place.

## Long Description

KeeperHub Agent Starter + Execution Monitor is a developer onboarding kit for the KeeperHub Agents Onchain Hackathon.

The project focuses on the hard first mile: getting from an empty setup to a verifiable onchain execution through KeeperHub. It provides a Spring Boot API, a Vue dashboard, MCP configuration output, a workflow blueprint, execution tracking, and DoraHacks-ready submission copy. Builders can start in dry-run mode, then add a KeeperHub organization API key and workflow id to execute a real workflow through KeeperHub's REST API, use the Direct Execution API for a lightweight proof, or use the generated MCP prompt in Claude Code.

The monitor records workflow or direct execution id, status, transaction hashes, explorer links, and notes so judges can see both the working transaction and the onboarding improvements. It targets the Best Onboarding UX Improvement bounty while also satisfying the main hackathon requirement that an agent executes onchain through KeeperHub.

## Features

- Generated KeeperHub MCP configuration for Claude Code and API-key based agents
- Workflow blueprint for a safe Sepolia or testnet onchain write
- Dry-run mode for builders without credentials
- Live execution path using `/api/workflows/{workflowId}/execute` and execution wait polling
- Direct Execution API proof path using `/api/execute/transfer`
- Execution audit table with transaction hash and explorer URL capture
- Submission pack generator for DoraHacks title, description, bounty statement, and demo notes

## Bounty Statement

This project is submitted for the Best Onboarding UX Improvement bounty because it reduces the steps, uncertainty, and missing context between installing KeeperHub MCP and producing the first verifiable onchain transaction.

## Links To Fill Before Submit

- GitHub: `https://github.com/717232983/keeperhub-agent-starter`
- Demo video: `https://github.com/717232983/keeperhub-agent-starter/blob/main/docs/keeperhub-demo.mp4`
- Direct MP4: `https://raw.githubusercontent.com/717232983/keeperhub-agent-starter/main/docs/keeperhub-demo.mp4`
- KeeperHub transaction proof: `https://sepolia.etherscan.io/tx/0x4d265e7475c83adb30ccc46ea0949112750d4b6065ed6e8847ebefcf65aee059`
- KeeperHub execution id: `44yum4wea8ezdpxyre7m0`

## Judging Notes

- It directly improves the zero-to-first-transaction path for KeeperHub builders.
- It treats transaction proof, logs, and error visibility as first-class UX.
- It avoids storing KeeperHub API keys in local state; keys are read from environment variables.
- It can be used as a starter template, tutorial companion, and demo monitoring console.
- The onchain proof is a sponsored zero-value Ethereum Sepolia self-transfer, chosen to avoid real asset movement while still proving KeeperHub execution.
