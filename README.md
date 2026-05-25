# Stock Exchange MCP Demo

This repository contains two Spring Boot applications that work together through Model Context Protocol (MCP):

- `StockExchangeServer`: exposes stock-related tools over MCP
- `StockExchangeMcpClient`: exposes an HTTP endpoint that sends prompts to an LLM and lets that LLM call the MCP tools

## Repository layout

- [StockExchangeServer/README.md](StockExchangeServer/README.md) - MCP server
- [StockExchangeMcpClient/README.md](StockExchangeMcpClient/README.md) - MCP client and REST endpoint

## End-to-end request flow

1. A user sends a request to the client endpoint:
   - `GET /chat?message=What is the stock price of AAPL?`
2. `BasicController` receives the HTTP request.
3. The controller sends the message to `ChatClient`.
4. The `ChatClient` sends the prompt to OpenAI.
5. If the model decides it needs a tool, Spring AI resolves the tool from the registered `ToolCallbackProvider`.
6. The client forwards the tool request to the MCP server over SSE.
7. The server executes the Java method annotated with `@Tool`.
8. The tool result is returned to the LLM.
9. The LLM produces the final answer, and the client returns it to the HTTP caller.

## Tool registration flow

To make a Java method available as a tool:

1. Put the method in a Spring bean, usually a `@Service`.
2. Annotate the method with `@Tool(description = "...")`.
3. Expose the bean to Spring AI through a `ToolCallbackProvider`.
4. Make sure the server is started with MCP server support enabled.
5. Point the client to the server with the MCP SSE connection URL.
6. Register the tool provider with the `ChatClient.Builder` using `defaultToolCallbacks(...)`.

## How to run

1. Start the server first.
2. Start the client second.
3. Call the client endpoint with a stock symbol, for example:
   - `http://localhost:8080/chat?message=What is the stock price of MSFT?`

## Notes

- Java 21 is required.
- The client uses `OPENAI_API_KEY` from the environment.
- The server currently exposes a sample stock-price tool with fixed values for `AAPL`, `GOOGL`, `MSFT`, and `AMZN`.
