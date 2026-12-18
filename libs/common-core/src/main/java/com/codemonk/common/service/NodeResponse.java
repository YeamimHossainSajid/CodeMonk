package com.codemonk.common.service;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NodeResponse(
        String id,
        String label,
        String entityType,
        String qualifiedName,
        String repositoryId) {

    public NodeResponse {
        id = normalize(id);
        label = normalize(label);
        entityType = normalize(entityType);
        qualifiedName = normalize(qualifiedName);
        repositoryId = normalize(repositoryId);
    }

    private static String normalize(String value) {
        return (value == null || value.isBlank()) ? "" : value.trim();
    }
}
