package com.filipve1994.cvplatform.api;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CvRequest(
    @NotBlank @Size(max = 200) String name,
    @Size(max = 100) @Pattern(regexp = "[a-zA-Z0-9-]*", message = "Use letters, numbers and hyphens only") String slug,
    boolean published,
    @NotBlank @Size(max = 80) String layoutId,
    @NotNull JsonNode data) {}
