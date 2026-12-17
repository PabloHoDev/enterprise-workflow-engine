package com.pablohenrique.workflowengine.execution.domain;

import java.util.Set;

/**
 * Responsável por uma ação: usuário, sistema externo ou processo automático (BR-026).
 */
public record Actor(String id, Set<String> roles) {

    /** Papel de administração: pode iniciar e cancelar qualquer Workflow (ADR-010). */
    public static final String ADMINISTRATOR = "ADMIN";

    public Actor {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Actor id must not be blank");
        }
        roles = roles == null ? Set.of() : Set.copyOf(roles);
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    public boolean isAdministrator() {
        return hasRole(ADMINISTRATOR);
    }
}
