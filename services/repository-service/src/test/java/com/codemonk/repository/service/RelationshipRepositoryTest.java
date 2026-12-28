package com.codemonk.repository.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.codemonk.common.service.RelationshipEntity;

@DataJpaTest
@ActiveProfiles("test")
class RelationshipRepositoryTest {

    @Autowired
    private RelationshipRepository relationshipRepository;

    @BeforeEach
    void persistFixtures() {
        relationshipRepository.save(new RelationshipEntity("node-a", "node-b", "CALLS"));
        relationshipRepository.save(new RelationshipEntity("node-a", "node-c", "IMPORTS"));
        relationshipRepository.save(new RelationshipEntity("node-d", "node-b", "CALLS"));
        relationshipRepository.save(new RelationshipEntity("node-d", "node-b", "INHERITS"));
        relationshipRepository.flush();
    }

    @Test
    @DisplayName("save assigns an id and persists the relationship")
    void saveAssignsIdAndPersistsRelationship() {
        RelationshipEntity saved = relationshipRepository.save(
                new RelationshipEntity("node-x", "node-y", "DEPENDS_ON"));

        assertThat(saved.getId()).isNotNull();
        RelationshipEntity found = relationshipRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getSourceNodeId()).isEqualTo("node-x");
        assertThat(found.getTargetNodeId()).isEqualTo("node-y");
        assertThat(found.getType()).isEqualTo("DEPENDS_ON");
    }

    @Test
    @DisplayName("findBySourceNodeId returns only relationships leaving the node")
    void findBySourceNodeIdReturnsOutgoingRelationships() {
        assertThat(relationshipRepository.findBySourceNodeId("node-a"))
                .extracting(RelationshipEntity::getType)
                .containsExactlyInAnyOrder("CALLS", "IMPORTS");
    }

    @Test
    @DisplayName("findByTargetNodeId returns only relationships entering the node")
    void findByTargetNodeIdReturnsIncomingRelationships() {
        assertThat(relationshipRepository.findByTargetNodeId("node-b"))
                .extracting(RelationshipEntity::getSourceNodeId)
                .containsExactlyInAnyOrder("node-a", "node-d", "node-d");
    }

    @Test
    @DisplayName("findByType returns relationships of the requested type")
    void findByTypeReturnsMatchingRelationships() {
        assertThat(relationshipRepository.findByType("CALLS"))
                .hasSize(2)
                .allMatch(relationship -> "CALLS".equals(relationship.getType()));
    }

    @Test
    @DisplayName("findBySourceNodeIdAndType intersects both criteria")
    void findBySourceNodeIdAndTypeIntersectsCriteria() {
        assertThat(relationshipRepository.findBySourceNodeIdAndType("node-a", "CALLS"))
                .singleElement()
                .satisfies(relationship -> {
                    assertThat(relationship.getSourceNodeId()).isEqualTo("node-a");
                    assertThat(relationship.getTargetNodeId()).isEqualTo("node-b");
                    assertThat(relationship.getType()).isEqualTo("CALLS");
                });
    }

    @Test
    @DisplayName("queries return empty results for unknown nodes or types")
    void queriesReturnEmptyForUnknownValues() {
        assertThat(relationshipRepository.findBySourceNodeId("missing")).isEmpty();
        assertThat(relationshipRepository.findByTargetNodeId("missing")).isEmpty();
        assertThat(relationshipRepository.findByType("MISSING")).isEmpty();
    }
}
