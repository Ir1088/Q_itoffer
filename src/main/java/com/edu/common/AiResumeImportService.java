package com.edu.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class AiResumeImportService {
    private static final String SYSTEM_PROMPT = """
            你是中文简历信息抽取助手。根据用户提供的简历原文，只提取明确存在的信息，不要猜测。
            只返回一个 JSON 对象，不要使用 Markdown。字段固定为：
            realname, gender, birthday, currentLoc, residentLoc, telephone, email,
            jobIntension, careerCategory, personalAdvantage, jobExperience,
            educationSchool, educationLevel, educationMajor, educationStart, educationEnd,
            projectExperience。
            careerCategory 只能从“后端开发、前端开发、移动开发、质量保障、运维/DevOps、
            数据开发/分析、算法/AI、产品/项目、安全工程、硬件/嵌入式、UI/UX设计、技术支持/实施”中选择最匹配的一项。
            日期必须是 yyyy-MM-dd；无法确认的字段返回空字符串。经历类字段保留分段和关键成果。
            """;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String endpoint;
    private final String apiKey;
    private final String model;

    public AiResumeImportService(RestClient.Builder builder, ObjectMapper objectMapper,
                                 @Value("${resume.ai.endpoint}") String endpoint,
                                 @Value("${resume.ai.api-key:}") String apiKey,
                                 @Value("${resume.ai.model}") String model) {
        this.restClient = builder.build();
        this.objectMapper = objectMapper;
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
    }

    public AiResumeData recognize(String documentText) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("AI 简历识别尚未配置，请设置 RESUME_AI_API_KEY");
        }
        Map<String, Object> request = Map.of(
                "model", model,
                "temperature", 0,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user", "content", "请识别以下简历内容：\n\n" + documentText)
                )
        );
        String response = restClient.post().uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);
        try {
            JsonNode root = objectMapper.readTree(response);
            String content = root.path("choices").path(0).path("message").path("content").asText();
            if (content.isBlank()) throw new IllegalStateException("大模型没有返回可用的简历信息");
            content = content.replaceFirst("^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "");
            return objectMapper.readValue(content, AiResumeData.class);
        } catch (Exception exception) {
            throw new IllegalStateException("大模型返回内容解析失败，请稍后重试", exception);
        }
    }

    public record AiResumeData(String realname, String gender, String birthday,
                               String currentLoc, String residentLoc, String telephone, String email,
                               String jobIntension, String careerCategory, String personalAdvantage,
                               String jobExperience, String educationSchool, String educationLevel,
                               String educationMajor, String educationStart, String educationEnd,
                               String projectExperience) {
    }
}
