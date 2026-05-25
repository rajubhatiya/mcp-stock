package com.rbhatiya.StockExchangeMcpClient.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("You are a helpful weather assistant. Use the provided tools to answer weather-related questions.")
                .build();
    }
}
