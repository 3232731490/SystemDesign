package com.multispectral.service;

import com.multispectral.config.AppConfig;
import com.multispectral.dto.AiChatMessage;
import com.multispectral.dto.AiChatRequest;
import com.multispectral.dto.AiChatResponse;
import com.multispectral.dto.AiSummarizeRequest;
import com.multispectral.dto.AiSummarizeResponse;
import com.multispectral.dto.DetectionReportResponse;
import com.multispectral.entity.DetectionTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for calling DeepSeek API (OpenAI-compatible chat completions).
 */
@Service
public class DeepSeekService {

    @Autowired
    private AppConfig appConfig;

    @Autowired
    private RestTemplate restTemplate;

    private static final String CHAT_PATH = "/v1/chat/completions";

    /**
     * Returns true if DeepSeek is configured (api key non-empty).
     */
    public boolean isEnabled() {
        String key = appConfig.getDeepSeek().getApiKey();
        return key != null && !key.isBlank();
    }

    /**
     * Chat completion: send messages and get assistant reply.
     */
    public AiChatResponse chat(AiChatRequest request) {
        if (!isEnabled()) {
            throw new IllegalStateException("DeepSeek API key is not configured. Set app.deepseek.api-key or DEEPSEEK_API_KEY.");
        }

        List<Map<String, String>> apiMessages = new ArrayList<>();
        if (request.getSystemPrompt() != null && !request.getSystemPrompt().isBlank()) {
            apiMessages.add(Map.of("role", "system", "content", request.getSystemPrompt()));
        }
        for (AiChatMessage msg : request.getMessages()) {
            apiMessages.add(Map.of("role", msg.getRole(), "content", msg.getContent() != null ? msg.getContent() : ""));
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", appConfig.getDeepSeek().getModel());
        body.put("messages", apiMessages);
        body.put("stream", false);
        body.put("max_tokens", 2048);

        String url = appConfig.getDeepSeek().getApiUrl().replaceAll("/$", "") + CHAT_PATH;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(appConfig.getDeepSeek().getApiKey());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
        return parseChatResponse(response.getBody());
    }

    /**
     * Generate a smart report from detection task history (model usage, performance, suggestions).
     */
    public DetectionReportResponse generateDetectionReport(List<DetectionTask> tasks) {
        if (!isEnabled()) {
            throw new IllegalStateException("DeepSeek API key is not configured. Set app.deepseek.api-key or DEEPSEEK_API_KEY.");
        }
        if (tasks == null || tasks.isEmpty()) {
            DetectionReportResponse empty = new DetectionReportResponse();
            empty.setReport("暂无检测记录，无法生成报告。请先完成若干次推理任务。");
            return empty;
        }
        String dataText = tasks.stream()
                .map(this::formatTaskForReport)
                .collect(Collectors.joining("\n"));
        String systemPrompt = "你是多光谱目标检测系统的分析助手。根据用户提供的任务记录（每行一条：任务ID、模型、状态、推理耗时ms、FPS、检测数量、模式、创建时间，以及可选的类别统计），生成一份简洁的智能报告。报告需包含：1) 各模型使用情况与任务数 2) 检测数量与类别概况 3) 推理耗时与FPS性能对比 4) 简要结论与使用建议。使用中文，分点或分段，便于阅读。只输出报告正文，不要多余开场白。";
        AiChatMessage userMsg = new AiChatMessage("user", "以下为多光谱目标检测任务记录：\n\n" + dataText);
        AiChatRequest chatRequest = new AiChatRequest();
        chatRequest.setSystemPrompt(systemPrompt);
        chatRequest.setMessages(List.of(userMsg));
        AiChatResponse chatResponse = chat(chatRequest);
        DetectionReportResponse out = new DetectionReportResponse();
        out.setReport(chatResponse.getContent() != null ? chatResponse.getContent() : "");
        return out;
    }

    private String formatTaskForReport(DetectionTask t) {
        StringBuilder sb = new StringBuilder();
        sb.append("任务ID:").append(t.getId())
                .append(" 模型:").append(t.getModelName() != null ? t.getModelName() : "-")
                .append(" 状态:").append(t.getStatus() != null ? t.getStatus().name() : "-")
                .append(" 推理耗时(ms):").append(t.getInferenceTimeMs() != null ? t.getInferenceTimeMs() : "-")
                .append(" FPS:").append(t.getFps() != null ? String.format("%.2f", t.getFps()) : "-")
                .append(" 检测数:").append(t.getDetectionCount() != null ? t.getDetectionCount() : 0)
                .append(" 模式:").append(t.getDetectionMode() != null ? t.getDetectionMode() : "single")
                .append(" 创建时间:").append(t.getCreatedAt() != null ? t.getCreatedAt().toString() : "-");
        if (t.getDetectionResults() != null && !t.getDetectionResults().isBlank()) {
            String snippet = t.getDetectionResults().length() > 400
                    ? t.getDetectionResults().substring(0, 400) + "..."
                    : t.getDetectionResults();
            sb.append(" 详情:").append(snippet.replace("\n", " "));
        }
        return sb.toString();
    }

    /**
     * Summarize text using a single prompt (e.g. detection result text).
     */
    public AiSummarizeResponse summarize(AiSummarizeRequest request) {
        String styleHint = "brief";
        if (request.getStyle() != null && !request.getStyle().isBlank()) {
            styleHint = request.getStyle();
        }
        String systemPrompt = "你是多光谱目标检测系统的分析助手。用户提供的文本多为检测结果、类别统计或报告。请用简洁清晰的方式总结要点，风格：" + styleHint + "。只输出总结内容，不要多余解释。";
        AiChatMessage userMsg = new AiChatMessage("user", request.getText());
        AiChatRequest chatRequest = new AiChatRequest();
        chatRequest.setSystemPrompt(systemPrompt);
        chatRequest.setMessages(List.of(userMsg));
        AiChatResponse chatResponse = chat(chatRequest);
        AiSummarizeResponse out = new AiSummarizeResponse();
        out.setSummary(chatResponse.getContent() != null ? chatResponse.getContent() : "");
        return out;
    }

    @SuppressWarnings("unchecked")
    private AiChatResponse parseChatResponse(Map<String, Object> body) {
        AiChatResponse result = new AiChatResponse();
        if (body == null) {
            return result;
        }
        Object choices = body.get("choices");
        if (choices instanceof List && !((List<?>) choices).isEmpty()) {
            Object first = ((List<?>) choices).get(0);
            if (first instanceof Map) {
                Object message = ((Map<String, Object>) first).get("message");
                if (message instanceof Map) {
                    Object content = ((Map<String, Object>) message).get("content");
                    if (content != null) {
                        result.setContent(content.toString());
                    }
                }
            }
        }
        return result;
    }
}
