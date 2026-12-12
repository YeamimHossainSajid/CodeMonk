package com.codemonk.common.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.springframework.stereotype.Component;

import static org.junit.jupiter.api.Assertions.*;

public class NodeMapperTest {

    private NodeMapper mapper;

    @BeforeEach
    void setUp(){
        mapper = new NodeMapper();
    }

    @Test
    @DisplayName("toResponse should copy every CodeNode field 1:1")
    public void toResponse_shouldMapAllFields(){
        CodeNode node = new CodeNode(
                "n-1",
                "MyClass",
                "CLASS",
                "com.example.MyClass",
                "repo-1");

        NodeResponse response = mapper.toResponse(node);

        assertEquals("n-1", response.id());
        assertEquals("MyClass", response.label());
        assertEquals("CLASS", response.entityType());
        assertEquals("com.example.MyClass", response.qualifiedName());
        assertEquals("repo-1", response.repositoryId());
    }

    @Test
    @DisplayName("toDomain should copy every NodeResponse field 1:1")
    public void toDomain_shouldMapAllFields(){
        NodeResponse response = new NodeResponse(
                "n-2",
                "SomeInterface",
                "INTERFACE",
                "com.example.SomeInterface",
                "repo-2");

        CodeNode node = mapper.toDomain(response);

        assertEquals("n-2", node.nodeId());
        assertEquals("SomeInterface", node.name());
        assertEquals("INTERFACE", node.entityType());
        assertEquals("com.example.SomeInterface", node.qualifiedName());
        assertEquals("repo-2", node.repositoryId());
    }

    @Test
    @DisplayName("CodeNode -> NodeResponse -> CodeNode should be an identity")
    public void roundTrip_fromDomain() {
        CodeNode original = new CodeNode(
                "n-3",
                "Util",
                "CLASS",
                "com.example.Util",
                "repo-3");

        CodeNode result = mapper.toDomain(mapper.toResponse(original));

        assertEquals(original, result);
    }

    @Test
    @DisplayName("NodeResponse -> CodeNode -> NodeResponse should be an identity")
    public void roundTrip_fromResponse() {
        NodeResponse original = new NodeResponse(
                "n-4",
                "Repo",
                "CLASS",
                "com.example.Repo",
                "repo-4");

        NodeResponse result = mapper.toResponse(mapper.toDomain(original));

        assertEquals(original, result);
    }

    @Test
    @DisplayName("Blank fields should survive the round trip")
    public void roundTrip_withBlankFields() {
        CodeNode original = new CodeNode("n-5", "Util", "", "", "");

        NodeResponse response = mapper.toResponse(original);

        assertEquals("", response.entityType());
        assertEquals("", response.qualifiedName());
        assertEquals("", response.repositoryId());
        assertEquals(original, mapper.toDomain(response));
    }

    @Test
    @DisplayName("Tag-like strings must not be reinterpreted as entityType/repositoryId")
    public void toDomain_shouldNotReinterpretValues() {
        CodeNode node = mapper.toDomain(
                new NodeResponse("n", "L", "api", "data", "repo"));

        assertEquals("api", node.entityType());
        assertEquals("data", node.qualifiedName());
        assertEquals("repo", node.repositoryId());
    }

    @Test
    @DisplayName("toResponse should throw NullPointerException for null input")
    public void toResponse_shouldThrowOnNull() {
        assertThrows(NullPointerException.class, () -> mapper.toResponse(null));
    }

    @Test
    @DisplayName("toDomain should throw NullPointerException for null input")
    public void toDomain_shouldThrowOnNull() {
        assertThrows(NullPointerException.class, () -> mapper.toDomain(null));
    }

    @Test
    @DisplayName("NodeMapper should be annotated with @Component")
    public void shouldBeAnnotatedWithComponent() {
        assertTrue(NodeMapper.class.isAnnotationPresent(Component.class));
    }

}
