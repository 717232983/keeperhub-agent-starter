<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  Activity,
  Check,
  Clipboard,
  Code2,
  ExternalLink,
  FileText,
  Gauge,
  KeyRound,
  Play,
  RefreshCw,
  Save,
  ShieldCheck,
  Terminal,
  Wallet
} from 'lucide-vue-next'

const tabs = [
  { key: 'plan', label: 'Plan', icon: Gauge },
  { key: 'execute', label: 'Execute', icon: Play },
  { key: 'submit', label: 'Submit', icon: FileText }
]

const activeTab = ref('plan')
const loading = ref(false)
const notice = ref('')
const error = ref('')
const hackathon = ref(null)
const settings = ref(null)
const blueprint = ref(null)
const runs = ref([])
const submission = ref(null)
const selectedRunId = ref('')

const api = async (url, options = {}) => {
  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  })
  const body = await response.json().catch(() => ({}))
  if (!response.ok) {
    throw new Error(body.message || `Request failed: ${response.status}`)
  }
  return body
}

const loadAll = async () => {
  loading.value = true
  error.value = ''
  try {
    const [hackathonData, settingsData, blueprintData, runsData, submissionData] = await Promise.all([
      api('/api/hackathon'),
      api('/api/settings'),
      api('/api/blueprint'),
      api('/api/runs'),
      api('/api/submission')
    ])
    hackathon.value = hackathonData
    settings.value = settingsData
    blueprint.value = blueprintData
    runs.value = runsData
    submission.value = submissionData
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

const saveSettings = async () => {
  error.value = ''
  notice.value = ''
  try {
    settings.value = await api('/api/settings', {
      method: 'PUT',
      body: JSON.stringify(settings.value)
    })
    await refreshGenerated()
    notice.value = 'Saved'
  } catch (err) {
    error.value = err.message
  }
}

const refreshGenerated = async () => {
  const [blueprintData, submissionData] = await Promise.all([
    api('/api/blueprint'),
    api('/api/submission')
  ])
  blueprint.value = blueprintData
  submission.value = submissionData
}

const dryRun = async () => {
  await run('/api/runs/dry-run')
}

const liveRun = async () => {
  await run('/api/runs/live')
}

const run = async (url) => {
  error.value = ''
  notice.value = ''
  try {
    const payload = {
      workflowId: settings.value?.workflowId || '',
      input: {
        recipient: settings.value?.walletAddress || '',
        memo: 'KeeperHub Agents Onchain hackathon onboarding demo'
      }
    }
    await api(url, { method: 'POST', body: JSON.stringify(payload) })
    runs.value = await api('/api/runs')
    await refreshGenerated()
    notice.value = 'Run recorded'
  } catch (err) {
    error.value = err.message
  }
}

const annotateRun = async (run) => {
  const nextUrl = window.prompt('Transaction URL', run.transactionUrl || settings.value?.transactionUrl || '')
  if (nextUrl === null) return
  try {
    await api(`/api/runs/${run.id}/transaction`, {
      method: 'PATCH',
      body: JSON.stringify({ transactionUrl: nextUrl })
    })
    runs.value = await api('/api/runs')
    await refreshGenerated()
  } catch (err) {
    error.value = err.message
  }
}

const copy = async (text) => {
  await navigator.clipboard.writeText(text || '')
  notice.value = 'Copied'
}

const daysLeft = computed(() => {
  if (!hackathon.value?.deadlineAt) return '-'
  const ms = new Date(hackathon.value.deadlineAt).getTime() - Date.now()
  return Math.max(0, Math.ceil(ms / 86400000))
})

const readiness = computed(() => {
  if (!settings.value) return []
  return [
    { label: 'KeeperHub API key', done: settings.value.apiKeyPresent },
    { label: 'Workflow id', done: Boolean(settings.value.workflowId) },
    { label: 'GitHub URL', done: Boolean(settings.value.githubUrl) },
    { label: 'Demo video URL', done: Boolean(settings.value.demoVideoUrl) },
    { label: 'Transaction proof', done: Boolean(settings.value.transactionUrl || runs.value.some((run) => run.transactionUrl)) }
  ]
})

const latestTx = computed(() => {
  return settings.value?.transactionUrl || runs.value.find((run) => run.transactionUrl)?.transactionUrl || ''
})

const selectedRun = computed(() => {
  return runs.value.find((run) => run.id === selectedRunId.value) || null
})

const selectedTransaction = computed(() => selectedRun.value?.transactionHashes?.[0] || null)

const inspectRun = (run) => {
  selectedRunId.value = run.id
}

onMounted(loadAll)
</script>

<template>
  <div class="app-shell">
    <header class="topbar">
      <div>
        <p class="eyebrow">KeeperHub Agents Onchain</p>
        <h1>Agent Starter + Execution Monitor</h1>
      </div>
      <div class="topbar-actions">
        <span class="status-pill" :class="{ good: settings?.apiKeyPresent }">
          <KeyRound :size="16" />
          {{ settings?.apiKeyPresent ? 'API key loaded' : 'API key missing' }}
        </span>
        <button class="icon-button" title="Refresh" @click="loadAll">
          <RefreshCw :size="18" />
        </button>
      </div>
    </header>

    <main class="dashboard-grid">
      <aside class="side-panel">
        <div class="metric-row">
          <div>
            <span class="metric-label">Prize</span>
            <strong>{{ hackathon?.prize || '-' }}</strong>
          </div>
          <ShieldCheck :size="22" />
        </div>
        <div class="metric-row">
          <div>
            <span class="metric-label">Deadline</span>
            <strong>{{ daysLeft }} days</strong>
          </div>
          <Activity :size="22" />
        </div>
        <div class="checklist">
          <div v-for="item in readiness" :key="item.label" class="check-item" :class="{ done: item.done }">
            <span><Check :size="14" /></span>
            <p>{{ item.label }}</p>
          </div>
        </div>
      </aside>

      <section class="workspace">
        <nav class="tabs" aria-label="Workspace tabs">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            :class="{ active: activeTab === tab.key }"
            :data-testid="`tab-${tab.key}`"
            @click="activeTab = tab.key"
          >
            <component :is="tab.icon" :size="16" />
            {{ tab.label }}
          </button>
        </nav>

        <div v-if="notice" class="notice">{{ notice }}</div>
        <div v-if="error" class="error">{{ error }}</div>
        <div v-if="loading" class="notice">Loading</div>

        <div v-if="activeTab === 'plan'" class="content-grid">
          <form v-if="settings" class="panel" @submit.prevent="saveSettings">
            <div class="panel-title">
              <Wallet :size="18" />
              <h2>Configuration</h2>
            </div>
            <label>
              KeeperHub API base
              <input v-model="settings.apiBaseUrl" data-testid="field-api-base-url" autocomplete="off" />
            </label>
            <label>
              MCP URL
              <input v-model="settings.mcpUrl" data-testid="field-mcp-url" autocomplete="off" />
            </label>
            <label>
              Workflow ID
              <input v-model="settings.workflowId" data-testid="field-workflow-id" placeholder="wf_..." autocomplete="off" />
            </label>
            <label>
              Wallet / recipient address
              <input v-model="settings.walletAddress" data-testid="field-wallet-address" placeholder="0x..." autocomplete="off" />
            </label>
            <label>
              GitHub URL
              <input v-model="settings.githubUrl" data-testid="field-github-url" placeholder="https://github.com/..." autocomplete="off" />
            </label>
            <label>
              Demo video URL
              <input v-model="settings.demoVideoUrl" data-testid="field-demo-video-url" placeholder="https://youtu.be/..." autocomplete="off" />
            </label>
            <label>
              Transaction proof URL
              <input v-model="settings.transactionUrl" data-testid="field-transaction-url" placeholder="https://sepolia.etherscan.io/tx/..." autocomplete="off" />
            </label>
            <button class="primary" type="submit" data-testid="button-save-settings">
              <Save :size="16" />
              Save
            </button>
          </form>

          <div class="panel">
            <div class="panel-title">
              <Terminal :size="18" />
              <h2>MCP Setup</h2>
            </div>
            <div class="code-block">
              <button title="Copy command" @click="copy(blueprint?.mcpConfig?.claudeCommand)">
                <Clipboard :size="15" />
              </button>
              <pre>{{ blueprint?.mcpConfig?.claudeCommand }}</pre>
            </div>
            <div class="code-block tall">
              <button title="Copy JSON" @click="copy(blueprint?.mcpConfig?.codexJson)">
                <Clipboard :size="15" />
              </button>
              <pre>{{ blueprint?.mcpConfig?.codexJson }}</pre>
            </div>
          </div>

          <div class="panel wide">
            <div class="panel-title">
              <Code2 :size="18" />
              <h2>Workflow Blueprint</h2>
            </div>
            <div class="split">
              <div>
                <h3>{{ blueprint?.name }}</h3>
                <ol>
                  <li v-for="step in blueprint?.steps" :key="step">{{ step }}</li>
                </ol>
              </div>
              <div class="code-block tall">
                <button title="Copy prompt" @click="copy(blueprint?.aiGeneratePrompt)">
                  <Clipboard :size="15" />
                </button>
                <pre>{{ blueprint?.aiGeneratePrompt }}</pre>
              </div>
            </div>
          </div>
        </div>

        <div v-if="activeTab === 'execute'" class="panel">
          <div class="panel-title">
            <Play :size="18" />
            <h2>Execution Audit</h2>
          </div>
          <div class="button-row">
            <button class="secondary" data-testid="button-dry-run" @click="dryRun">
              <Gauge :size="16" />
              Dry Run
            </button>
            <button class="primary" data-testid="button-live-run" :disabled="!settings?.apiKeyPresent || !settings?.workflowId" @click="liveRun">
              <Play :size="16" />
              Live Run
            </button>
            <a v-if="latestTx" class="link-button" :href="latestTx" target="_blank" rel="noreferrer">
              <ExternalLink :size="16" />
              Transaction
            </a>
          </div>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mode</th>
                  <th>Status</th>
                  <th>Workflow</th>
                  <th>Execution</th>
                  <th>Transaction</th>
                  <th>Updated</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="run in runs" :key="run.id">
                  <td>{{ run.mode }}</td>
                  <td><span class="status-mini" :class="run.status">{{ run.status }}</span></td>
                  <td>{{ run.workflowId || '-' }}</td>
                  <td>{{ run.executionId || '-' }}</td>
                  <td>
                    <div class="table-actions">
                      <button
                        v-if="run.transactionHashes?.length || run.transactionUrl"
                        class="text-button"
                        :data-testid="`button-inspect-${run.id}`"
                        @click="inspectRun(run)"
                      >
                        Inspect proof
                      </button>
                      <button class="text-button muted" @click="annotateRun(run)">
                        {{ run.transactionUrl ? 'Edit link' : 'Add link' }}
                      </button>
                    </div>
                  </td>
                  <td>{{ new Date(run.updatedAt).toLocaleString() }}</td>
                </tr>
                <tr v-if="runs.length === 0">
                  <td colspan="6">No runs yet</td>
                </tr>
              </tbody>
            </table>
          </div>
          <section v-if="selectedRun" class="proof-details" data-testid="proof-details">
            <div class="proof-heading">
              <div>
                <span class="proof-kicker">Public testnet proof</span>
                <h3>KeeperHub execution verified</h3>
              </div>
              <span class="status-mini success">{{ selectedRun.status }}</span>
            </div>
            <div class="proof-grid">
              <div>
                <span>Network</span>
                <strong>Ethereum Sepolia</strong>
              </div>
              <div>
                <span>Chain ID</span>
                <strong>{{ selectedTransaction?.chainId || '11155111' }}</strong>
              </div>
              <div>
                <span>Execution ID</span>
                <strong class="mono-value">{{ selectedRun.executionId }}</strong>
              </div>
              <div class="wide-value">
                <span>Transaction hash</span>
                <strong class="mono-value">{{ selectedTransaction?.hash || 'Available from explorer link' }}</strong>
              </div>
            </div>
            <div class="proof-footer">
              <p>Sponsored zero-value self-transfer. No mainnet assets moved.</p>
              <a v-if="selectedRun.transactionUrl" class="link-button" :href="selectedRun.transactionUrl" target="_blank" rel="noreferrer">
                <ExternalLink :size="16" />
                Open explorer
              </a>
            </div>
          </section>
        </div>

        <div v-if="activeTab === 'submit'" class="content-grid">
          <div class="panel wide">
            <div class="panel-title">
              <FileText :size="18" />
              <h2>DoraHacks Copy</h2>
            </div>
            <div class="submission-grid">
              <label>
                Project title
                <textarea readonly :value="submission?.projectTitle" />
              </label>
              <label>
                Tagline
                <textarea readonly :value="submission?.tagline" />
              </label>
              <label class="full">
                Long description
                <textarea class="large" readonly :value="submission?.longDescription" />
              </label>
              <label class="full">
                Bounty statement
                <textarea readonly :value="submission?.bountyStatement" />
              </label>
              <label class="full">
                Final checklist
                <textarea readonly :value="submission?.readmeChecklist" />
              </label>
            </div>
            <div class="button-row">
              <button class="secondary" @click="copy(JSON.stringify(submission, null, 2))">
                <Clipboard :size="16" />
                Copy Pack
              </button>
              <a class="link-button" href="https://dorahacks.io/hackathon/agents-onchain/detail" target="_blank" rel="noreferrer">
                <ExternalLink :size="16" />
                DoraHacks
              </a>
            </div>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>
