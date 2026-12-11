<script setup>
import { onMounted, ref } from 'vue'

// Collects only the information used by the transparent suitability rules.
const profile = ref({
  investmentAmount: 50000,
  riskTolerance: 'MEDIUM',
  investmentHorizonMonths: 36
})

// Holds API opportunities and the latest explainable assessment.
const opportunities = ref([])
const advice = ref(null)
const loading = ref(false)
const error = ref('')
const question = ref('')
const answers = ref([])
const assistantLoading = ref(false)

// Uses a same-origin API in Docker/Render or an optional Vite API URL locally.
const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/$/, '')

// Returns a useful message when the backend responds with an error.
async function getApiError(response, message) {
  if (response.status === 404) {
    return 'SmartInvest API was not found. Check that the backend is running on port 8085.'
  }

  if ((response.headers.get('content-type') || '').includes('application/json')) {
    const responseBody = await response.json()
    return responseBody.message || responseBody.error || message + ' (HTTP ' + response.status + ')'
  }

  return message + ' (HTTP ' + response.status + ')'
}

// Loads the opportunity catalog when the page starts.
onMounted(async () => {
  try {
    const response = await fetch(apiBaseUrl + '/opportunities')
    if (!response.ok) {
      error.value = await getApiError(response, 'Could not load opportunities')
      return
    }
    opportunities.value = await response.json()
  } catch (requestError) {
    error.value = requestError.message
  }
})

// Sends the investor profile to the server and renders the assessment.
async function assessInvestment() {
  loading.value = true
  error.value = ''
  try {
    const response = await fetch(apiBaseUrl + '/advice', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(profile.value)
    })
    if (!response.ok) {
      error.value = await getApiError(response, 'Could not assess this profile')
      return
    }
    advice.value = await response.json()
  } catch (requestError) {
    advice.value = null
    error.value = requestError.message
  } finally {
    loading.value = false
  }
}

// Sends a question to the server-side assistant, which uses only stored opportunity facts.
async function askAssistant() {
  const submittedQuestion = question.value.trim()
  if (!submittedQuestion || assistantLoading.value) return

  assistantLoading.value = true
  error.value = ''
  try {
    const response = await fetch(apiBaseUrl + '/assistant', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ question: submittedQuestion })
    })
    if (!response.ok) {
      error.value = await getApiError(response, 'Could not answer this question')
      return
    }
    const result = await response.json()
    answers.value.push({
      question: submittedQuestion,
      answer: result.answer,
      disclaimer: result.disclaimer
    })
    question.value = ''
  } catch (requestError) {
    error.value = requestError.message
  } finally {
    assistantLoading.value = false
  }
}

// Formats rupee amounts consistently in the UI.
function formatRupees(amount) {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0
  }).format(amount)
}
</script>

