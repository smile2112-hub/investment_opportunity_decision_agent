# SmartInvest: Investor Decision Assistant

SmartInvest is a small decision-support demo built around the three fictional opportunities supplied for the selection task. It helps an investor compare stated prices, estimated returns, risks, lock-ins, availability, and exit terms. It does not execute trades, take custody of money, or replace a qualified financial adviser.

## Design and boundaries

- **What it knows:** only the opportunity records in PostgreSQL (seeded with the supplied sample data), plus the budget, risk tolerance, and investment horizon entered for a comparison.
- **What it does:** shows the catalog, checks whole-unit budget fit, compares risk tolerance and horizon against each opportunity, explains its rule-based score, and answers common factual questions from the stored terms.
- **How it works:** suitability labels and answers are deterministic server-side rules. There is no external model call. A generative model was intentionally omitted so every product claim can be traced to supplied data and the assistant cannot invent offering facts.
- **What it must never do:** promise returns or safety, make a personalized buy/sell decision, claim a budget match proves someone can afford a loss, or suggest bypassing lock-in or exit terms.
- **How to measure it:** test that all supplied records and exit terms are displayed accurately, every shorter-than-lock-in or over-risk option is marked `NOT MATCHED`, and blank/invalid requests are rejected. For a real pilot, track factual-answer accuracy, guardrail violations, task completion, and user-reported clarity; targets must be set and measured before claiming success.

The amount entered is treated only as the investor's stated budget. The app cannot verify income, expenses, reserves, or ability to withstand a loss, so it avoids collecting unused age and income data and reminds the user to enter only money they could afford to lose. Rule-based scores are heuristic comparisons, not probabilities or return forecasts.

## Stack

- Backend: Java 8, Spring Boot 2.7.18, Spring Data JPA
- Database: PostgreSQL; H2 for tests
- Frontend: Vue 3 with Vite
- AI approach: deterministic, explainable decision rules; no paid or external AI service is required

## What works, limitations, and next steps

**Works:** view all three opportunities; submit budget, risk tolerance, and time horizon; receive ranked assessments with reasons, warnings, exit terms, and a disclaimer; ask factual questions about risk, estimated returns, unit price, availability, lock-in, exit, or comparisons.

**Not implemented:** live offering verification, user accounts, suitability based on a full financial picture, regulatory/legal/tax analysis, real liquidity checks, natural-language model inference, or production monitoring. The assistant recognizes a small set of question topics and returns a safe prompt when it cannot answer from the supplied data.

**Next:** validate facts against official offering documents, add reviewed question coverage and evaluation cases, test usability with investors, and only then consider a model-backed interface with retrieval, citations, privacy controls, and an independently tested refusal policy.

## Run locally

Start PostgreSQL using Docker Compose:

```powershell
docker compose up -d database
```

Run the backend from `backend` (Maven must be installed; `mvnw.cmd` checks for Maven):

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/smartinvest"
$env:DB_USERNAME="smartinvest"
$env:DB_PASSWORD="smartinvest"
mvn spring-boot:run
```

The API uses `http://localhost:8085` by default and connects to the local Compose database. Override `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for another PostgreSQL instance; never commit production credentials.

Run the frontend from `frontend`:

```powershell
npm ci
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to port 8085; set `VITE_DEV_API_TARGET` if the backend uses another local port.

Run backend tests and build the frontend:

```powershell
cd backend
mvn test
cd ..\frontend
npm run build
```

Or run the full local stack with `docker compose up --build`.

## API

- `GET /api/opportunities` — list the sample opportunities.
- `POST /api/advice` — compare an investor profile.
- `POST /api/assistant` — answer a question using only the listed facts (maximum 500 characters).

Example advice request:

```json
{
  "investmentAmount": 50000,
  "riskTolerance": "MEDIUM",
  "investmentHorizonMonths": 36
}
```

Example assistant request:

```json
{
  "question": "What happens if I want out of OPP-101?"
}
```

## Safety rules

- Estimated returns are always described as uncertain and never guaranteed.
- Risk and horizon checks are hard gates for the `POTENTIAL FIT` label.
- A budget match is not treated as proof the user can afford a loss.
- The assistant reports supplied terms; it does not invent exits, recommend a purchase, or offer execution.
- Verify offering documents and seek independent licensed advice before investing.

## AI tool note

- AI tool used for this review and implementation: GitHub Copilot, for code review and coding assistance.
- One thing AI got wrong: it initially treated the README's optional model-provider settings as an implemented integration; code inspection showed no provider call, so the unsupported claim and settings were removed.
