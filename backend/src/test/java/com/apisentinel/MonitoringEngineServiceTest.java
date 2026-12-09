package com.apisentinel;

import com.apisentinel.dto.monitor.TestMonitorResponse;
import com.apisentinel.entity.*;
import com.apisentinel.repository.MonitoredApiRepository;
import com.apisentinel.repository.MonitoringResultRepository;
import com.apisentinel.security.SSRFValidator;
import com.apisentinel.service.IncidentService;
import com.apisentinel.service.MonitoringEngineService;
import com.apisentinel.websocket.WebSocketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class MonitoringEngineServiceTest {

    private boolean incidentTriggered = false;
    private boolean recoveryDetected = false;
    private MonitoredApi savedApi = null;
    private MonitoringResult savedResult = null;

    private MonitoringEngineService engineService;

    @BeforeEach
    void setUp() {
        incidentTriggered = false;
        recoveryDetected = false;
        savedApi = null;
        savedResult = null;

        MonitoredApiRepository fakeApiRepo = new FakeApiRepository() {
            @Override
            public <S extends MonitoredApi> S save(S entity) {
                savedApi = entity;
                return entity;
            }
        };

        MonitoringResultRepository fakeResultRepo = new FakeResultRepository() {
            @Override
            public <S extends MonitoringResult> S save(S entity) {
                savedResult = entity;
                return entity;
            }
        };

        IncidentService fakeIncidentService = new IncidentService(null, null, null, null, null, null, null) {
            @Override
            public void createAutomaticIncident(MonitoredApi api, String title, String description, IncidentSeverity severity) {
                incidentTriggered = true;
            }

            @Override
            public void autoResolveIncident(MonitoredApi api) {
                recoveryDetected = true;
            }
        };

        WebSocketService fakeWebSocket = new WebSocketService(null) {
            @Override
            public void broadcastMonitorUpdate(Object update) {}
        };

        SSRFValidator fakeSSRF = new SSRFValidator() {
            @Override
            public void validateUrl(String url) {}
        };

        engineService = new MonitoringEngineService(
                fakeApiRepo,
                fakeResultRepo,
                fakeIncidentService,
                fakeWebSocket,
                fakeSSRF
        );
    }

    @Test
    @DisplayName("Scenario 1: Evaluates successful health check and updates monitor status to UP")
    void testSuccessfulHealthCheckEvaluation() {
        MonitoredApi api = new MonitoredApi();
        api.setId(UUID.randomUUID());
        api.setName("Test Service");
        api.setConsecutiveFailures(0);

        TestMonitorResponse probe = TestMonitorResponse.builder()
                .status(ApiStatus.UP)
                .httpStatusCode(200)
                .responseTimeMs(120)
                .validationPassed(true)
                .message("Health check OK")
                .build();

        engineService.saveProbeResultAndEvaluate(api, probe);

        assertEquals(ApiStatus.UP, api.getCurrentStatus());
        assertEquals(120, api.getLastResponseTimeMs());
        assertEquals(0, api.getConsecutiveFailures());
        assertNotNull(savedResult);
        assertNotNull(savedApi);
    }

    @Test
    @DisplayName("Scenario 2 & 8: API failure increments consecutive failures and triggers incident at threshold 3")
    void testFailureIncrementsAndTriggersIncident() {
        MonitoredApi api = new MonitoredApi();
        api.setId(UUID.randomUUID());
        api.setName("Payment API");
        api.setConsecutiveFailures(2);

        TestMonitorResponse probe = TestMonitorResponse.builder()
                .status(ApiStatus.DOWN)
                .httpStatusCode(500)
                .responseTimeMs(350)
                .validationPassed(false)
                .message("Internal Server Error")
                .build();

        engineService.saveProbeResultAndEvaluate(api, probe);

        assertEquals(ApiStatus.DOWN, api.getCurrentStatus());
        assertEquals(3, api.getConsecutiveFailures());
        assertTrue(incidentTriggered, "Automated incident must be triggered on breach of consecutive failure threshold");
    }

    @Test
    @DisplayName("Scenario 6: Slow API response exceeding threshold transitions to DEGRADED")
    void testSlowResponseEvaluatedAsDegraded() {
        MonitoredApi api = new MonitoredApi();
        api.setId(UUID.randomUUID());
        api.setName("Slow Reporting Service");
        api.setLatencyThreshold(500);

        TestMonitorResponse probe = TestMonitorResponse.builder()
                .status(ApiStatus.DEGRADED)
                .httpStatusCode(200)
                .responseTimeMs(1450)
                .validationPassed(true)
                .message("Response latency (1450ms) exceeded threshold (500ms)")
                .build();

        engineService.saveProbeResultAndEvaluate(api, probe);

        assertEquals(ApiStatus.DEGRADED, api.getCurrentStatus());
        assertEquals(1450, api.getLastResponseTimeMs());
        assertNotNull(savedResult);
    }

    @Test
    @DisplayName("Scenario 10: Automatic recovery detection resolves open incident when API succeeds")
    void testRecoveryDetectionResolvesIncident() {
        MonitoredApi api = new MonitoredApi();
        api.setId(UUID.randomUUID());
        api.setName("Recovering API");
        api.setConsecutiveFailures(3);

        TestMonitorResponse probe = TestMonitorResponse.builder()
                .status(ApiStatus.UP)
                .httpStatusCode(200)
                .responseTimeMs(85)
                .validationPassed(true)
                .message("Health check OK")
                .build();

        engineService.saveProbeResultAndEvaluate(api, probe);

        assertEquals(ApiStatus.UP, api.getCurrentStatus());
        assertEquals(0, api.getConsecutiveFailures());
        assertTrue(recoveryDetected, "Auto-recovery must be triggered when a failing API returns UP");
    }

    // Stub Helpers
    static class FakeApiRepository implements MonitoredApiRepository {
        @Override public List<MonitoredApi> findByOrganizationId(UUID organizationId) { return List.of(); }
        @Override public List<MonitoredApi> findByOrganizationIdAndCurrentStatus(UUID organizationId, ApiStatus status) { return List.of(); }
        @Override public List<MonitoredApi> findByOrganizationIdAndIsActive(UUID organizationId, Boolean isActive) { return List.of(); }
        @Override public Optional<MonitoredApi> findByIdAndOrganizationId(UUID id, UUID organizationId) { return Optional.empty(); }
        @Override public List<MonitoredApi> findAllByIsActiveTrue() { return List.of(); }
        @Override public long countByOrganizationId(UUID organizationId) { return 0; }
        @Override public long countByOrganizationIdAndCurrentStatus(UUID organizationId, ApiStatus status) { return 0; }
        @Override public void flush() {}
        @Override public <S extends MonitoredApi> S saveAndFlush(S entity) { return entity; }
        @Override public <S extends MonitoredApi> List<S> saveAllAndFlush(Iterable<S> entities) { return List.of(); }
        @Override public void deleteAllInBatch(Iterable<MonitoredApi> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<UUID> uuids) {}
        @Override public void deleteAllInBatch() {}
        @Override public MonitoredApi getOne(UUID uuid) { return null; }
        @Override public MonitoredApi getById(UUID uuid) { return null; }
        @Override public MonitoredApi getReferenceById(UUID uuid) { return null; }
        @Override public <S extends MonitoredApi> Optional<S> findOne(Example<S> example) { return Optional.empty(); }
        @Override public <S extends MonitoredApi> List<S> findAll(Example<S> example) { return List.of(); }
        @Override public <S extends MonitoredApi> List<S> findAll(Example<S> example, Sort sort) { return List.of(); }
        @Override public <S extends MonitoredApi> Page<S> findAll(Example<S> example, Pageable pageable) { return Page.empty(); }
        @Override public <S extends MonitoredApi> long count(Example<S> example) { return 0; }
        @Override public <S extends MonitoredApi> boolean exists(Example<S> example) { return false; }
        @Override public <S extends MonitoredApi, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public <S extends MonitoredApi> S save(S entity) { return entity; }
        @Override public <S extends MonitoredApi> List<S> saveAll(Iterable<S> entities) { return List.of(); }
        @Override public Optional<MonitoredApi> findById(UUID uuid) { return Optional.empty(); }
        @Override public boolean existsById(UUID uuid) { return false; }
        @Override public List<MonitoredApi> findAll() { return List.of(); }
        @Override public List<MonitoredApi> findAllById(Iterable<UUID> uuids) { return List.of(); }
        @Override public long count() { return 0; }
        @Override public void deleteById(UUID uuid) {}
        @Override public void delete(MonitoredApi entity) {}
        @Override public void deleteAllById(Iterable<? extends UUID> uuids) {}
        @Override public void deleteAll(Iterable<? extends MonitoredApi> entities) {}
        @Override public void deleteAll() {}
        @Override public List<MonitoredApi> findAll(Sort sort) { return List.of(); }
        @Override public Page<MonitoredApi> findAll(Pageable pageable) { return Page.empty(); }
    }

    static class FakeResultRepository implements MonitoringResultRepository {
        @Override public Page<MonitoringResult> findByApiIdOrderByCheckedAtDesc(UUID apiId, Pageable pageable) { return Page.empty(); }
        @Override public List<MonitoringResult> findByApiIdAndCheckedAtAfterOrderByCheckedAtAsc(UUID apiId, LocalDateTime after) { return List.of(); }
        @Override public List<MonitoringResult> findTop30ByApiIdOrderByCheckedAtDesc(UUID apiId) { return List.of(); }
        @Override public long countByApiId(UUID apiId) { return 0; }
        @Override public long countByApiIdAndStatus(UUID apiId, ApiStatus status) { return 0; }
        @Override public List<MonitoringResult> findRecentResultsByOrg(UUID orgId, LocalDateTime since) { return List.of(); }
        @Override public Double getAvgResponseTime(UUID apiId, LocalDateTime since) { return 0.0; }
        @Override public Integer getMinResponseTime(UUID apiId, LocalDateTime since) { return 0; }
        @Override public Integer getMaxResponseTime(UUID apiId, LocalDateTime since) { return 0; }
        @Override public void deleteByApiId(UUID apiId) {}
        @Override public void flush() {}
        @Override public <S extends MonitoringResult> S saveAndFlush(S entity) { return entity; }
        @Override public <S extends MonitoringResult> List<S> saveAllAndFlush(Iterable<S> entities) { return List.of(); }
        @Override public void deleteAllInBatch(Iterable<MonitoringResult> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<Long> longs) {}
        @Override public void deleteAllInBatch() {}
        @Override public MonitoringResult getOne(Long aLong) { return null; }
        @Override public MonitoringResult getById(Long aLong) { return null; }
        @Override public MonitoringResult getReferenceById(Long aLong) { return null; }
        @Override public <S extends MonitoringResult> Optional<S> findOne(Example<S> example) { return Optional.empty(); }
        @Override public <S extends MonitoringResult> List<S> findAll(Example<S> example) { return List.of(); }
        @Override public <S extends MonitoringResult> List<S> findAll(Example<S> example, Sort sort) { return List.of(); }
        @Override public <S extends MonitoringResult> Page<S> findAll(Example<S> example, Pageable pageable) { return Page.empty(); }
        @Override public <S extends MonitoringResult> long count(Example<S> example) { return 0; }
        @Override public <S extends MonitoringResult> boolean exists(Example<S> example) { return false; }
        @Override public <S extends MonitoringResult, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public <S extends MonitoringResult> S save(S entity) { return entity; }
        @Override public <S extends MonitoringResult> List<S> saveAll(Iterable<S> entities) { return List.of(); }
        @Override public Optional<MonitoringResult> findById(Long aLong) { return Optional.empty(); }
        @Override public boolean existsById(Long aLong) { return false; }
        @Override public List<MonitoringResult> findAll() { return List.of(); }
        @Override public List<MonitoringResult> findAllById(Iterable<Long> longs) { return List.of(); }
        @Override public long count() { return 0; }
        @Override public void deleteById(Long aLong) {}
        @Override public void delete(MonitoringResult entity) {}
        @Override public void deleteAllById(Iterable<? extends Long> longs) {}
        @Override public void deleteAll(Iterable<? extends MonitoringResult> entities) {}
        @Override public void deleteAll() {}
        @Override public List<MonitoringResult> findAll(Sort sort) { return List.of(); }
        @Override public Page<MonitoringResult> findAll(Pageable pageable) { return Page.empty(); }
    }
}
