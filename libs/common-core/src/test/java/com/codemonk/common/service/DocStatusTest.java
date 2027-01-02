package com.codemonk.common.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DocStatusTest {

    @Test
    void shouldContainAllDocumentationStatusesInLifecycleOrder() {
        assertArrayEquals(
                new DocStatus[]{
                        DocStatus.DRAFT,
                        DocStatus.GENERATING,
                        DocStatus.GENERATED,
                        DocStatus.FAILED
                },
                DocStatus.values()
        );
    }

    @Test
    void shouldResolveStatusFromName() {
        assertEquals(DocStatus.GENERATING, DocStatus.valueOf("GENERATING"));
    }
}
