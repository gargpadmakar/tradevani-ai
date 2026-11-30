# TradeVani AI
Autonomous Voice-First Stock Trading and Financial Intelligence Platform

<p align="center">
  <img src="docs/screenshots/tradevani_showcase.png" alt="TradeVani AI App Showcase" width="100%">
</p>

---

## Overview

Capital market applications have traditionally been cluttered with dense charts, opaque financial jargon, and multi-layered menus built exclusively for seasoned traders. For millions of retail investors in India and worldwide, speaking about finance out loud in their native tongue comes naturally, yet traditional brokerages force them into silent, complex interfaces.

TradeVani AI re-engineers financial interaction from first principles: voice is the primary user interface.

Powered by Arya, an intelligent multilingual voice assistant, users can hold natural, real-time spoken conversations in Hindi, English, or conversational Hinglish. Arya delivers live data-grounded market quotes, monitors portfolio diversification, evaluates market sentiment, and executes risk-governed practice trades without navigating menus or decoding technical charts.

---

## Key Capabilities

### 1. Conversational Voice Engine (Arya)
- **Fluid Code-Switching**: Speaks and understands Hindi, English, and natural Hinglish. Language is inferred dynamically on every turn.
- **Low Latency & Interruption Handling**: Built on top of Agora's Conversational AI Engine with Sarvam AI's Indic speech models. Supports mid-sentence interruptions and pauses.

### 2. Live Market Intelligence
- **NSE / BSE & US Equities**: Real-time quotes, day price range, 52-week highs/lows, P/E valuations, analyst consensus, and company news.
- **Sector Performance**: Instant voice summaries across Indian sectors including IT, Banking, Auto, Energy/Renewables, Pharma, FMCG, Metals, and Real Estate.
- **IPO Radar**: Track open, upcoming, and recently listed Indian IPOs, subscription multiples, and retail lot allocation estimates.

### 3. Portfolio Health and Risk Advisor
- **Diagnostic Health Score (0–100)**: Evaluates single-stock concentration risk (flagging when >40% capital is in one company), cash buffer resilience, and asset distribution.
- **Actionable Spoken Guidance**: Direct spoken insights on rebalancing risk and managing practice allocations.

### 4. Real-Time Market Sentiment Gauge
- **Market Stance**: Evaluates benchmark index momentum (Nifty 50 and Sensex) alongside market breadth to report live market stance: Bullish, Bearish, or Neutral / Range-Bound.

### 5. Deterministic Risk-Guarded Paper Trading
- **Dual Practice Wallets**: Every user receives 10,00,000 INR and 10,000 USD in simulated practice capital.
- **Two-Stage Confirmation**: All voice orders require an explicit audible read-back and code-level verification before placement.
- **Biometric Security**: Optional biometric check for high-value order confirmations.

---

## System Architecture

```
+--------------------------------------------------------+
|             Android Client (Jetpack Compose)           |
|    - Animated Interactive Voice Orb                    |
|    - Real-Time Portfolio & Stock Charts (Material 3)   |
+--------------------------+-----------------------------+
                           | 
          REST API & WS    |    Agora RTC Audio Stream
          (Data & Cards)   |    (Sub-second Voice)
                           v
+--------------------------------------------------------+
|             Agora Conversational AI Engine             |
|    - Dynamic Turn-Taking & Endpointing                 |
|    - Speech-to-Text & Text-to-Speech (Sarvam AI)       |
+--------------------------+-----------------------------+
                           | 
                  OpenAI Chat Completion
                  (Tool-Calling Stream)
                           v
+--------------------------------------------------------+
|               TradeVani Gateway (FastAPI)              |
|  +------------------+  +----------------------------+  |
|  | Arya LLM Engine  |  | Deterministic Risk Engine  |  |
|  +--------+---------+  +-------------+--------------+  |
|           |                          |                 |
|           v                          v                 |
|  +------------------+  +----------------------------+  |
|  | Live Market Feed |  | Postgres Paper Ledger      |  |
|  | (NSE/BSE/Yahoo)  |  | (Wallets, Positions, P&L)  |  |
|  +------------------+  +----------------------------+  |
+--------------------------------------------------------+
```

---

## Sample Spoken Interactions

