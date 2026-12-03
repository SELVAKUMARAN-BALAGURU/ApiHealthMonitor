package com.apisentinel.security;

import com.apisentinel.exception.SecurityValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.URI;

@Component
public class SSRFValidator {

    private static final Logger log = LoggerFactory.getLogger(SSRFValidator.class);

    @Value("${app.monitoring.ssrf-protection-enabled:true}")
    private boolean ssrfProtectionEnabled;

    public void validateUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new SecurityValidationException("Endpoint URL cannot be empty");
        }

        try {
            URI uri = new URI(rawUrl);
            String scheme = uri.getScheme();

            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                throw new SecurityValidationException("Only HTTP and HTTPS protocols are permitted");
            }

            String host = uri.getHost();
            if (host == null || host.isBlank()) {
                throw new SecurityValidationException("Invalid host in endpoint URL");
            }

            if (!ssrfProtectionEnabled) {
                return;
            }

            if (host.equalsIgnoreCase("localhost") || host.endsWith(".localhost") || host.equalsIgnoreCase("127.0.0.1") || host.equals("::1")) {
                throw new SecurityValidationException("Monitoring loopback and localhost addresses is prohibited");
            }

            if (host.equals("169.254.169.254") || host.equalsIgnoreCase("metadata.google.internal")) {
                throw new SecurityValidationException("Access to cloud metadata endpoints is prohibited");
            }

            InetAddress[] addresses = InetAddress.getAllByName(host);
            for (InetAddress addr : addresses) {
                if (addr.isLoopbackAddress() || addr.isSiteLocalAddress() || addr.isLinkLocalAddress() || addr.isAnyLocalAddress()) {
                    throw new SecurityValidationException("Endpoint resolves to a private or restricted network address: " + addr.getHostAddress());
                }
            }

        } catch (SecurityValidationException sve) {
            throw sve;
        } catch (Exception ex) {
            throw new SecurityValidationException("Failed to validate endpoint URL: " + ex.getMessage());
        }
    }
}
