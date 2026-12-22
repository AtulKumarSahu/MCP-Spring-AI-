# Spring AI MCP Demo (`mcpserver` & `mcpclient`)

A two-module Spring Boot demo showing how to expose MCP tools from an **MCP Server** over Streamable HTTP and consume them from an **MCP Client** powered by Google Gemini (`gemini-2.5-flash`).

## Architecture

```text
User ──POST /chat?message=...──▶ mcpclient (:8080)
                                    │
                        ChatClient + Gemini 2.5 Flash
                                    │
                         MCP Streamable HTTP (/mcp)
                                    ▼
                               mcpserver (:8081)
                                    │
                         @McpTool: weather, calculator
```

## Tech Stack

- **Java** 21
- **Spring Boot** 4.2.1
- **Spring AI** 2.1.1
  - `spring-ai-starter-mcp-server-webmvc` (`mcpserver`)
  - `spring-ai-starter-mcp-client` (`mcpclient`)
  - `spring-ai-starter-model-google-genai` (`mcpclient`)

## Project Structure

```text
mcp/
├── mcpserver/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/mcpserver/
│       │   ├── McpserverApplication.java
│       │   └── Tools.java              # @McpTool definitions (weather, calculator)
│       └── resources/
│           └── application.properties  # Port 8081, STREAMABLE protocol
└── mcpclient/
    ├── pom.xml
    └── src/main/
        ├── java/com/example/mcpclient/
        │   ├── McpclientApplication.java
        │   ├── ChatController.java     # REST endpoints (/chat)
        │   └── ChatServices.java       # ChatClient wired with ToolCallbackProvider
        └── resources/
            └── application.properties  # Gemini API key & MCP server URL
```

## Prerequisites

- **JDK 21** or newer
- **Google Gemini API key** set in the `GEMINI_API_KEY` environment variable

## Configuration

### `mcpserver/src/main/resources/application.properties`

```properties
spring.application.name=mcpserver
server.port=8081

spring.ai.mcp.server.name=mcp-server
spring.ai.mcp.server.version=1.0.0
spring.ai.mcp.server.protocol=STREAMABLE
```

- Exposes the Streamable HTTP MCP endpoint at `http://localhost:8081/mcp` (default `spring.ai.mcp.server.streamable-http.mcp-endpoint`).

### `mcpclient/src/main/resources/application.properties`

```properties
spring.application.name=mcpclient

spring.ai.google.genai.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.chat.model=gemini-2.5-flash
spring.ai.mcp.client.streamable-http.connections.mcp-server.url=http://localhost:8081
```

- `mcp-server` is the connection name.
- `endpoint` defaults to `/mcp`, matching the server's default.
- `spring.ai.mcp.client.type` defaults to `sync` and `spring.ai.mcp.client.toolcallback.enabled` defaults to `true`, so Spring auto-configures a `ToolCallbackProvider` containing the server's tools.
- `ChatServices` registers the `ToolCallbackProvider` on `ChatClient.Builder` via `defaultTools(mCallbackProvider)`. (Spring AI 2.1.1 accepts `ToolCallbackProvider` in both `defaultTools(...)` and `defaultToolCallbacks(...)`.)

## Running the Apps

> **Start order matters:** Start `mcpserver` first so `mcpclient` can connect and load tools during startup (`spring.ai.mcp.client.initialized=true` by default).

### 1. Start the MCP Server

**PowerShell / Windows:**
```powershell
cd mcpserver
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
cd mcpserver
./mvnw spring-boot:run
```

### 2. Start the MCP Client

Open a second terminal:

**PowerShell / Windows:**
```powershell
$env:GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
cd mcpclient
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
export GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
cd mcpclient
./mvnw spring-boot:run
```

## Available MCP Tools

Defined in `mcpserver/src/main/java/com/example/mcpserver/Tools.java`:

| Tool Name | Parameters | Description |
| --- | --- | --- |
| `weather` | `location` (`String`, required) | Returns a sample weather message for the given location. |
| `calculator` | `a` (`double`), `b` (`double`), `operation` (`+`, `-`, `*`, `/`) | Performs basic arithmetic on two numbers. Throws on division by zero or unsupported operators. |

## API Endpoints (`mcpclient`)

Defined in `mcpclient/src/main/java/com/example/mcpclient/ChatController.java`:

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/chat` | Health check (`"server is running"`). |
| `POST` | `/chat?message=<prompt>` | Sends a prompt to Gemini with MCP tools enabled and returns the response. |

### Sample Requests

```powershell
# Health check
curl.exe "http://localhost:8080/chat"

# Triggers the `weather` MCP tool
curl.exe -X POST "http://localhost:8080/chat?message=What%20is%20the%20weather%20in%20Tokyo"

# Triggers the `calculator` MCP tool
curl.exe -X POST "http://localhost:8080/chat?message=Calculate%2012%20*%208"
```

## Checking Which Tool Was Called

1. **Server console output:** `Tools.java` prints tool invocations to `stderr` whenever `weather` or `calculator` runs.
2. **Client DEBUG logs:** Add the following to `mcpclient/src/main/resources/application.properties` to log tool execution names and MCP traffic:

   ```properties
   # Log tool call names executed by Spring AI
   logging.level.org.springframework.ai.model.tool.DefaultToolCallingManager=DEBUG

   # Optional: log raw MCP protocol messages
   logging.level.io.modelcontextprotocol=DEBUG
   ```
3. **Custom client-side wrapper:** To inspect exact tool inputs and outputs on the client side, wrap each `ToolCallback` returned by `mCallbackProvider.getToolCallbacks()` with logging before passing the wrapped array to `builder.defaultToolCallbacks(...)` or `builder.defaultTools(...)`.

## Quick Reference: Key Properties

| Module | Property | Value / Default | Purpose |
| --- | --- | --- | --- |
| `mcpserver` | `server.port` | `8081` | HTTP port of the MCP server |
| `mcpserver` | `spring.ai.mcp.server.protocol` | `STREAMABLE` | Uses Streamable HTTP transport |
| `mcpserver` | `spring.ai.mcp.server.streamable-http.mcp-endpoint` | `/mcp` (default) | MCP endpoint path |
| `mcpclient` | `spring.ai.google.genai.api-key` | `${GEMINI_API_KEY}` | Gemini API key |
| `mcpclient` | `spring.ai.google.genai.chat.model` | `gemini-2.5-flash` | Chat model used by `ChatClient` |
| `mcpclient` | `spring.ai.mcp.client.streamable-http.connections.<name>.url` | `http://localhost:8081` | Base URL of the MCP server |
| `mcpclient` | `spring.ai.mcp.client.streamable-http.connections.<name>.endpoint` | `/mcp` (default) | Server MCP endpoint path |