| Intent | Spoken Prompt | Arya's Spoken Response |
| :--- | :--- | :--- |
| Price & Movement | "Reliance ka bhav kya chal raha hai?" | "Reliance aaj 1,340 rupees par trade kar raha hai, din ke dauran 1.2 percent upar." |
| Market Mood | "Market sentiment kaisa hai aaj?" | "Market sentiment is Bullish today. Strong positive momentum across Nifty and Sensex with heavy buying in IT." |
| Portfolio Audit | "Mera portfolio health check karo" | "Your portfolio health score is 85/100, graded Excellent. You hold 4 well-diversified stocks with a 25% cash reserve." |
| Safe Order Flow | "Buy 10 shares of Tata Motors" | "Buying 10 shares of Tata Motors at market price, total about 7,800 rupees on paper wallet. Confirm to place?" |
| IPO Intelligence | "Kaunse IPOs open hain abhi?" | "Currently 2 mainboard IPOs are open on NSE. Both are oversubscribed in the retail segment." |

---

## Repository Structure

```text
tradevani-ai/
|-- android/                     # Native Android Application (Kotlin, Jetpack Compose)
|   |-- app/src/main/            # UI, Navigation, DI, Room DB
|   |   |-- java/com/gargpadmakar/tradevani/
|   |   |   |-- core/            # Design system, theme, formatters, audio
|   |   |   |-- data/            # Repositories, Room DB, RTC data sources
|   |   |   |-- domain/          # Use cases, state models, business rules
|   |   |   `-- ui/              # Voice Orb screen, portfolio, watchlist, IPOs
|   |   `-- res/                 # Vector drawables, Hindi & English strings
|   `-- build.gradle.kts         # Multi-architecture builds & dependencies
|
|-- backend/                     # High-Performance FastAPI Backend
|   |-- app/
|   |   |-- agora/               # Agora RTC channel & agent token generator
|   |   |-- llm/                 # Arya system prompt, agent tools & orchestrator
|   |   |-- market/              # NSE, BSE & US market data providers
|   |   |-- ledger.py            # Double-entry paper trading ledger
|   |   |-- portfolio.py         # Multi-currency position & P&L calculations
|   |   |-- risk.py              # Safety checks, order sizing limits
|   |   `-- main.py              # FastAPI application & WebSocket hubs
|   `-- tests/                   # Pytest test suites (tools, API, risk, speech)
|
|-- docs/                        # Architecture contracts & self-hosting guides
|-- docker-compose.yml           # Containerized production stack
`-- Caddyfile                    # Automatic TLS reverse proxy configuration
```

---

## Setup and Installation

### Prerequisites
- Android: Android Studio, JDK 17, Android Device or Emulator (API 26+).
- Backend: Python 3.10+, PostgreSQL 15+, Docker (optional).
- API Keys: Agora App ID & Certificate, Sarvam AI API Key, OpenAI API Key.

### Backend Setup

```bash
# Clone the repository
git clone https://github.com/gargpadmakar/tradevani-ai.git
cd tradevani-ai/backend

# Create virtual environment
python -m venv venv
source venv/bin/activate  # On Windows: .\venv\Scripts\activate

# Install dependencies
pip install -r requirements.txt

# Configure environment variables
cp .env.example .env
# Set AGORA_APP_ID, SARVAM_API_KEY, and OPENAI_API_KEY

# Start the FastAPI server
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

Alternatively, run with Docker Compose:
```bash
docker-compose up -d
```

### Android Setup

1. Open the `android/` directory in Android Studio.
2. In `android/gradle.properties`, set your backend URL:
   ```properties
   backendUrl=https://your-backend-domain.com
   backendUrlDebug=http://10.0.2.2:8000
   ```
3. Sync Gradle and run the application on your target device.

---

## Safety and Guardrail Architecture

TradeVani enforces strict financial and prompt-injection safeguards:
- **No Hallucinated Market Data**: The LLM is strictly prohibited from quoting stock prices or company fundamentals from parametric memory. Every company query deterministically calls live market instruments first.
- **Independent Execution Engine**: The trade confirmation step is validated outside LLM context. Confirmation requires a valid, unexpired server preview token.
- **Slippage and Drift Protection**: If live market prices drift beyond allowable tolerances between order preview and confirmation, the order is safely rejected.

---

## Author and Maintainer

Designed and maintained by:

Padmakar Garg  
GitHub: [@gargpadmakar](https://github.com/gargpadmakar)  
Email: techboostpg@gmail.com

---

## License

This project is licensed under the MIT License.
