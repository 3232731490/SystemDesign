package com.multispectral.dto;

/**
 * Response for AI summarization.
 */
public class AiSummarizeResponse {

    private String summary;

    public AiSummarizeResponse() {}

    public AiSummarizeResponse(String summary) {
        this.summary = summary;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