<template>
  <main class="page">
    <header class="topbar">
      <div class="brand">
        <div class="brand-mark">S</div>
        <strong>SmartInvest</strong>
      </div>
      <span class="status">Investment decision support</span>
    </header>

    <section class="page-heading">
      <h1>Find an investment that fits you</h1>
      <p>Enter your details to compare the opportunities in one place.</p>
    </section>

    <p v-if="error" class="error">{{ error }}</p>

    <form class="profile-form" @submit.prevent="assessInvestment">
      <h2>Your investment plan</h2>
      <div class="profile-fields">
        <label>
          Amount you're considering (INR)
          <input v-model.number="profile.investmentAmount" type="number" min="1" required />
          <small class="field-help">Only enter money you could afford to lose; this demo cannot verify your finances.</small>
        </label>

        <label>
          Time to invest
          <select v-model.number="profile.investmentHorizonMonths" required>
            <option :value="12">1 year</option>
            <option :value="24">2 years</option>
            <option :value="36">3 years</option>
            <option :value="60">5 years</option>
            <option :value="120">10 years</option>
          </select>
          <small class="field-help">Current opportunities have lock-ins from 2 to 5 years.</small>
        </label>

      </div>

      <div class="form-footer">
        <fieldset>
          <legend>Risk level you are comfortable with</legend>
          <label v-for="risk in ['LOW', 'MEDIUM', 'HIGH']" :key="risk">
            <input v-model="profile.riskTolerance" type="radio" :value="risk" />
            {{ risk.charAt(0) + risk.slice(1).toLowerCase() }}
          </label>
        </fieldset>
        <button type="submit" :disabled="loading">
          {{ loading ? 'Checking...' : 'Compare investments' }}
        </button>
      </div>
    </form>

    <section class="assistant-panel" aria-labelledby="assistant-title">
      <h2 id="assistant-title">Ask about these opportunities</h2>
      <p>Answers use only the listed facts. The assistant cannot tell you what to buy.</p>
      <form class="assistant-form" @submit.prevent="askAssistant">
        <label class="sr-only" for="investor-question">Your question</label>
        <input
          id="investor-question"
          v-model="question"
          type="text"
          maxlength="500"
          placeholder="For example: What happens if I want out?"
          required
        />
        <button type="submit" :disabled="assistantLoading">
          {{ assistantLoading ? 'Checking...' : 'Ask' }}
        </button>
      </form>
      <div v-if="answers.length" class="conversation" role="log" aria-live="polite">
        <article v-for="(item, index) in answers" :key="index" class="answer">
          <p><strong>You asked:</strong> {{ item.question }}</p>
          <p class="answer-text">{{ item.answer }}</p>
          <p class="answer-disclaimer">{{ item.disclaimer }}</p>
        </article>
      </div>
    </section>

    <section class="results">
      <div class="section-heading">
        <div>
          <h2>{{ advice ? 'Your results' : 'Available investments' }}</h2>
          <p>{{ advice ? 'Compare the fit and read the notes for each option.' : 'Here are the opportunities you can compare.' }}</p>
        </div>
      </div>

      <section v-if="advice" class="agent-summary">
        <strong>Summary</strong>
        <p>{{ advice.summary }}</p>
      </section>

      <section v-if="advice" class="assessment-grid">
        <article
          v-for="assessment in advice.assessments"
          :key="assessment.opportunity.id"
          class="opportunity-card"
        >
          <div class="card-heading">
            <div>
              <span class="opportunity-id">{{ assessment.opportunity.id }}</span>
              <h3>{{ assessment.opportunity.name }}</h3>
            </div>
            <span class="label" :class="assessment.label.toLowerCase().replace(' ', '-')">
              {{ assessment.label }}
            </span>
          </div>

          <div class="metrics">
            <div>
              <span>Unit price</span>
              <strong>{{ formatRupees(assessment.opportunity.unitPrice) }}</strong>
            </div>
            <div>
              <span>Estimated return</span>
              <strong>{{ assessment.opportunity.expectedReturnPercent }}%</strong>
            </div>
            <div>
              <span>Risk</span>
              <strong>{{ assessment.opportunity.risk }}</strong>
            </div>
            <div>
              <span>Lock-in</span>
              <strong>{{ assessment.opportunity.lockInMonths }} months</strong>
            </div>
            <div>
              <span>Units listed</span>
              <strong>{{ assessment.opportunity.unitsLeft }}</strong>
            </div>
          </div>

          <div class="fit-line">
            <span>Rule-based score</span>
            <div class="score-track">
              <div :style="{ width: assessment.score + '%' }"></div>
            </div>
            <strong>{{ assessment.score }}/100</strong>
          </div>
          <small class="score-help">Heuristic comparison only; not a probability.</small>

          <p class="units">
            Up to <strong>{{ assessment.unitsWithinBudget }}</strong> unit(s) within your budget
          </p>

          <div class="details">
            <div v-if="assessment.reasons.length">
              <h4>Why it may fit</h4>
              <ul>
                <li v-for="reason in assessment.reasons" :key="reason">{{ reason }}</li>
              </ul>
            </div>
            <div v-if="assessment.warnings.length">
              <h4>Please note</h4>
              <ul>
                <li v-for="warning in assessment.warnings" :key="warning">{{ warning }}</li>
              </ul>
            </div>
          </div>

          <p class="exit"><strong>Exit terms:</strong> {{ assessment.opportunity.exit }}</p>
        </article>
      </section>

      <section v-else class="assessment-grid">
        <article v-for="opportunity in opportunities" :key="opportunity.id" class="opportunity-card">
          <span class="opportunity-id">{{ opportunity.id }}</span>
          <h3>{{ opportunity.name }}</h3>
          <div class="metrics">
            <div>
              <span>Unit price</span>
              <strong>{{ formatRupees(opportunity.unitPrice) }}</strong>
            </div>
            <div>
              <span>Estimated return</span>
              <strong>{{ opportunity.expectedReturnPercent }}%</strong>
            </div>
            <div>
              <span>Risk</span>
              <strong>{{ opportunity.risk }}</strong>
            </div>
            <div>
              <span>Lock-in</span>
              <strong>{{ opportunity.lockInMonths }} months</strong>
            </div>
            <div>
              <span>Units listed</span>
              <strong>{{ opportunity.unitsLeft }}</strong>
            </div>
          </div>
          <p class="exit"><strong>Exit terms:</strong> {{ opportunity.exit }}</p>
        </article>
      </section>

      <section v-if="advice" class="questions">
        <h3>Before you decide</h3>
        <ul>
          <li v-for="question in advice.questionsToConsider" :key="question">{{ question }}</li>
        </ul>
        <p>{{ advice.disclaimer }}</p>
      </section>
    </section>
  </main>
</template>
