package com.pablohenrique.workflowengine.execution.domain;

/**
 * O Actor está identificado, mas não tem autorização para a operação (BR-027): falta o papel exigido pela
 * Transition (BR-020) ou ele não criou o Workflow que quer iniciar ou cancelar (BR-036, BR-051).
 */
public class ActorNotAuthorizedException extends WorkflowException {

    private ActorNotAuthorizedException(String message) {
        super(message);
    }

    public ActorNotAuthorizedException(String actorId, String action, String requiredRole) {
        this("Actor '" + actorId + "' is not authorized to execute action '" + action
                + "': role '" + requiredRole + "' is required");
    }

    /** Iniciar ou cancelar: só quem criou o Workflow ou um administrador (ADR-010). */
    static ActorNotAuthorizedException notOwner(String actorId, String operation) {
        return new ActorNotAuthorizedException("Actor '" + actorId + "' is not authorized to " + operation
                + " this workflow: only its creator or an administrator can");
    }
}
