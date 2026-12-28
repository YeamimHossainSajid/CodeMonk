package com.codemonk.repository.service;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.codemonk.common.service.RelationshipEntity;

/**
 * Spring Data JPA repository for {@link RelationshipEntity}.
 */
@Repository
public interface RelationshipRepository extends JpaRepository<RelationshipEntity, Long> {

    /**
     * Finds all relationships that originate from the given graph node.
     *
     * @param sourceNodeId identifier of the source node
     * @return matching relationships, empty when none exist
     */
    List<RelationshipEntity> findBySourceNodeId(String sourceNodeId);

    /**
     * Finds all relationships that point to the given graph node.
     *
     * @param targetNodeId identifier of the target node
     * @return matching relationships, empty when none exist
     */
    List<RelationshipEntity> findByTargetNodeId(String targetNodeId);

    /**
     * Finds all relationships of the given type.
     *
     * @param type relationship type, for example {@code CALLS} or {@code IMPORTS}
     * @return matching relationships, empty when none exist
     */
    List<RelationshipEntity> findByType(String type);

    /**
     * Finds all relationships of the given type that originate from the given node.
     *
     * @param sourceNodeId identifier of the source node
     * @param type         relationship type
     * @return matching relationships, empty when none exist
     */
    List<RelationshipEntity> findBySourceNodeIdAndType(String sourceNodeId, String type);
}
