package com.codemonk.common.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PromptTemplateConfigTest {

    private PromptTemplateConfig config;

    @BeforeEach
    void setUp() {
        config = new PromptTemplateConfig();
        config.loadTemplates();
    }

    @Test
    void shouldLoadMarkdownTemplatesFromClasspath() {
        Optional<String> template = config.getTemplate("sample-prompt");

        assertTrue(template.isPresent());
        assertTrue(template.get().contains("You are a helpful coding assistant."));
    }

    @Test
    void shouldReturnEmptyWhenTemplateDoesNotExist() {
        assertTrue(config.getTemplate("non-existent").isEmpty());
    }

    @Test
    void shouldThrowExceptionForMissingRequiredTemplate() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> config.getRequiredTemplate("non-existent")
        );
        assertTrue(ex.getMessage().contains("non-existent"));
    }
}
