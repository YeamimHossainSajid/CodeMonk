package com.codemonk.common.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.*;

public class NodeResponseTest {


    @Test
    @DisplayName("Should retain all provided values")
    void shouldRetainProvideValues(){
        NodeResponse response = new NodeResponse(
                "n-1", "UserService", "CLASS", "com.example.UserService", "repo-1");

        assertThat(response.id()).isEqualTo("n-1");
        assertThat(response.label()).isEqualTo("UserService");
        assertThat(response.entityType()).isEqualTo("CLASS");
        assertThat(response.qualifiedName()).isEqualTo("com.example.UserService");
        assertThat(response.repositoryId()).isEqualTo("repo-1");
    }

    @Test
    @DisplayName("Should normalize null fields to empty values")
    void shouldNormalizeNullFields(){
        NodeResponse response = new NodeResponse(null,null,null,null,null);

        assertThat(response.id()).isEmpty();
        assertThat(response.label()).isEmpty();
        assertThat(response.entityType()).isEmpty();
        assertThat(response.qualifiedName()).isEmpty();
        assertThat(response.repositoryId()).isEmpty();
    }

    @Test
    @DisplayName("Should normalize blank fields to empty strings")
    void shouldNormalizeBlankFields(){
        NodeResponse response = new NodeResponse("   ","\t",null,null,null);

        assertThat(response.id()).isEmpty();
        assertThat(response.label()).isEmpty();
        assertThat(response.entityType()).isEmpty();
        assertThat(response.qualifiedName()).isEmpty();
        assertThat(response.repositoryId()).isEmpty();
    }

    @Test
    @DisplayName("Should trim surrounding whitespace from all fields")
    void shouldTrimSurroundingWhitespace(){
        NodeResponse response = new NodeResponse(
                " n-1 ", " UserService ", " CLASS ", " com.example.UserService ", " repo-1 ");

        assertThat(response.id()).isEqualTo("n-1");
        assertThat(response.label()).isEqualTo("UserService");
        assertThat(response.entityType()).isEqualTo("CLASS");
        assertThat(response.qualifiedName()).isEqualTo("com.example.UserService");
        assertThat(response.repositoryId()).isEqualTo("repo-1");
    }

    @Test
    @DisplayName("Records with same values should be equal")
    void shouldBeValueBased(){
        NodeResponse a = new NodeResponse("n-1","Label","CLASS","com.example.Label","repo-1");
        NodeResponse b = new NodeResponse("n-1","Label","CLASS","com.example.Label","repo-1");

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    @DisplayName("Records with different values should not be equal")
    void shouldNotBeEqualForDifferentValues(){
        NodeResponse a = new NodeResponse("n-1","Label","CLASS","com.example.Label","repo-1");
        NodeResponse b = new NodeResponse("n-2","Other","INTERFACE","com.example.Other","repo-2");

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    @DisplayName("Should be annotated with @JsonInclude(NON_NULL)")
    void shouldBeAnnotatedWithJsonIncludeNonNull(){
        JsonInclude include = NodeResponse.class.getAnnotation(JsonInclude.class);

        assertThat(include).isNotNull();
        assertThat(include.value()).isEqualTo(JsonInclude.Include.NON_NULL);
    }

    @Test
    @DisplayName("Should serialize the five graph fields and no properties/tags")
    void shouldSerializeToJson() throws Exception {
        NodeResponse response = new NodeResponse(
                "n-1", "UserService", "CLASS", "com.example.UserService", "repo-1");

        String json = new ObjectMapper().writeValueAsString(response);

        assertThat(json).contains("\"id\":\"n-1\"");
        assertThat(json).contains("\"label\":\"UserService\"");
        assertThat(json).contains("\"entityType\":\"CLASS\"");
        assertThat(json).contains("\"qualifiedName\":\"com.example.UserService\"");
        assertThat(json).contains("\"repositoryId\":\"repo-1\"");
        assertThat(json).doesNotContain("\"properties\"");
        assertThat(json).doesNotContain("\"tags\"");
    }

    @Test
    @DisplayName("Should serialize normalized fields (never null) so NON_NULL omits nothing")
    void shouldSerializeAllFieldsWhenOriginallyNull() throws Exception {
        NodeResponse response = new NodeResponse(null, null, null, null, null);

        String json = new ObjectMapper().writeValueAsString(response);

        assertThat(json).contains("\"id\":\"\"");
        assertThat(json).contains("\"label\":\"\"");
        assertThat(json).contains("\"entityType\":\"\"");
        assertThat(json).contains("\"qualifiedName\":\"\"");
        assertThat(json).contains("\"repositoryId\":\"\"");
    }
}
