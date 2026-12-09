package com.apisentinel;

import com.apisentinel.dto.incident.IncidentResponse;
import com.apisentinel.entity.*;
import com.apisentinel.repository.IncidentCommentRepository;
import com.apisentinel.repository.IncidentEventRepository;
import com.apisentinel.repository.IncidentRepository;
import com.apisentinel.repository.UserRepository;
import com.apisentinel.security.SecurityUtils;
import com.apisentinel.service.IncidentService;
import com.apisentinel.service.NotificationService;
import com.apisentinel.websocket.WebSocketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;

import java.util.*;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class IncidentServiceTest {

    private boolean savedIncidentCalled = false;
    private boolean resolvedNotified = false;
    private Incident lastSavedIncident = null;

    private IncidentService incidentService;

    @BeforeEach
    void setUp() {
        savedIncidentCalled = false;
        resolvedNotified = false;
        lastSavedIncident = null;
    }

    @Test
    @DisplayName("Scenario 9: Duplicate incident prevention skips creation if an active incident already exists")
    void testDuplicateIncidentPrevention() {
        MonitoredApi api = new MonitoredApi();
        api.setId(UUID.randomUUID());
        api.setName("Checkout Service");

        Incident existingOpen = new Incident();
        existingOpen.setIncidentCode("INC-1001");
        existingOpen.setStatus(IncidentStatus.OPEN);

        IncidentRepository fakeRepo = new FakeIncidentRepo() {
            @Override
            public Optional<Incident> findFirstByApiIdAndStatusIn(UUID apiId, List<IncidentStatus> statuses) {
                return Optional.of(existingOpen); // active incident already exists!
            }

            @Override
            public <S extends Incident> S save(S entity) {
                savedIncidentCalled = true;
                return entity;
            }
        };

        IncidentService service = new IncidentService(fakeRepo, null, null, null, null, null, null);
        service.createAutomaticIncident(api, "API is DOWN", "500 Error", IncidentSeverity.CRITICAL);

        assertFalse(savedIncidentCalled, "Should NOT save duplicate incident when one is already active");
    }

    @Test
    @DisplayName("Scenario 11: Incident manual resolution sets status to RESOLVED and records resolution note")
    void testIncidentManualResolution() {
        UUID orgId = UUID.randomUUID();
        UUID incidentId = UUID.randomUUID();

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName("Lead DevOps");

        MonitoredApi api = new MonitoredApi();
        api.setId(UUID.randomUUID());
        api.setName("Database Proxy");
        api.setEndpointUrl("https://db-proxy.internal/health");

        Incident incident = new Incident();
        incident.setId(incidentId);
        incident.setIncidentCode("INC-5521");
        incident.setApi(api);
        incident.setStatus(IncidentStatus.INVESTIGATING);

        IncidentRepository fakeRepo = new FakeIncidentRepo() {
            @Override
            public Optional<Incident> findByIdAndApiOrganizationId(UUID id, UUID organizationId) {
                return Optional.of(incident);
            }

            @Override
            public <S extends Incident> S save(S entity) {
                lastSavedIncident = entity;
                return entity;
            }
        };

        IncidentEventRepository fakeEventRepo = new FakeEventRepo() {
            @Override
            public <S extends IncidentEvent> S save(S entity) {
                return entity;
            }
        };

        SecurityUtils fakeSecurityUtils = new SecurityUtils(null) {
            @Override public UUID getCurrentOrganizationId() { return orgId; }
            @Override public User getCurrentUser() { return user; }
        };

        NotificationService fakeNotificationService = new NotificationService(null, null, null, null, null, null) {
            @Override
            public void notifyIncidentResolved(Incident inc) {
                resolvedNotified = true;
            }
        };

        WebSocketService fakeWebSocket = new WebSocketService(null) {
            @Override public void broadcastIncidentUpdate(Object update) {}
        };

        IncidentService service = new IncidentService(
                fakeRepo,
                null,
                fakeEventRepo,
                null,
                fakeSecurityUtils,
                fakeNotificationService,
                fakeWebSocket
        );

        IncidentResponse response = service.resolveIncident(incidentId, "Restarted failing pod and cleared buffer cache.");

        assertEquals(IncidentStatus.RESOLVED, response.getStatus());
        assertEquals("Restarted failing pod and cleared buffer cache.", response.getResolutionNote());
        assertNotNull(lastSavedIncident.getResolvedAt());
        assertTrue(resolvedNotified, "Must notify members that incident has been resolved");
    }

    // Stubs
    static class FakeIncidentRepo implements IncidentRepository {
        @Override public List<Incident> findByApiOrganizationIdOrderByCreatedAtDesc(UUID organizationId) { return List.of(); }
        @Override public List<Incident> findByApiIdOrderByCreatedAtDesc(UUID apiId) { return List.of(); }
        @Override public List<Incident> findTop3ByApiOrganizationIdOrderByCreatedAtDesc(UUID organizationId) { return List.of(); }
        @Override public Optional<Incident> findByIdAndApiOrganizationId(UUID id, UUID organizationId) { return Optional.empty(); }
        @Override public Optional<Incident> findFirstByApiIdAndStatusIn(UUID apiId, List<IncidentStatus> statuses) { return Optional.empty(); }
        @Override public long countByApiOrganizationIdAndStatus(UUID organizationId, IncidentStatus status) { return 0; }
        @Override public long countByApiOrganizationIdAndSeverity(UUID organizationId, IncidentSeverity severity) { return 0; }
        @Override public List<Incident> searchIncidents(UUID orgId, IncidentStatus status, IncidentSeverity severity, String keyword) { return List.of(); }
        @Override public void flush() {}
        @Override public <S extends Incident> S saveAndFlush(S entity) { return entity; }
        @Override public <S extends Incident> List<S> saveAllAndFlush(Iterable<S> entities) { return List.of(); }
        @Override public void deleteAllInBatch(Iterable<Incident> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<UUID> uuids) {}
        @Override public void deleteAllInBatch() {}
        @Override public Incident getOne(UUID uuid) { return null; }
        @Override public Incident getById(UUID uuid) { return null; }
        @Override public Incident getReferenceById(UUID uuid) { return null; }
        @Override public <S extends Incident> Optional<S> findOne(Example<S> example) { return Optional.empty(); }
        @Override public <S extends Incident> List<S> findAll(Example<S> example) { return List.of(); }
        @Override public <S extends Incident> List<S> findAll(Example<S> example, Sort sort) { return List.of(); }
        @Override public <S extends Incident> Page<S> findAll(Example<S> example, Pageable pageable) { return Page.empty(); }
        @Override public <S extends Incident> long count(Example<S> example) { return 0; }
        @Override public <S extends Incident> boolean exists(Example<S> example) { return false; }
        @Override public <S extends Incident, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public <S extends Incident> S save(S entity) { return entity; }
        @Override public <S extends Incident> List<S> saveAll(Iterable<S> entities) { return List.of(); }
        @Override public Optional<Incident> findById(UUID uuid) { return Optional.empty(); }
        @Override public boolean existsById(UUID uuid) { return false; }
        @Override public List<Incident> findAll() { return List.of(); }
        @Override public List<Incident> findAllById(Iterable<UUID> uuids) { return List.of(); }
        @Override public long count() { return 0; }
        @Override public void deleteById(UUID uuid) {}
        @Override public void delete(Incident entity) {}
        @Override public void deleteAllById(Iterable<? extends UUID> uuids) {}
        @Override public void deleteAll(Iterable<? extends Incident> entities) {}
        @Override public void deleteAll() {}
        @Override public List<Incident> findAll(Sort sort) { return List.of(); }
        @Override public Page<Incident> findAll(Pageable pageable) { return Page.empty(); }
    }

    static class FakeEventRepo implements IncidentEventRepository {
        @Override public List<IncidentEvent> findByIncidentIdOrderByCreatedAtAsc(UUID incidentId) { return List.of(); }
        @Override public void deleteByIncidentId(UUID incidentId) {}
        @Override public void flush() {}
        @Override public <S extends IncidentEvent> S saveAndFlush(S entity) { return entity; }
        @Override public <S extends IncidentEvent> List<S> saveAllAndFlush(Iterable<S> entities) { return List.of(); }
        @Override public void deleteAllInBatch(Iterable<IncidentEvent> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<UUID> uuids) {}
        @Override public void deleteAllInBatch() {}
        @Override public IncidentEvent getOne(UUID uuid) { return null; }
        @Override public IncidentEvent getById(UUID uuid) { return null; }
        @Override public IncidentEvent getReferenceById(UUID uuid) { return null; }
        @Override public <S extends IncidentEvent> Optional<S> findOne(Example<S> example) { return Optional.empty(); }
        @Override public <S extends IncidentEvent> List<S> findAll(Example<S> example) { return List.of(); }
        @Override public <S extends IncidentEvent> List<S> findAll(Example<S> example, Sort sort) { return List.of(); }
        @Override public <S extends IncidentEvent> Page<S> findAll(Example<S> example, Pageable pageable) { return Page.empty(); }
        @Override public <S extends IncidentEvent> long count(Example<S> example) { return 0; }
        @Override public <S extends IncidentEvent> boolean exists(Example<S> example) { return false; }
        @Override public <S extends IncidentEvent, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public <S extends IncidentEvent> S save(S entity) { return entity; }
        @Override public <S extends IncidentEvent> List<S> saveAll(Iterable<S> entities) { return List.of(); }
        @Override public Optional<IncidentEvent> findById(UUID uuid) { return Optional.empty(); }
        @Override public boolean existsById(UUID uuid) { return false; }
        @Override public List<IncidentEvent> findAll() { return List.of(); }
        @Override public List<IncidentEvent> findAllById(Iterable<UUID> uuids) { return List.of(); }
        @Override public long count() { return 0; }
        @Override public void deleteById(UUID uuid) {}
        @Override public void delete(IncidentEvent entity) {}
        @Override public void deleteAllById(Iterable<? extends UUID> uuids) {}
        @Override public void deleteAll(Iterable<? extends IncidentEvent> entities) {}
        @Override public void deleteAll() {}
        @Override public List<IncidentEvent> findAll(Sort sort) { return List.of(); }
        @Override public Page<IncidentEvent> findAll(Pageable pageable) { return Page.empty(); }
    }
}
