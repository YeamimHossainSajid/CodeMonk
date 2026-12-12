package com.codemonk.common.service;

import org.springframework.stereotype.Component;

import java.util.Objects;


@Component
public class NodeMapper {


    public NodeResponse toResponse(CodeNode node) {

        Objects.requireNonNull(node, "node must not be null");

        return new NodeResponse(
                node.nodeId(),
                node.name(),
                node.entityType(),
                node.qualifiedName(),
                node.repositoryId());
    }


    public CodeNode toDomain(NodeResponse response) {

        Objects.requireNonNull(response, "response must not be null");

        return new CodeNode(
                response.id(),
                response.label(),
                response.entityType(),
                response.qualifiedName(),
                response.repositoryId());
    }
}
