package com.cloudguard.user.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class InternalApiKeyService {

    private final String internalApiKey;

    public InternalApiKeyService(
            @Value("${app.internal.api-key}") String internalApiKey) {
        this.internalApiKey = internalApiKey;
    }

    public boolean isValid(String providedApiKey) {

        if (providedApiKey == null || providedApiKey.isBlank()) {
            return false;
        }

        return MessageDigest.isEqual(
                internalApiKey.getBytes(StandardCharsets.UTF_8),
                providedApiKey.getBytes(StandardCharsets.UTF_8)
        );
    }
}