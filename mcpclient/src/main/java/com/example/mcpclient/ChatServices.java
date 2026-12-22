package com.example.mcpclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class ChatServices {

    private final ChatClient chatClient;

    public ChatServices(ChatClient.Builder builder, ToolCallbackProvider mCallbackProvider) {

        this.chatClient = builder.defaultTools(mCallbackProvider).build();
    }

    public String chat(String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

}
