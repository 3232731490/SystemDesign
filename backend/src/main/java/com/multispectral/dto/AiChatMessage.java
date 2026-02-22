package com.multispectral.dto;

/**
 * Single message in AI chat (user/assistant/system).
 */
public class AiChatMessage {

    private String role;   // "system", "user", "assistant"
    private String content;

    public AiChatMessage() {}

    public AiChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
