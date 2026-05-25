package com.rbhatiya.StockExchangeMcpClient.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BasicController {

    private final ChatClient chatClient;

    public BasicController(ChatClient.Builder builder, ToolCallbackProvider tool) {
        this.chatClient = builder.defaultSystem(
                "Please prioritize content information" +
                        "for answering queries. Give short, concise and to the point answer. Also provide short description about given stock.")
                .defaultToolCallbacks(tool)
                .build();
    }

    @GetMapping("/chat")
    public String getChat(@RequestParam String message) {
        String content = chatClient.prompt()
                .user(message)
                .call()
                .content();
        System.out.println("Value of content is : "+content);
        return content;
    }
}
