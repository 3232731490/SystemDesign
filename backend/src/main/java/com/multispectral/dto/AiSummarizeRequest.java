package com.multispectral.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request for AI summarization.
 */
public class AiSummarizeRequest {

    @NotBlank(message = "Text to summarize is required")
    private String text;

    /** Optional: e.g. "brief", "bullet points", "paragraph" */
    private String style = "brief";

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }
}
