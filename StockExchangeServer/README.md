# StockExchangeServer

This module is the MCP server. It exposes stock-related tools that the client can discover and call through Spring AI.

## What this server does

- Starts a Spring Boot application on port `8040`
- Registers the MCP server name as `my-stock-exchange-server`
- Exposes tool methods from `StockService`
- Makes those tools available to the MCP client over SSE

## Main classes

- `StockExchangeServerApplication` - application entry point
- `Config` - creates the `ToolCallbackProvider`
- `StockService` - contains the actual tool method

## Tool registration

The tool is registered in two steps:

1. `StockService#getStockPrice(String companyName)` is annotated with `@Tool`.
2. `Config#stockTools(...)` wraps `StockService` in a `MethodToolCallbackProvider` bean.

That is the point where the method becomes visible to the MCP runtime.

## Request execution flow

The server does not expose a normal REST controller for users. It responds to MCP tool requests from the client.

1. The client opens an MCP SSE connection to the server.
2. The client asks for available tools.
3. Spring AI discovers the `@Tool` method from `StockService`.
4. When the LLM selects a tool, the client sends the tool call to the server.
5. The server invokes `getStockPrice(...)`.
6. The returned `double` is sent back to the client.

## Current tool

### `getStockPrice(String companyName)`

Returns a fixed stock price for a small set of symbols:

- `AAPL`
- `GOOGL`
- `MSFT`
- `AMZN`

Any other value returns `0.00`.

## Configuration

`src/main/resources/application.properties`

- `server.port=8040`
- `spring.ai.mcp.server.name=my-stock-exchange-server`
- `spring.ai.mcp.server.version=1.0.0`

## Run

```powershell
./mvnw spring-boot:run
```

## Validation

Use the client after the server starts. The client will call the MCP server over SSE and execute the tool automatically when the model selects it.
