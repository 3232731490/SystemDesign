package com.multispectral.dto;

/**
 * Response for AI chat completion (single assistant reply).
 */
public class AiChatResponse {

    private String content;
    private String role = "assistant";

    public AiChatResponse() {}

    public AiChatResponse(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
