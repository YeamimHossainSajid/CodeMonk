package com.codemonk.documentation.mapper;

import com.codemonk.documentation.domain.DocType;
import com.codemonk.documentation.domain.DocumentationEntity;
import com.codemonk.documentation.dto.DocResponse;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Objects;

/**
 * Converts between {@link DocumentationEntity} and {@link DocResponse}.
 *
 * <p>The two types differ in a few places: the entity identifier is a {@link Long} while the
 * response exposes it as a {@link String}, the entity stores {@code docType} as a {@link String}
 * while the response uses the {@link DocType} enum, and the entity has no {@code createdAt} field,
 * so {@link #toResponse(DocumentationEntity)} leaves that value {@code null}.
 */
@Component
public class DocMapper {

    /**
     * Maps a persisted entity to its response representation.
     *
     * @param entity the entity to convert; must not be {@code null} and must already be persisted
     * @return the corresponding response, with a {@code null} {@code createdAt}
     * @throws NullPointerException     if {@code entity}, its id or its {@code docType} is {@code null}
     * @throws IllegalArgumentException if {@code docType} is not a known {@link DocType}
     */
    public DocResponse toResponse(DocumentationEntity entity) {

        Objects.requireNonNull(entity, "entity must not be null");
        Objects.requireNonNull(entity.getId(), "entity id must not be null");

        return new DocResponse(
                String.valueOf(entity.getId()),
                entity.getRepositoryId(),
                toDocType(entity.getDocType()),
                entity.getTitle(),
                entity.getMarkdownContent(),
                entity.getStatus(),
                null);
    }

    /**
     * Maps a response back to an entity, including its identifier.
     *
     * @param response the response to convert; must not be {@code null}
     * @return the corresponding entity
     * @throws NullPointerException  if {@code response} is {@code null}
     * @throws NumberFormatException if the response id is not a valid {@link Long}
     */
    public DocumentationEntity toEntity(DocResponse response) {

        Objects.requireNonNull(response, "response must not be null");

        DocumentationEntity entity = new DocumentationEntity(
                response.repositoryId(),
                response.docType().name(),
                response.title(),
                response.markdownContent(),
                response.status());
        entity.setId(Long.valueOf(response.id()));

        return entity;
    }

    private static DocType toDocType(String docType) {
        Objects.requireNonNull(docType, "entity docType must not be null");
        try {
            return DocType.valueOf(docType);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported docType '" + docType + "'; expected one of "
                    + Arrays.toString(DocType.values()), ex);
        }
    }
}
