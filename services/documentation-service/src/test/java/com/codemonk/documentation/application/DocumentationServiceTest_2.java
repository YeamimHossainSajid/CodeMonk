package com.codemonk.documentation.application;

import com.codemonk.common.service.DocumentationResponse;
import com.codemonk.documentation.domain.DocType;
import com.codemonk.documentation.domain.DocumentationEntity;
import com.codemonk.documentation.domain.DocumentationRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DocumentationServiceTest_2 {

    @Mock
    private DocumentationGenerator generator;

    @Mock
    private DocumentationRepository repository;

    @InjectMocks
    private DocumentationServiceImpl service;

    @ParameterizedTest
    @EnumSource(
            value = DocType.class,
            names = {"COMPONENT_SUMMARY", "DEPENDENCY_GRAPH"}
    )
    void generateDocSupportsAdditionalDocumentationTypes(DocType docType) {
        when(generator.generate("repo-1", docType))
                .thenReturn(new GeneratedDocumentation(
                        "Generated " + docType.name(),
                        "# " + docType.name()
                ));

        when(repository.save(any(DocumentationEntity.class)))
                .thenAnswer(invocation -> {
                    DocumentationEntity entity = invocation.getArgument(0);
                    entity.setId(100L);
                    return entity;
                });

        DocumentationResponse response =
                service.generateDoc("repo-1", docType.name());

        ArgumentCaptor<DocumentationEntity> captor =
                ArgumentCaptor.forClass(DocumentationEntity.class);

        verify(repository).save(captor.capture());

        assertThat(captor.getValue().getRepositoryId()).isEqualTo("repo-1");
        assertThat(captor.getValue().getDocType()).isEqualTo(docType.name());
        assertThat(captor.getValue().getStatus()).isEqualTo("GENERATED");

        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.repositoryId()).isEqualTo("repo-1");
        assertThat(response.docType()).isEqualTo(docType.name());
        assertThat(response.title()).isEqualTo("Generated " + docType.name());
        assertThat(response.markdownContent()).isEqualTo("# " + docType.name());
    }
}
