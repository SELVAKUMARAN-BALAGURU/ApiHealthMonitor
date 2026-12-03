package com.apisentinel.scheduler;

import com.apisentinel.entity.MonitoredApi;
import com.apisentinel.repository.MonitoredApiRepository;
import com.apisentinel.service.MonitoringEngineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

@Component
public class MonitoringScheduler {

    private static final Logger log = LoggerFactory.getLogger(MonitoringScheduler.class);

    private final MonitoredApiRepository apiRepository;
    private final MonitoringEngineService engineService;
    private final Executor taskExecutor;
    private final Set<UUID> inFlightMonitors = ConcurrentHashMap.newKeySet();

    public MonitoringScheduler(MonitoredApiRepository apiRepository,
                               MonitoringEngineService engineService,
                               Executor taskExecutor) {
        this.apiRepository = apiRepository;
        this.engineService = engineService;
        this.taskExecutor = taskExecutor;
    }

    @Scheduled(fixedDelay = 3000)
    public void scheduleDueChecks() {
        List<MonitoredApi> activeApis = apiRepository.findAllByIsActiveTrue();
        LocalDateTime now = LocalDateTime.now();

        for (MonitoredApi api : activeApis) {
            if (isDue(api, now) && inFlightMonitors.add(api.getId())) {
                taskExecutor.execute(() -> {
                    try {
                        engineService.executeProbe(api);
                    } catch (Exception e) {
                        log.error("Unhandled error executing probe for API {}: {}", api.getName(), e.getMessage(), e);
                    } finally {
                        inFlightMonitors.remove(api.getId());
                    }
                });
            }
        }
    }

    private boolean isDue(MonitoredApi api, LocalDateTime now) {
        if (api.getLastChecked() == null) {
            return true;
        }

        int interval = (api.getIntervalSeconds() != null && api.getIntervalSeconds() > 0)
                ? api.getIntervalSeconds()
                : 60;

        LocalDateTime nextDueTime = api.getLastChecked().plusSeconds(interval);
        return !now.isBefore(nextDueTime);
    }
}
