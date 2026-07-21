package com.example.demo_s3.model;

import java.time.Instant;

public record UploadUrlResponse(
        String key,
        String url,
        Instant expiresAt
) {
}
