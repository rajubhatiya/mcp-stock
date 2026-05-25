# StockExchangeMcpClient

This module is the MCP client and HTTP entry point. It accepts a user message, sends it to OpenAI, and allows the model to call tools exposed by `StockExchangeServer`.

## What this client does

- Starts a Spring Boot application
- Exposes `GET /chat`
- Sends the prompt to OpenAI through `ChatClient`
- Registers MCP tools from the server as tool callbacks
- Returns the final LLM answer to the HTTP caller

## Main classes

- `StockExchangeMcpClientApplication` - application entry point
- `ChatClientConfig` - defines a `ChatClient` bean
- `BasicController` - exposes the `/chat` endpoint and triggers request execution

## Request execution flow

1. The user calls:
   - `GET /chat?message=What is the stock price of AAPL?`
2. `BasicController#getChat(...)` receives the request.
3. The controller builds a `ChatClient` with:
   - a system prompt
   - the registered `ToolCallbackProvider`
4. The prompt is sent to OpenAI.
5. If the model decides a tool is needed, Spring AI resolves the tool callback.
6. The client calls the MCP server over SSE using the configured connection.
7. The server executes the tool method and returns the result.
8. The model uses that result and returns the final text response.
9. The controller returns that response to the browser or REST caller.

## Tool registration on the client side

The client does not implement tools itself. It must register tool callbacks that come from the MCP server.

Required steps:

1. Add the MCP client dependency in `pom.xml`.
2. Configure the SSE connection in `application.properties`.
3. Expose the server tools as a `ToolCallbackProvider` bean.
4. Inject that provider into `ChatClient.Builder.defaultToolCallbacks(...)`.
5. Use the resulting `ChatClient` in the controller.

## Configuration

`src/main/resources/application.properties`

- `spring.application.name=stock-exchange-mcp-client`
- `spring.ai.openai.api-key=${OPENAI_API_KEY}`
- `spring.ai.openai.chat.options.model=gpt-4o-mini`
- `spring.ai.mcp.client.sse.connections.my-stock-exchange-server.url=http://localhost:8040`
- log levels are set to `DEBUG` for Spring AI and MCP packages

## Dependencies

`pom.xml` includes:

- `spring-boot-starter-web`
- `spring-ai-starter-mcp-client-webflux`
- `spring-ai-starter-model-openai`
- `spring-ai-bom` for version management

## Run

```powershell
./mvnw spring-boot:run
```

## Test endpoint

```text
http://localhost:8080/chat?message=What is the stock price of MSFT?
```

## Notes

- The controller currently builds its own `ChatClient` instance and also has a `ChatClient` bean available in `ChatClientConfig`.
- The system prompt text should match the stock domain if you want the behavior to be domain-specific.
