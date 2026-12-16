package com.pablohenrique.workflowengine.execution.domain;

import java.util.List;

/**
 * A ação tentou alterar variáveis que o Workflow já tem (BR-050). Uma ação só acrescenta variáveis: se pudesse
 * sobrescrever, quem a executa trocaria o valor que as Rules avaliam e contornaria a regra.
 */
public class VariableOverwriteNotAllowedException extends WorkflowException {

    private final List<String> variables;

    public VariableOverwriteNotAllowedException(String action, List<String> variables) {
        super("Action '" + action + "' cannot change existing variables: " + String.join(", ", variables));
        this.variables = List.copyOf(variables);
    }

    public List<String> variables() {
        return variables;
    }
}
