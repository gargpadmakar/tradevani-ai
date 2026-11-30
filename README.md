# TradeVani AI
Autonomous Voice-First Stock Trading and Financial Intelligence Platform

<p align="center">
  <img src="docs/screenshots/tradevani_showcase.png" alt="TradeVani AI App Showcase" width="100%">
</p>

---

## What is TradeVani AI? (Platform Overview)

Capital market applications in India and worldwide have traditionally been built for seasoned traders with complex multi-tab interfaces, dense candlesticks, and hard-to-understand financial jargon. For millions of retail investors and aspiring traders, asking questions in spoken words—especially in **Hindi, English, or conversational Hinglish**—comes naturally, yet standard brokerages force them into silent menus.

**TradeVani AI** changes this completely: **Voice is the primary interface.**
- **Zero-Risk Practice Trading**: Every user gets **₹10,00,000 + $10,000** in live paper trading wallets to learn stock trading with real market prices.
- **Conversational Trading**: Users simply speak to the app—whether checking stock prices, assessing portfolio risk, or asking for market sentiment.
- **Fail-Safe Orders**: Orders are never placed accidentally. The AI speaks the order details back and requires code-level double confirmation before placement.

---

## Which LLMs & AI Models are Used?

TradeVani AI employs a hybrid, multi-layer AI architecture designed for low-latency voice interaction, accurate market calculations, and zero hallucinations:

| Layer | Model / Technology | Role & Purpose |
| :--- | :--- | :--- |
| **Primary Reasoning & Voice LLM** | **OpenAI GPT-4o / GPT-4o-mini** | Powers the core conversational intelligence of **Arya**. Performs intent recognition, structured tool calling (function calling), financial reasoning, and multi-turn dialogue. |
| **Indic Speech Intelligence** | **Sarvam AI (Saaras / Bulbul)** | High-accuracy Speech-to-Text (STT) and Text-to-Speech (TTS) engineered specifically for Indian accents, Hindi dialects, and fluid code-switching (Hinglish). |
| **Sub-Second Voice Streaming** | **Agora Conversational AI Engine (RTC)** | Real-time audio streaming, dynamic voice turn-taking, interruption detection (barge-in), and sub-500ms voice round-trip latency. |
| **Offline / Fast Voice Mode** | **Android Text-to-Speech & SpeechRecognizer** | Instant device-native fallback when offline or in fast local speech mode. |
| **Deterministic Risk Guardrails** | **Python / SQLite & PostgreSQL Ledger** | Independent mathematical guardrails that verify prices, compute portfolio diversification scores, and enforce circuit limits—preventing LLM numerical hallucinations. |

> **Key Rule**: The LLM is strictly prohibited from guessing or hallucinating stock prices. Whenever a user asks for a price or fundamental data, the LLM deterministically calls real-time market tools (`get_stock_quote`, `get_market_overview`, `get_ipo_data`).

---

## How to Use the App?

### 1. Launch & Sign In
- Open TradeVani AI on your Android device.
- Choose your preferred language: **Hindi** (हिन्दी) or **English**.
- Tap **Continue with Google** to sign in securely with your Google account. (Debug builds also support instant Guest Mode).

### 2. Talk with Arya (The Voice AI Orb)
- Tap the **Floating Mic Button** in the bottom bar or the **Voice Orb** in the session screen.
- Start speaking naturally:
  - **Checking Stock Prices**:
    - *"Reliance ka bhav kya chal raha hai?"*
    - *"What is Tata Motors' current price and today's gain?"*
  - **Market Mood & Indices**:
    - *"Market sentiment kaisa hai aaj?"*
    - *"Show me top gainers in the banking sector."*
  - **Portfolio Health Audit**:
    - *"Mera portfolio health check karo."* (Arya calculates single-stock concentration, cash reserve, and gives an audit score out of 100).
  - **Placing a Practice Trade**:
    - *"Buy 10 shares of Infosys at market price."*
    - Arya will speak back: *"Buying 10 shares of Infosys for approximately ₹18,500. Do you want to confirm?"*
    - Confirm on screen or by voice to execute safely on your paper wallet.
  - **IPOs & Watchlist**:
    - *"Kaunse IPOs open hain abhi?"*
    - *"Add ICICI Bank to my watchlist."*

