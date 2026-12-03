package com.apisentinel.service;

import com.apisentinel.dto.monitor.MonitorResponse;
import com.apisentinel.dto.monitor.TestMonitorResponse;
import com.apisentinel.entity.*;
import com.apisentinel.repository.MonitoredApiRepository;
import com.apisentinel.repository.MonitoringResultRepository;
import com.apisentinel.security.SSRFValidator;
import com.apisentinel.websocket.WebSocketService;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class MonitoringEngineService {

    private static final Logger log = LoggerFactory.getLogger(MonitoringEngineService.class);

    private final MonitoredApiRepository apiRepository;
    private final MonitoringResultRepository resultRepository;
    private final IncidentService incidentService;
    private final WebSocketService webSocketService;
    private final SSRFValidator ssrfValidator;

    public MonitoringEngineService(MonitoredApiRepository apiRepository,
                                   MonitoringResultRepository resultRepository,
                                   IncidentService incidentService,
                                   WebSocketService webSocketService,
                                   SSRFValidator ssrfValidator) {
        this.apiRepository = apiRepository;
        this.resultRepository = resultRepository;
        this.incidentService = incidentService;
        this.webSocketService = webSocketService;
        this.ssrfValidator = ssrfValidator;
    }

    public void executeProbe(MonitoredApi api) {
        log.debug("Executing scheduled health probe for API: '{}' ({})", api.getName(), api.getEndpointUrl());

        TestMonitorResponse probeResult = runHttpCheck(
                api.getEndpointUrl(),
                api.getHttpMethod(),
                api.getExpectedStatus(),
                api.getTimeoutSeconds(),
                api.getLatencyThreshold(),
                api.getExpectedKeyword(),
                api.getHeaders(),
                api.getRequestBody(),
                api.getAuthenticationType(),
                api.getEncryptedCredentials()
        );

        saveProbeResultAndEvaluate(api, probeResult);
    }

    @Transactional
    public void saveProbeResultAndEvaluate(MonitoredApi api, TestMonitorResponse probe) {
        LocalDateTime now = LocalDateTime.now();

        // 1. Record Monitoring Result
        MonitoringResult result = new MonitoringResult();
        result.setApi(api);
        result.setStatus(probe.getStatus());
        result.setHttpStatusCode(probe.getHttpStatusCode());
        result.setResponseTimeMs(probe.getResponseTimeMs());
        result.setErrorMessage(probe.getMessage());
        result.setValidationPassed(probe.getValidationPassed());
        result.setCheckedAt(now);
        resultRepository.save(result);

        // 2. Update MonitoredApi state
        api.setLastChecked(now);
        api.setLastResponseTimeMs(probe.getResponseTimeMs());
        api.setCurrentStatus(probe.getStatus());

        if (probe.getStatus() == ApiStatus.DOWN) {
            api.setConsecutiveFailures(api.getConsecutiveFailures() + 1);
            if (api.getConsecutiveFailures() >= 3) {
                String title = String.format("API '%s' is DOWN (%s)", api.getName(), probe.getMessage());
                String description = String.format("API failed consecutive health checks. Status Code: %s, Error: %s",
                        probe.getHttpStatusCode() != null ? probe.getHttpStatusCode() : "N/A",
                        probe.getMessage());

                IncidentSeverity severity = IncidentSeverity.CRITICAL;
                if (probe.getHttpStatusCode() != null && probe.getHttpStatusCode() == 404) {
                    severity = IncidentSeverity.HIGH;
                }
                incidentService.createAutomaticIncident(api, title, description, severity);
            }
        } else {
            if (api.getConsecutiveFailures() > 0) {
                api.setConsecutiveFailures(0);
                incidentService.autoResolveIncident(api);
            }
        }

        apiRepository.save(api);

        // 3. Broadcast real-time update using clean DTO
        MonitorResponse dto = MonitorResponse.builder()
                .id(api.getId())
                .name(api.getName())
                .endpointUrl(api.getEndpointUrl())
                .httpMethod(api.getHttpMethod())
                .expectedStatus(api.getExpectedStatus())
                .intervalSeconds(api.getIntervalSeconds())
                .timeoutSeconds(api.getTimeoutSeconds())
                .latencyThreshold(api.getLatencyThreshold())
                .expectedKeyword(api.getExpectedKeyword())
                .headers(api.getHeaders())
                .requestBody(api.getRequestBody())
                .authenticationType(api.getAuthenticationType())
                .currentStatus(api.getCurrentStatus())
                .consecutiveFailures(api.getConsecutiveFailures())
                .isActive(api.getIsActive())
                .lastResponseTimeMs(api.getLastResponseTimeMs())
                .lastChecked(api.getLastChecked())
                .createdAt(api.getCreatedAt())
                .build();
        webSocketService.broadcastMonitorUpdate(dto);
    }

    public TestMonitorResponse runHttpCheck(
            String endpointUrl,
            HttpMethodType methodType,
            Integer expectedStatus,
            Integer timeoutSeconds,
            Integer latencyThreshold,
            String expectedKeyword,
            String headersJson,
            String requestBody,
            AuthType authType,
            String credentials
    ) {
        long startTime = System.currentTimeMillis();

        try {
            ssrfValidator.validateUrl(endpointUrl);

            int timeoutSec = (timeoutSeconds != null && timeoutSeconds > 0) ? timeoutSeconds : 5;

            HttpClient httpClient = HttpClient.create()
                    .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, timeoutSec * 1000)
                    .responseTimeout(Duration.ofSeconds(timeoutSec))
                    .doOnConnected(conn -> conn
                            .addHandlerLast(new ReadTimeoutHandler(timeoutSec, TimeUnit.SECONDS))
                            .addHandlerLast(new WriteTimeoutHandler(timeoutSec, TimeUnit.SECONDS)));

            WebClient client = WebClient.builder()
                    .clientConnector(new ReactorClientHttpConnector(httpClient))
                    .build();

            HttpMethod method = HttpMethod.valueOf(methodType.name());

            WebClient.RequestBodySpec requestSpec = client.method(method)
                    .uri(endpointUrl)
                    .header(HttpHeaders.USER_AGENT, "APISentinel-Monitor/1.0");

            if (authType == AuthType.BEARER_TOKEN && credentials != null && !credentials.isBlank()) {
                requestSpec.header(HttpHeaders.AUTHORIZATION, "Bearer " + credentials);
            } else if (authType == AuthType.API_KEY && credentials != null && !credentials.isBlank()) {
                requestSpec.header("X-API-Key", credentials);
            }

            if (requestBody != null && !requestBody.isBlank() && (method == HttpMethod.POST || method == HttpMethod.PUT || method == HttpMethod.PATCH)) {
                requestSpec.header(HttpHeaders.CONTENT_TYPE, "application/json");
                requestSpec.bodyValue(requestBody);
            }

            long reqStart = System.currentTimeMillis();
            var responseEntity = requestSpec.retrieve()
                    .toEntity(String.class)
                    .block(Duration.ofSeconds(timeoutSec + 2));
            long latencyMs = System.currentTimeMillis() - reqStart;

            if (responseEntity == null) {
                return TestMonitorResponse.builder()
                        .status(ApiStatus.DOWN)
                        .httpStatusCode(null)
                        .responseTimeMs((int) (System.currentTimeMillis() - startTime))
                        .validationPassed(false)
                        .message("No response received from target host")
                        .build();
            }

            int statusCode = responseEntity.getStatusCode().value();
            String resBody = responseEntity.getBody();

            boolean statusMatches = (expectedStatus == null || statusCode == expectedStatus);
            boolean keywordMatches = (expectedKeyword == null || expectedKeyword.isBlank() ||
                    (resBody != null && resBody.contains(expectedKeyword)));

            if (!statusMatches) {
                return TestMonitorResponse.builder()
                        .status(ApiStatus.DOWN)
                        .httpStatusCode(statusCode)
                        .responseTimeMs((int) latencyMs)
                        .validationPassed(false)
                        .message("Unexpected HTTP status code: " + statusCode + " (expected: " + expectedStatus + ")")
                        .build();
            }

            if (!keywordMatches) {
                return TestMonitorResponse.builder()
                        .status(ApiStatus.DOWN)
                        .httpStatusCode(statusCode)
                        .responseTimeMs((int) latencyMs)
                        .validationPassed(false)
                        .message("Expected keyword '" + expectedKeyword + "' not found in response body")
                        .build();
            }

            int threshold = (latencyThreshold != null && latencyThreshold > 0) ? latencyThreshold : 1000;
            if (latencyMs > threshold) {
                return TestMonitorResponse.builder()
                        .status(ApiStatus.DEGRADED)
                        .httpStatusCode(statusCode)
                        .responseTimeMs((int) latencyMs)
                        .validationPassed(true)
                        .message("Response latency (" + latencyMs + "ms) exceeded threshold (" + threshold + "ms)")
                        .build();
            }

            return TestMonitorResponse.builder()
                    .status(ApiStatus.UP)
                    .httpStatusCode(statusCode)
                    .responseTimeMs((int) latencyMs)
                    .validationPassed(true)
                    .message("Health check OK (Status: " + statusCode + ", Latency: " + latencyMs + "ms)")
                    .build();

        } catch (Exception ex) {
            long elapsed = System.currentTimeMillis() - startTime;
            String msg = ex.getMessage();
            if (msg == null) msg = ex.getClass().getSimpleName();

            if (msg.contains("TimeoutException") || msg.contains("timeout")) {
                msg = "Connection timed out after " + timeoutSeconds + " seconds";
            }

            return TestMonitorResponse.builder()
                    .status(ApiStatus.DOWN)
                    .httpStatusCode(null)
                    .responseTimeMs((int) elapsed)
                    .validationPassed(false)
                    .message("Failure: " + msg)
                    .build();
        }
    }
}
