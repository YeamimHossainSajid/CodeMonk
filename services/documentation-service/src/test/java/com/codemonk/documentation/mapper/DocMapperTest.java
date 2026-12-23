package com.codemonk.documentation.mapper;

import com.codemonk.documentation.domain.DocType;
import com.codemonk.documentation.domain.DocumentationEntity;
import com.codemonk.documentation.dto.DocResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocMapperTest {

    private DocMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new DocMapper();
    }

    private static DocumentationEntity entity(Long id, String docType) {
        DocumentationEntity entity = new DocumentationEntity(
                "repo-123", docType, "Arch Doc", "# Overview", "GENERATED");
        entity.setId(id);
        return entity;
    }

    @Test
    void shouldMapEntityToResponse() {
        DocResponse response = mapper.toResponse(entity(42L, "ARCHITECTURE"));

        assertAll(
                () -> assertEquals("42", response.id()),
                () -> assertEquals("repo-123", response.repositoryId()),
                () -> assertEquals(DocType.ARCHITECTURE, response.docType()),
                () -> assertEquals("Arch Doc", response.title()),
                () -> assertEquals("# Overview", response.markdownContent()),
                () -> assertEquals("GENERATED", response.status()));
    }

    @Test
    void shouldLeaveCreatedAtNullBecauseEntityHasNoCreatedAtField() {
        assertNull(mapper.toResponse(entity(1L, "API_OVERVIEW")).createdAt());
    }

    @Test
    void shouldThrowWhenEntityIsNull() {
        assertThrows(NullPointerException.class, () -> mapper.toResponse(null));
    }

    @Test
    void shouldThrowWhenEntityIdIsNullBecauseResponseRequiresAnId() {
        assertThrows(NullPointerException.class, () -> mapper.toResponse(entity(null, "ARCHITECTURE")));
    }

    @Test
    void shouldThrowWhenEntityDocTypeIsNull() {
        assertThrows(NullPointerException.class, () -> mapper.toResponse(entity(1L, null)));
    }

    @Test
    void shouldThrowWhenEntityDocTypeIsUnknown() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> mapper.toResponse(entity(1L, "UNKNOWN_TYPE")));

        assertTrue(ex.getMessage().contains("UNKNOWN_TYPE"));
    }

    @Test
    void shouldMapResponseToEntity() {
        DocResponse response = new DocResponse(
                "7", "repo-456", DocType.COMPONENT_SUMMARY, "Summary", "# Markdown", "COMPLETED", Instant.now());

        DocumentationEntity entity = mapper.toEntity(response);

        assertAll(
                () -> assertEquals(7L, entity.getId()),
                () -> assertEquals("repo-456", entity.getRepositoryId()),
                () -> assertEquals("COMPONENT_SUMMARY", entity.getDocType()),
                () -> assertEquals("Summary", entity.getTitle()),
                () -> assertEquals("# Markdown", entity.getMarkdownContent()),
                () -> assertEquals("COMPLETED", entity.getStatus()));
    }

    @Test
    void shouldThrowWhenResponseIsNull() {
        assertThrows(NullPointerException.class, () -> mapper.toEntity(null));
    }

    @Test
    void shouldThrowWhenResponseIdIsNotNumeric() {
        DocResponse response = new DocResponse(
                "doc-1", "repo-456", DocType.DEPENDENCY_GRAPH, "Title", "Content", "COMPLETED", Instant.now());

        assertThrows(NumberFormatException.class, () -> mapper.toEntity(response));
    }

    @Test
    void shouldRoundTripEntityThroughResponse() {
        DocumentationEntity original = entity(99L, "DEPENDENCY_GRAPH");

        DocumentationEntity roundTripped = mapper.toEntity(mapper.toResponse(original));

        assertAll(
                () -> assertEquals(original.getId(), roundTripped.getId()),
                () -> assertEquals(original.getRepositoryId(), roundTripped.getRepositoryId()),
                () -> assertEquals(original.getDocType(), roundTripped.getDocType()),
                () -> assertEquals(original.getTitle(), roundTripped.getTitle()),
                () -> assertEquals(original.getMarkdownContent(), roundTripped.getMarkdownContent()),
                () -> assertEquals(original.getStatus(), roundTripped.getStatus()));
    }
}
