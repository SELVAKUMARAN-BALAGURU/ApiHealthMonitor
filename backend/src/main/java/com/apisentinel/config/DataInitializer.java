package com.apisentinel.config;

import com.apisentinel.entity.*;
import com.apisentinel.repository.MonitoredApiRepository;
import com.apisentinel.repository.OrganizationRepository;
import com.apisentinel.repository.UserNotificationPreferenceRepository;
import com.apisentinel.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final MonitoredApiRepository apiRepository;
    private final UserNotificationPreferenceRepository preferenceRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${server.port:8080}")
    private int serverPort;

    public DataInitializer(UserRepository userRepository,
                           OrganizationRepository organizationRepository,
                           MonitoredApiRepository apiRepository,
                           UserNotificationPreferenceRepository preferenceRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.apiRepository = apiRepository;
        this.preferenceRepository = preferenceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Skipping initial data population.");
            return;
        }

        log.info("Seeding initial API Sentinel environment with demo organization, users, and monitors...");

        // 1. Create Organization
        Organization org = new Organization();
        org.setOrganizationName("Sentinel Core Engineering");
        org.setCreatedAt(LocalDateTime.now());
        org = organizationRepository.save(org);

        // 2. Create Admin User
        User admin = new User();
        admin.setFullName("Alex Chen");
        admin.setEmail("admin@apisentinel.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        admin.setOrganization(org);
        admin.setCreatedAt(LocalDateTime.now());
        admin = userRepository.save(admin);

        UserNotificationPreference adminPrefs = new UserNotificationPreference();
        adminPrefs.setUser(admin);
        adminPrefs.setEmailEnabled(true);
        adminPrefs.setIncidentAlerts(true);
        adminPrefs.setRecoveryAlerts(true);
        preferenceRepository.save(adminPrefs);

        // 3. Create Developer User
        User developer = new User();
        developer.setFullName("Sara Miller");
        developer.setEmail("developer@apisentinel.com");
        developer.setPassword(passwordEncoder.encode("dev123"));
        developer.setRole(Role.DEVELOPER);
        developer.setOrganization(org);
        developer.setCreatedAt(LocalDateTime.now());
        developer = userRepository.save(developer);

        UserNotificationPreference devPrefs = new UserNotificationPreference();
        devPrefs.setUser(developer);
        devPrefs.setEmailEnabled(true);
        devPrefs.setIncidentAlerts(true);
        devPrefs.setRecoveryAlerts(true);
        preferenceRepository.save(devPrefs);

        // 4. Seed Monitored APIs (Using local mock endpoints)
        String baseUrl = "http://localhost:" + serverPort;

        MonitoredApi api1 = new MonitoredApi();
        api1.setName("Auth & Token Service");
        api1.setEndpointUrl(baseUrl + "/health/normal");
        api1.setHttpMethod(HttpMethodType.GET);
        api1.setExpectedStatus(200);
        api1.setIntervalSeconds(15);
        api1.setTimeoutSeconds(5);
        api1.setLatencyThreshold(500);
        api1.setAuthenticationType(AuthType.NONE);
        api1.setCurrentStatus(ApiStatus.UP);
        api1.setConsecutiveFailures(0);
        api1.setIsActive(true);
        api1.setOrganization(org);
        api1.setCreatedBy(admin);
        api1.setCreatedAt(LocalDateTime.now());
        apiRepository.save(api1);

        MonitoredApi api2 = new MonitoredApi();
        api2.setName("Payment Gateway Engine");
        api2.setEndpointUrl(baseUrl + "/health/normal");
        api2.setHttpMethod(HttpMethodType.GET);
        api2.setExpectedStatus(200);
        api2.setIntervalSeconds(25);
        api2.setTimeoutSeconds(5);
        api2.setLatencyThreshold(400);
        api2.setAuthenticationType(AuthType.NONE);
        api2.setCurrentStatus(ApiStatus.UP);
        api2.setConsecutiveFailures(0);
        api2.setIsActive(true);
        api2.setOrganization(org);
        api2.setCreatedBy(admin);
        api2.setCreatedAt(LocalDateTime.now());
        apiRepository.save(api2);

        MonitoredApi api3 = new MonitoredApi();
        api3.setName("Notification Worker");
        api3.setEndpointUrl(baseUrl + "/health/slow");
        api3.setHttpMethod(HttpMethodType.GET);
        api3.setExpectedStatus(200);
        api3.setIntervalSeconds(20);
        api3.setTimeoutSeconds(5);
        api3.setLatencyThreshold(800);
        api3.setAuthenticationType(AuthType.NONE);
        api3.setCurrentStatus(ApiStatus.DEGRADED);
        api3.setConsecutiveFailures(0);
        api3.setIsActive(true);
        api3.setOrganization(org);
        api3.setCreatedBy(admin);
        api3.setCreatedAt(LocalDateTime.now());
        apiRepository.save(api3);

        MonitoredApi api4 = new MonitoredApi();
        api4.setName("Inventory Sync Service");
        api4.setEndpointUrl(baseUrl + "/health/error");
        api4.setHttpMethod(HttpMethodType.GET);
        api4.setExpectedStatus(200);
        api4.setIntervalSeconds(15);
        api4.setTimeoutSeconds(5);
        api4.setLatencyThreshold(1000);
        api4.setAuthenticationType(AuthType.NONE);
        api4.setCurrentStatus(ApiStatus.DOWN);
        api4.setConsecutiveFailures(3);
        api4.setIsActive(true);
        api4.setOrganization(org);
        api4.setCreatedBy(admin);
        api4.setCreatedAt(LocalDateTime.now());
        apiRepository.save(api4);

        log.info("API Sentinel demo environment initialized successfully!");
    }
}
