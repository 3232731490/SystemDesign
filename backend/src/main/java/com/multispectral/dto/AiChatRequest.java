package com.multispectral.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Request body for AI chat completion.
 */
public class AiChatRequest {

    @NotEmpty(message = "messages are required")
    @Valid
    private List<AiChatMessage> messages;

    /** Optional system prompt to prepend. */
    private String systemPrompt;

    public List<AiChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<AiChatMessage> messages) {
        this.messages = messages;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }
}
