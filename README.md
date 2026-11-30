# 📈 TradeVani AI
### *Next-Generation Autonomous Voice AI for Capital Markets & Intelligent Wealth Management*

[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20FastAPI-blue?style=for-the-badge)](https://github.com/gargpadmakar/tradevani-ai)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Python](https://img.shields.io/badge/Python-FastAPI%20%7C%20Async-3776AB?style=for-the-badge&logo=python)](https://fastapi.tiangolo.com/)
[![Agora](https://img.shields.io/badge/Agora-Conversational%20AI-099DFD?style=for-the-badge)](https://www.agora.io/)
[![Sarvam](https://img.shields.io/badge/Sarvam-Indic%20Voice%20AI-FF6F00?style=for-the-badge)](https://www.sarvam.ai/)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](LICENSE)

---

## 💡 Overview

Capital market applications have traditionally been cluttered with dense charts, opaque financial jargon, and multi-layered menus built exclusively for seasoned traders. For millions of retail investors in India and worldwide, speaking about finance out loud in their native tongue comes naturally, yet traditional brokerages force them into silent, complex interfaces.

**TradeVani AI** re-engineers financial interaction from first principles: **Voice is the primary user interface**. 

Powered by **Arya**, an intelligent multilingual voice assistant, users can hold natural, real-time spoken conversations in **Hindi, English, or conversational Hinglish**. Arya delivers live data-grounded market quotes, monitors portfolio diversification, evaluates market sentiment, and executes risk-governed practice trades—all without navigating a single menu.

---

## ✨ Key Features & Capabilities

### 🎙️ 1. Human-Like Conversational Intelligence (Arya)
- **Fluid Code-Switching**: Speaks and understands Hindi, English, and natural Hinglish. Language is inferred dynamically on every utterance—switch mid-sentence and Arya responds smoothly.
- **Ultra-Low Latency & Interruption Handling**: Built on top of Agora's Conversational AI Engine with Sarvam AI's Indic speech models. Interrupt Arya mid-sentence with *"रुको"* or *"wait"*, and resume anytime.

### 📊 2. Live Capital Market Telemetry
- **NSE / BSE & US Equities**: Real-time quotes, day price range, 52-week highs/lows, P/E valuations, analyst consensus, and company news.
- **Sector Heatmaps**: Instant voice summaries across Indian sectors including IT, Banking, Auto, Energy/Renewables, Pharma, FMCG, Metals, and Realty.
- **Live IPO Radar**: Track open, upcoming, and recently listed Indian IPOs, subscription multiples, and retail lot allocation estimates.

### 🧠 3. AI Portfolio Health & Diversification Advisor
- **Diagnostic Health Score (0–100)**: Evaluates single-stock concentration risk (e.g., flagging when >40% capital is in one company), cash buffer resilience, and asset distribution.
- **Spoken Actionable Guidance**: Ask *"Mera portfolio health kaisa hai?"* to receive concise spoken insights on balancing risk.

### 🧭 4. Live Market Sentiment Gauge
- **Real-Time Market Mood**: Evaluates benchmark index momentum (Nifty 50 & Sensex) alongside market breadth to declare live market stance: **Bullish**, **Bearish**, or **Neutral / Range-Bound**.

### 🛡️ 5. Zero-Hallucination Risk-Guarded Paper Trading
- **Dual Practice Wallets**: Every user starts with **₹10,00,000 INR** and **$10,000 USD** in simulated capital to test trading hypotheses risk-free.
- **Two-Stage Deterministic Confirmation**: All voice orders require an explicit, audible read-back and a code-level verification stage before placement. Prompt injection attempts or acoustic misinterpretations cannot execute an unintended trade.
- **Biometric Security**: Configurable biometric verification triggers for high-value orders.

---

## 🏛️ System Architecture

```
┌────────────────────────────────────────────────────────┐
│             Android Client (Jetpack Compose)           │
│    • Interactive Animated Voice Orb                    │
│    • Real-Time Portfolio & Stock Charts (Material 3)   │
└──────────────────────────┬─────────────────────────────┘
                           │ 
          REST API & WS    │    Agora RTC Audio Stream
          (Data & Cards)   │    (Sub-second Voice)
                           ▼
┌────────────────────────────────────────────────────────┐
│             Agora Conversational AI Engine             │
│    • Dynamic Turn-Taking & Endpointing                 │
│    • Speech-to-Text & Text-to-Speech (Sarvam AI)       │
└──────────────────────────┬─────────────────────────────┘
                           │ 
                  OpenAI Chat Completion
                  (Tool-Calling Stream)
                           ▼
┌────────────────────────────────────────────────────────┐
│               TradeVani Gateway (FastAPI)              │
│  ┌──────────────────┐  ┌────────────────────────────┐  │
│  │ Arya LLM Engine  │  │ Deterministic Risk Engine  │  │
│  └────────┬─────────┘  └─────────────┬──────────────┘  │
│           │                          │                 │
│           ▼                          ▼                 │
│  ┌──────────────────┐  ┌────────────────────────────┐  │
│  │ Live Market Feed │  │ Postgres Paper Ledger      │  │
│  │ (NSE/BSE/Yahoo)  │  │ (Wallets, Positions, P&L)  │  │
│  └──────────────────┘  └────────────────────────────┘  │
└────────────────────────────────────────────────────────┘
```

---

## 💬 Sample Spoken Interactions

| Intent | Spoken Prompt | Arya's Spoken Response |
| :--- | :--- | :--- |
| **Price & Movement** | *"Reliance ka bhav kya chal raha hai?"* | *"रिलायंस आज ₹1,340 पर ट्रेड कर रहा है, दिन के दौरान 1.2% ऊपर।"* |
| **Market Mood** | *"Market sentiment kaisa hai aaj?"* | *"Market sentiment is Bullish today. Strong positive momentum across Nifty and Sensex with heavy buying in IT."* |
| **Portfolio Audit** | *"Mera portfolio health check karo"* | *"Your portfolio health score is 85/100, graded Excellent. You hold 4 well-diversified stocks with a 25% cash reserve."* |
| **Safe Order Flow** | *"Buy 10 shares of Tata Motors"* | *"Buying 10 shares of Tata Motors at market price, total about ₹7,800 on paper wallet. Confirm to place?"* |
| **IPO Intelligence** | *"Kaunse IPOs open hain abhi?"* | *"Currently 2 mainboard IPOs are open on NSE. Both are oversubscribed in the retail segment."* |

---

## 📂 Repository Structure

```text
tradevani-ai/
├── android/                     # Native Android App
│   ├── app/src/main/            # Jetpack Compose UI, Navigation, DI
│   │   ├── java/com/gargpadmakar/tradevani/
│   │   │   ├── core/            # Design system, theme, formatters, audio
│   │   │   ├── data/            # Repositories, Room DB, RTC data sources
│   │   │   ├── domain/          # Use cases, state models, business rules
│   │   │   └── ui/              # Voice Orb screen, portfolio, watchlist, IPOs
│   │   └── res/                 # Vector drawables, Hindi & English strings
│   └── build.gradle.kts         # Multi-architecture builds & dependencies
│
├── backend/                     # High-Performance FastAPI Backend
│   ├── app/
│   │   ├── agora/               # Agora RTC channel & agent token generator
│   │   ├── llm/                 # Arya system prompt, agent tools & orchestrator
│   │   ├── market/              # NSE, BSE & US market data providers
│   │   ├── ledger.py            # Double-entry paper trading ledger
│   │   ├── portfolio.py         # Multi-currency position & P&L calculations
│   │   ├── risk.py              # Safety checks, order sizing limits
│   │   └── main.py              # FastAPI application & WebSocket hubs
│   └── tests/                   # Pytest test suites (tools, API, risk, speech)
│
├── docs/                        # Architecture contracts & self-hosting guides
├── docker-compose.yml           # Complete containerized production setup
└── Caddyfile                    # Automatic TLS reverse proxy
```

---

## 🚀 Quickstart & Setup Guide

### 1. Prerequisites
- **Android**: Android Studio Ladybug or later, JDK 17, Android Device/Emulator (API 26+).
- **Backend**: Python 3.10+, PostgreSQL 15+, Docker (optional).
- **API Keys**: Agora App ID & Certificate, Sarvam AI API Key, OpenAI API Key.

### 2. Backend Setup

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
# Fill in your AGORA_APP_ID, SARVAM_API_KEY, and OPENAI_API_KEY

# Start the FastAPI server
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

Alternatively, launch the complete production stack using Docker:
```bash
docker-compose up -d
```

### 3. Android Setup

1. Open the `android/` directory in **Android Studio**.
2. Open `android/gradle.properties` and configure your backend endpoint:
   ```properties
   backendUrl=https://your-backend-domain.com
   backendUrlDebug=http://10.0.2.2:8000
   ```
3. Sync Gradle and press **Run** (▶) on an emulator or connected device.

---

## 🔒 Safety & Guardrail Architecture

TradeVani enforces strict financial and prompt-injection safeguards:
- **No Hallucinated Market Data**: The LLM is strictly prohibited from quoting stock prices or company fundamentals from parametric memory. Every company query deterministically calls live market instruments first.
- **Independent Execution Engine**: The trade confirmation step is validated outside LLM context. Confirmation requires a valid, unexpired server preview token.
- **Slippage & Drift Protection**: If live market prices drift beyond allowable tolerances between order preview and confirmation, the order is safely rejected.

---

## 👨‍💻 Author & Maintainer

Designed, developed, and maintained by:

**Padmakar Garg**  
GitHub: [@gargpadmakar](https://github.com/gargpadmakar)  
Email: [techboostpg@gmail.com](mailto:techboostpg@gmail.com)

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
