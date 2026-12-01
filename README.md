# AI Banking Assistant

A full-stack banking Q&A demo. Users can ask questions in French about a selected demo client, and the assistant uses backend tools to retrieve the relevant sample balances, pending transfers, and recent transactions.

> **Demo only:** This project is not connected to a real bank or database. Client profiles and all financial records are hard-coded sample data. Do not enter real customer information or use this application for financial decisions or transactions.

## Current LLM provider

The current version in this repository uses the **Gemini Developer API** through **Spring AI**, with `gemini-3.8-flash` as the default model. An earlier project version used a local **Ollama** model. The provider changed during development; the application’s core design and banking-tool demonstrations remain the same.

The API key is read from the `GOOGLE_API_KEY` environment variable. Never put a real key in source code, this README, or Git.

## Features

- French-language chat for demo banking questions.
- Spring AI tool calling: the assistant can retrieve balances, pending transfers, and recent transactions from the backend instead of relying on made-up figures.
- A system prompt instructs the assistant to use the available tools and not invent banking information.
- Angular chat interface with demo-client selection, suggested questions, loading and error feedback, and a responsive layout.
- `GET /health-ai` endpoint to check whether the configured Gemini model is reachable.
- Backend logs include request and banking-tool execution times.

## Technology

- **Backend:** Java 17, Spring Boot, Spring AI, Maven Wrapper
- **LLM:** Gemini Developer API (`gemini-3.8-flash` by default)
- **Frontend:** Angular 21, TypeScript, RxJS

## Demo data and limitations

The selector offers two profiles: `C001` and `C002`. Their balances, transfers, and transactions are stored as in-memory sample maps in [`BankService.java`](./bank-assistant/src/main/java/com/esprit/tn/bankassistant/BankService.java); they are not real customers and are not loaded from a database.

This project is a portfolio demonstration. It does not provide production banking security, authentication, persistent customer data, or real payment/transfer capabilities. Chat requests are sent to Gemini, so use only the provided demo data.

## Prerequisites

- Java 17 or newer
- Node.js and npm
- Internet access
- A Gemini API key with access to the configured model and available quota

Create or manage a key in [Google AI Studio](https://aistudio.google.com/app/apikey). Keep the key private.

## Run locally

Start the backend and frontend in **two separate PowerShell terminals**.

### 1. Backend

```powershell
cd bank-assistant
$env:GOOGLE_API_KEY = "YOUR_GEMINI_API_KEY"
.\mvnw.cmd spring-boot:run
```

The backend listens on `http://localhost:8081`. The default model is `gemini-3.8-flash`. To use another supported model, set `GEMINI_MODEL` in the same terminal before starting Spring Boot:

```powershell
$env:GEMINI_MODEL = "YOUR_SUPPORTED_MODEL"
```

The API key and model setting must be available to the backend process. Do not commit the key or share it in screenshots or chat.

### 2. Frontend

```powershell
cd bank-assistant-frontend
npm install
npm start
```

Open `http://localhost:4200`. The Angular development server sends chat requests to `http://localhost:8081`.

## API

### `POST /chat`

Accepts a JSON request and returns the assistant's response as plain text.

```json
{
  "message": "Quel est mon solde ?",
  "clientId": "C001"
}
```

`message` and `clientId` are required. The demo supports client IDs `C001` and `C002`.

### `GET /health-ai`

Checks the configured Gemini API key and model. A healthy response includes the provider and model; an unavailable or misconfigured provider returns HTTP `503`.

## Project layout

```text
bank-assistant/
  src/main/java/.../ChatController.java   # Chat endpoint and Spring AI tool setup
  src/main/java/.../BankTools.java        # Tools exposed to the assistant
  src/main/java/.../BankService.java      # In-memory demo banking data
  src/main/resources/prompts/             # French system prompt
bank-assistant-frontend/
  src/app/chat/                            # Angular chat UI and API service
```

## Tests and build

Run the backend tests:

```powershell
cd bank-assistant
.\mvnw.cmd test
```

Build the frontend:

```powershell
cd bank-assistant-frontend
npm run build
```
