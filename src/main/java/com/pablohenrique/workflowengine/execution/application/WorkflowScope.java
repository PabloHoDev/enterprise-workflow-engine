package com.pablohenrique.workflowengine.execution.application;

import java.util.Set;
import java.util.UUID;

/**
 * Workflows que um Actor pode ver (ADR-011): os que criou e os das versões de processo em que um papel seu é
 * exigido por alguma Transition. O administrador vê todos. O repositório aplica o escopo na própria consulta.
 *
 * @param actorId               quem consulta
 * @param definitionVersionIds  versões em que um papel do Actor atua
 * @param unrestricted          {@code true} para o administrador
 */
public record WorkflowScope(String actorId, Set<UUID> definitionVersionIds, boolean unrestricted) {

    public WorkflowScope {
        definitionVersionIds = Set.copyOf(definitionVersionIds);
    }

    static WorkflowScope administrator(String actorId) {
        return new WorkflowScope(actorId, Set.of(), true);
    }

    static WorkflowScope participant(String actorId, Set<UUID> definitionVersionIds) {
        return new WorkflowScope(actorId, definitionVersionIds, false);
    }
}
