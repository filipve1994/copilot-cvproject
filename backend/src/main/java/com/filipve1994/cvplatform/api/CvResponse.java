package com.filipve1994.cvplatform.api;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;

public record CvResponse(Long id, long version, String slug, String name, boolean published, String layoutId, JsonNode data, Instant createdAt, Instant updatedAt, String shareUrl) {}
