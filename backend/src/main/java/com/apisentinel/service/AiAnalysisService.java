package com.apisentinel.service;

import com.apisentinel.dto.ai.AiAnalysisResponse;
import com.apisentinel.entity.AiAnalysis;
import com.apisentinel.entity.Incident;
import com.apisentinel.entity.MonitoredApi;
import com.apisentinel.entity.MonitoringResult;
import com.apisentinel.exception.BadRequestException;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.AiAnalysisRepository;
import com.apisentinel.repository.IncidentRepository;
import com.apisentinel.repository.MonitoringResultRepository;
import com.apisentinel.security.SecurityUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AiAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AiAnalysisService.class);

    private static final String GEMINI_API_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s";

    private final AiAnalysisRepository aiAnalysisRepository;
    private final IncidentRepository incidentRepository;
    private final MonitoringResultRepository monitoringResultRepository;
    private final SecurityUtils securityUtils;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${app.ai.provider:ollama}")
    private String aiProvider;

    @Value("${app.ai.ollama-url:http://localhost:11434}")
    private String ollamaUrl;

    @Value("${app.ai.ollama-model:llama3:8b}")
    private String ollamaModel;

    @Value("${app.ai.gemini-api-key:}")
    private String geminiApiKey;

    @Value("${app.ai.model:gemini-4-hydrogen}")
    private String geminiModel;

    @Value("${app.ai.enabled:true}")
    private boolean aiEnabled;

    public AiAnalysisService(AiAnalysisRepository aiAnalysisRepository,
            IncidentRepository incidentRepository,
            MonitoringResultRepository monitoringResultRepository,
            SecurityUtils securityUtils,
            ObjectMapper objectMapper) {
        this.aiAnalysisRepository = aiAnalysisRepository;
        this.incidentRepository = incidentRepository;
        this.monitoringResultRepository = monitoringResultRepository;
        this.securityUtils = securityUtils;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    /**
     * Returns cached analysis if one exists, otherwise returns null.
     */
    @Transactional(readOnly = true)
    public AiAnalysisResponse getCachedAnalysis(UUID incidentId) {
        Incident incident = findIncident(incidentId);
        return aiAnalysisRepository.findByIncident(incident)
                .map(a -> toResponse(a, true))
                .orElse(null);
    }

    /**
     * Generates a fresh AI root cause analysis for the incident (overwrites any
     * cached result).
     */
    @Transactional
    public AiAnalysisResponse generateAnalysis(UUID incidentId) {
        if (!aiEnabled) {
            throw new BadRequestException("AI analysis is disabled. Set app.ai.enabled=true in application.yml.");
        }

        boolean useOllama = "ollama".equalsIgnoreCase(aiProvider);
        if (!useOllama && (geminiApiKey == null || geminiApiKey.isBlank())) {
            throw new BadRequestException(
                    "Gemini API key is not configured. Set GEMINI_API_KEY or app.ai.gemini-api-key in application.yml.");
        }

        Incident incident = findIncident(incidentId);
        MonitoredApi api = incident.getApi();

        List<MonitoringResult> recentResults = monitoringResultRepository
                .findByApiIdOrderByCheckedAtDesc(api.getId(), PageRequest.of(0, 10, Sort.by("checkedAt").descending()))
                .getContent();

        String prompt = buildPrompt(incident, api, recentResults);

        String rawJson;
        if (useOllama) {
            log.info("Calling local Ollama ({}) for incident {} ({})", ollamaModel, incident.getIncidentCode(), incidentId);
            rawJson = callOllamaApi(prompt);
        } else {
            log.info("Calling Gemini API ({}) for incident {} ({})", geminiModel, incident.getIncidentCode(), incidentId);
            rawJson = callGeminiApi(prompt);
        }

        AiAnalysis analysis = parseAndPersist(incident, rawJson);
        return toResponse(analysis, false);
    }

    private String buildPrompt(Incident incident, MonitoredApi api, List<MonitoringResult> results) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String safeUrl = sanitizeUrl(api.getEndpointUrl());

        String statusCodes = results.stream()
                .map(r -> r.getHttpStatusCode() != null ? String.valueOf(r.getHttpStatusCode()) : "null")
                .collect(Collectors.joining(", "));

        String responseTimes = results.stream()
                .map(r -> r.getResponseTimeMs() + "ms")
                .collect(Collectors.joining(", "));

        String errorMessages = results.stream()
                .filter(r -> r.getErrorMessage() != null && !r.getErrorMessage().isBlank())
                .map(MonitoringResult::getErrorMessage)
                .distinct()
                .limit(3)
                .collect(Collectors.joining(" | "));

        long failCount = results.stream()
                .filter(r -> r.getHttpStatusCode() == null || r.getHttpStatusCode() >= 400)
                .count();

        return """
                You are an expert API reliability engineer and SRE. Analyze the following API incident and return a structured JSON response.

                ## Incident Context
                - Incident Code: %s
                - API Name: %s
                - Endpoint: %s %s
                - Expected HTTP Status: %d
                - Severity: %s
                - Incident Created: %s
                - Consecutive Failures: %d
                - Incident Description: %s

                ## Recent Health Check Data (last %d checks, most recent first)
                - HTTP Status Codes: [%s]
                - Response Times: [%s]
                - Error Messages: %s
                - Failed Checks: %d out of %d

                ## Resolution Context
                %s

                ## Instructions
                Based on this data, provide a JSON response with EXACTLY this structure (no markdown, no extra text, just valid JSON):
                {
                  "likelyCause": "A clear, specific 1-2 sentence explanation of the most probable root cause",
                  "confidence": "HIGH",
                  "causeCategory": "SERVER",
                  "troubleshootingSteps": [
                    "Step 1: ...",
                    "Step 2: ...",
                    "Step 3: ...",
                    "Step 4: ..."
                  ],
                  "preventionTips": [
                    "Tip 1: ...",
                    "Tip 2: ..."
                  ],
                  "estimatedResolutionTime": "15-30 minutes"
                }

                Rules:
                - confidence must be one of: HIGH, MEDIUM, LOW
                - causeCategory must be one of: NETWORK, SERVER, TIMEOUT, AUTH, RATE_LIMIT, DATABASE, DEPLOY, DNS, SSL, UNKNOWN
                - troubleshootingSteps must have 4-6 specific, actionable items
                - preventionTips must have 2-4 items
                - estimatedResolutionTime should be a human-readable range like "5-10 minutes" or "1-2 hours"
                - Base your analysis on the actual HTTP status codes and error messages provided
                - Return ONLY valid JSON, no preamble or explanation outside the JSON object
                """
                .formatted(
                        incident.getIncidentCode(),
                        api.getName(),
                        api.getHttpMethod(),
                        safeUrl,
                        api.getExpectedStatus() != null ? api.getExpectedStatus() : 200,
                        incident.getSeverity(),
                        incident.getCreatedAt() != null ? incident.getCreatedAt().format(fmt) : "Unknown",
                        api.getConsecutiveFailures() != null ? api.getConsecutiveFailures() : 0,
                        incident.getDescription() != null ? incident.getDescription() : "N/A",
                        results.size(),
                        statusCodes.isEmpty() ? "no data" : statusCodes,
                        responseTimes.isEmpty() ? "no data" : responseTimes,
                        errorMessages.isEmpty() ? "none recorded" : errorMessages,
                        failCount,
                        results.size(),
                        incident.getResolutionNote() != null
                                ? "Resolution Note: " + incident.getResolutionNote()
                                : "Incident is currently OPEN — not yet resolved.");
    }

    private String callOllamaApi(String prompt) {
        try {
            String requestBody = """
                    {
                      "model": %s,
                      "prompt": %s,
                      "format": "json",
                      "stream": false,
                      "keep_alive": "10m",
                      "options": {
                        "temperature": 0.3
                      }
                    }
                    """.formatted(
                        objectMapper.writeValueAsString(ollamaModel.trim()),
                        objectMapper.writeValueAsString(prompt));

            String baseUrl = ollamaUrl.trim().replaceAll("/+$", "");
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/generate"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(180))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = null;
            for (int attempt = 1; attempt <= 2; attempt++) {
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    break;
                }
                if (response.statusCode() == 500 && attempt < 2) {
                    log.warn("Ollama returned 500 (attempt {}/2), retrying...", attempt);
                    Thread.sleep(2000);
                    continue;
                }
                break;
            }

            if (response.statusCode() != 200) {
                log.error("Ollama API error {}: {}", response.statusCode(), response.body());
                String detail = response.body();
                try {
                    String errField = objectMapper.readTree(response.body()).path("error").asText();
                    if (errField != null && !errField.isBlank()) {
                        detail = errField;
                    }
                } catch (Exception ignored) {}
                throw new BadRequestException("Ollama error (" + response.statusCode() + "): " + detail);
            }

            JsonNode root = objectMapper.readTree(response.body());
            String text = root.path("response").asText();

            if (text == null || text.isBlank()) {
                throw new BadRequestException("Ollama returned an empty response. Please try again.");
            }

            return text.trim();

        } catch (BadRequestException e) {
            throw e;
        } catch (java.net.ConnectException e) {
            log.error("Could not connect to Ollama at {}", ollamaUrl, e);
            throw new BadRequestException("Could not connect to local Ollama at " + ollamaUrl +
                    ". Please ensure Ollama is running.");
        } catch (Exception e) {
            log.error("Failed to call local Ollama API", e);
            throw new BadRequestException("Failed to reach local Ollama: " + e.getMessage());
        }
    }

    private String callGeminiApi(String prompt) {
        try {
            String requestBody = """
                    {
                      "contents": [
                        {
                          "parts": [
                            { "text": %s }
                          ]
                        }
                      ],
                      "generationConfig": {
                        "temperature": 0.3,
                        "maxOutputTokens": 1024,
                        "responseMimeType": "application/json"
                      }
                    }
                    """.formatted(objectMapper.writeValueAsString(prompt));

            String url = String.format(GEMINI_API_BASE_URL, geminiModel.trim(), geminiApiKey.trim());
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = null;
            int maxAttempts = 3;
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    break;
                }
                if ((response.statusCode() == 503 || response.statusCode() == 429) && attempt < maxAttempts) {
                    log.warn("Gemini API temporary error {} (attempt {}/{}), retrying...",
                            response.statusCode(), attempt, maxAttempts);
                    Thread.sleep(1500L * attempt);
                    continue;
                }
                break;
            }

            if (response.statusCode() == 503) {
                log.error("Gemini API error 503: {}", response.body());
                throw new BadRequestException("Gemini AI is temporarily experiencing high demand (503). Please try again in a few seconds.");
            }
            if (response.statusCode() != 200) {
                log.error("Gemini API error {}: {}", response.statusCode(), response.body());
                throw new BadRequestException("Gemini API returned error " + response.statusCode() +
                        ". Check your API key and quota.");
            }

            JsonNode root = objectMapper.readTree(response.body());
            String text = root.at("/candidates/0/content/parts/0/text").asText();

            if (text == null || text.isBlank()) {
                throw new BadRequestException("Gemini returned an empty response. Please try again.");
            }

            return text.trim();

        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to call Gemini API", e);
            throw new BadRequestException("Failed to reach Gemini API: " + e.getMessage());
        }
    }

    private AiAnalysis parseAndPersist(Incident incident, String rawJson) {
        try {
            String cleaned = rawJson
                    .replaceAll("(?s)^```json\\s*", "")
                    .replaceAll("(?s)```\\s*$", "")
                    .trim();

            JsonNode node = objectMapper.readTree(cleaned);

            AiAnalysis analysis = aiAnalysisRepository.findByIncident(incident)
                    .orElseGet(AiAnalysis::new);
            analysis.setIncident(incident);
            analysis.setLikelyCause(node.path("likelyCause").asText("Could not determine root cause."));
            analysis.setConfidence(node.path("confidence").asText("LOW"));
            analysis.setCauseCategory(node.path("causeCategory").asText("UNKNOWN"));
            analysis.setRawGeminiResponse(rawJson);
            analysis.setGeneratedAt(LocalDateTime.now());

            List<String> steps = new ArrayList<>();
            node.path("troubleshootingSteps").forEach(n -> steps.add(n.asText()));
            analysis.setTroubleshootingStepsJson(objectMapper.writeValueAsString(steps));

            List<String> tips = new ArrayList<>();
            node.path("preventionTips").forEach(n -> tips.add(n.asText()));
            analysis.setPreventionTipsJson(objectMapper.writeValueAsString(tips));

            analysis.setEstimatedResolutionTime(node.path("estimatedResolutionTime").asText("Unknown"));

            return aiAnalysisRepository.save(analysis);

        } catch (Exception e) {
            log.error("Failed to parse Gemini response: {}", rawJson, e);
            throw new BadRequestException("AI returned an unexpected response format. Please try again.");
        }
    }

    private Incident findIncident(UUID incidentId) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        return incidentRepository.findByIdAndApiOrganizationId(incidentId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + incidentId));
    }

    private AiAnalysisResponse toResponse(AiAnalysis a, boolean cached) {
        try {
            List<String> steps = new ArrayList<>();
            if (a.getTroubleshootingStepsJson() != null) {
                objectMapper.readTree(a.getTroubleshootingStepsJson())
                        .forEach(n -> steps.add(n.asText()));
            }

            List<String> tips = new ArrayList<>();
            if (a.getPreventionTipsJson() != null) {
                objectMapper.readTree(a.getPreventionTipsJson())
                        .forEach(n -> tips.add(n.asText()));
            }

            return new AiAnalysisResponse(
                    a.getIncident().getId().toString(),
                    a.getLikelyCause(),
                    a.getConfidence(),
                    a.getCauseCategory(),
                    steps,
                    tips,
                    a.getEstimatedResolutionTime(),
                    a.getGeneratedAt(),
                    cached);
        } catch (Exception e) {
            log.error("Failed to deserialize AiAnalysis to response", e);
            throw new BadRequestException("Failed to read cached analysis.");
        }
    }

    /** Remove query parameters and auth tokens from URLs before sending to AI */
    private String sanitizeUrl(String url) {
        if (url == null)
            return "unknown";
        try {
            URI uri = URI.create(url);
            String sanitized = uri.getScheme() + "://" + uri.getHost();
            if (uri.getPort() != -1)
                sanitized += ":" + uri.getPort();
            if (uri.getPath() != null)
                sanitized += uri.getPath();
            return sanitized;
        } catch (Exception e) {
            return url.replaceAll("\\?.*", "").replaceAll("token=[^&]*", "token=***");
        }
    }
}
