package com.codemonk.common.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class PromptTemplateConfig {

    private static final Logger log = LoggerFactory.getLogger(PromptTemplateConfig.class);
    private static final String DEFAULT_PROMPT_LOCATION_PATTERN = "classpath*:prompts/**/*.md";

    private final ResourcePatternResolver resourceResolver;
    private final String locationPattern;
    private final Map<String, String> templates = new ConcurrentHashMap<>();

    public PromptTemplateConfig() {
        this(new PathMatchingResourcePatternResolver(), DEFAULT_PROMPT_LOCATION_PATTERN);
    }

    public PromptTemplateConfig(ResourcePatternResolver resourceResolver, String locationPattern) {
        this.resourceResolver = resourceResolver;
        this.locationPattern = locationPattern;
    }

    @PostConstruct
    public void loadTemplates() {
        try {
            Resource[] resources = resourceResolver.getResources(locationPattern);
            for (Resource resource : resources) {
                if (resource.isReadable() && resource.getFilename() != null) {
                    String name = stripExtension(resource.getFilename());
                    String content = resource.getContentAsString(StandardCharsets.UTF_8);
                    templates.put(name, content);
                    log.debug("Loaded prompt template: {}", name);
                }
            }
            log.info("Loaded {} prompt template(s) from {}", templates.size(), locationPattern);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load prompt templates from " + locationPattern, e);
        }
    }

    public Optional<String> getTemplate(String name) {
        return Optional.ofNullable(templates.get(name));
    }

    public String getRequiredTemplate(String name) {
        return getTemplate(name)
                .orElseThrow(() -> new IllegalArgumentException("Prompt template not found: " + name));
    }

    public Map<String, String> getAllTemplates() {
        return Collections.unmodifiableMap(templates);
    }

    private String stripExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex > 0 ? filename.substring(0, dotIndex) : filename;
    }
}