### 3. Track Portfolio & Research Stocks
- **Home Tab**: View live Nifty 50 / Sensex indices, top market movers, and open IPOs.
- **Portfolio Tab**: Track your multi-currency P&L (INR & USD wallets), active holdings, and asset allocation breakdown.
- **Orders Tab**: View your open, filled, and cancelled practice orders with exact timestamps.
- **Watchlist Tab**: Keep an eye on your favorite stocks with real-time price updates.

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

The TradeVani AI ecosystem is designed around an event-driven, voice-streaming pipeline paired with deterministic risk enforcement:

```mermaid
flowchart TD
    subgraph Client["Android Client (Kotlin & Jetpack Compose)"]
        UI["Interactive UI & Material 3 Screens<br/>(Home, Portfolio, Orders, Watchlist)"]
        Orb["Voice Orb Animation<br/>(Dynamic State Engine)"]
        AudioRecord["Audio Stream Capture<br/>& Playback Engine"]
        SecStore["Encrypted SharedPreferences<br/>& Biometric Prompt"]
    end

    subgraph VoiceGateway["Voice & Conversational Pipeline"]
        Agora["Agora Conversational AI Engine<br/>(Sub-second RTC Audio Streaming)"]
        Sarvam["Sarvam AI Indic Models<br/>(Saaras STT & Bulbul TTS)"]
        VAD["Voice Activity Detection & Barge-in<br/>(Real-time Interruption Engine)"]
    end

    subgraph LLMOrchestrator["Intelligence & Reasoning Layer"]
        AryaAgent["Arya Financial Assistant<br/>(OpenAI GPT-4o / GPT-4o-mini)"]
        ToolRegistry["Structured Function Registry<br/>(Tool Calling Engine)"]
        PromptGuard["Financial Guardrails & Prompt Shield<br/>(Zero Parametric Price Guessing)"]
    end

    subgraph BackendAPI["Backend Infrastructure (FastAPI & Python 3.11)"]
        REST["REST API & WebSockets<br/>(Auth, Quotes, Sessions, Events)"]
        RiskEngine["Deterministic Risk Engine<br/>(Slippage, Limits, Double Confirmation)"]
        PortAudit["Portfolio Health & Audit Engine<br/>(Concentration & Risk Scoring 0-100)"]
    end

    subgraph DataLedger["Data & Execution Layer"]
        MarketFeed["Live Market Ingestion<br/>(NSE, BSE, Yahoo Finance)"]
        Postgres["Double-Entry Paper Ledger<br/>(SQLite / PostgreSQL Wallets)"]
        Firebase["Firebase Auth & Cloud Messaging<br/>(User Management & Alerts)"]
    end

    %% Audio & Voice Flows
    AudioRecord <-->|"Bidirectional Low-Latency Audio"| Agora
    Agora <-->|"Speech-to-Text & Text-to-Speech"| Sarvam
    Agora -->|"Transcribed Utterance"| VAD
    VAD -->|"Live User Intent"| AryaAgent

    %% LLM & Backend Tool Calls
    AryaAgent --> PromptGuard
    PromptGuard --> ToolRegistry
    ToolRegistry <-->|"Execute Validated Tools"| REST

    %% API & Data Flows
    UI <-->|"HTTP / WebSocket Sync"| REST
    REST -->|"Price Queries"| MarketFeed
    REST -->|"Order Validation"| RiskEngine
    RiskEngine -->|"Atomic Ledger Transaction"| Postgres
    REST -->|"Diagnostic Checks"| PortAudit
    REST <-->|"User Verification"| Firebase
```

### Architectural Highlights

1. **Sub-second Voice Loop**: Audio flows over Agora RTC directly to Indic speech recognition models (Sarvam AI), cutting conversational turn latency to under 500ms.
2. **Deterministic Risk Sandbox**: The LLM never touches financial balances directly. All trade actions generate structured preview tokens that require audible double confirmation and programmatic verification against the ledger.
3. **Multi-Currency Double-Entry Ledger**: Independent practice accounts for both domestic (INR) and global (USD) markets with atomic transaction rollback.
4. **Anti-Hallucination Barrier**: Strict system prompt constraints force the LLM to call live data feeds before uttering any price, P/E ratio, or percentage change.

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
Website: [gargpadmakar.github.io](https://gargpadmakar.github.io/)  
Blog: [gargpadmakar.github.io/blog](https://gargpadmakar.github.io/blog/)

---

## License

This project is licensed under the MIT License.
