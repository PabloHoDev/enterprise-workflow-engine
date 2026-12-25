package com.pablohenrique.workflowengine.rules.domain;

import com.pablohenrique.workflowengine.rules.contract.Rule;
import com.pablohenrique.workflowengine.rules.contract.RuleEvaluationResult;
import com.pablohenrique.workflowengine.rules.contract.RuleEvaluator;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Avaliação determinística (BR-024): o resultado depende apenas das regras e das variáveis recebidas.
 *
 * <p>A comparação segue o tipo JSON da variável (BR-053): só um número JSON compara como número. Um texto como
 * {@code "007"} é um identificador e compara como texto; nunca vira {@code 7}.
 */
public final class DeterministicRuleEvaluator implements RuleEvaluator {

    @Override
    public RuleEvaluationResult evaluate(List<Rule> rules, Map<String, Object> variables) {
        List<Rule> unsatisfied =
                rules.stream().filter(rule -> !isSatisfied(rule, variables)).toList();
        return new RuleEvaluationResult(unsatisfied);
    }

    private boolean isSatisfied(Rule rule, Map<String, Object> variables) {
        Object actual = resolve(rule.field(), variables);
        if (actual == null) {
            // Variável ausente nunca satisfaz uma regra, inclusive NOT_EQUALS: a ausência não é evidência.
            return false;
        }
        return switch (rule.operator()) {
            case EXISTS -> true;
            case EQUALS -> areEqual(actual, rule.expectedValue());
            case NOT_EQUALS -> !areEqual(actual, rule.expectedValue());
            case GREATER_THAN ->
                compare(actual, rule.expectedValue()).map(c -> c > 0).orElse(false);
            case GREATER_THAN_OR_EQUAL ->
                compare(actual, rule.expectedValue()).map(c -> c >= 0).orElse(false);
            case LESS_THAN ->
                compare(actual, rule.expectedValue()).map(c -> c < 0).orElse(false);
            case LESS_THAN_OR_EQUAL ->
                compare(actual, rule.expectedValue()).map(c -> c <= 0).orElse(false);
        };
    }

    private Object resolve(String field, Map<String, Object> variables) {
        Object current = variables;
        for (String segment : field.split("\\.")) {
            if (!(current instanceof Map<?, ?> map)) {
                return null;
            }
            current = map.get(segment);
        }
        return current;
    }

    /**
     * Igualdade pelo tipo JSON da variável (BR-053): número compara por valor, booleano só com {@code true} ou
     * {@code false}, e texto compara exatamente, sem converter em número nem remover espaços.
     */
    private boolean areEqual(Object actual, String expected) {
        if (actual instanceof Number) {
            return compare(actual, expected).map(c -> c == 0).orElse(false);
        }
        if (actual instanceof Boolean value) {
            return parseBoolean(expected).map(value::equals).orElse(false);
        }
        if (actual instanceof String text) {
            return text.equals(expected);
        }
        // Objetos e listas não têm igualdade com o valor de referência da Rule.
        return false;
    }

    /** Comparação numérica; vazio quando a variável não é um número JSON ou o valor de referência não é número. */
    private Optional<Integer> compare(Object actual, String expected) {
        if (!(actual instanceof Number number)) {
            return Optional.empty();
        }
        Optional<BigDecimal> left = toBigDecimal(number);
        Optional<BigDecimal> right = parseNumber(expected);
        if (left.isEmpty() || right.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(left.get().compareTo(right.get()));
    }

    private static Optional<BigDecimal> toBigDecimal(Number number) {
        if (number instanceof BigDecimal decimal) {
            return Optional.of(decimal);
        }
        // NaN e infinito não são números comparáveis.
        return parseNumber(number.toString());
    }

    private static Optional<BigDecimal> parseNumber(String value) {
        try {
            return Optional.of(new BigDecimal(value.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static Optional<Boolean> parseBoolean(String value) {
        if ("true".equalsIgnoreCase(value.trim())) {
            return Optional.of(true);
        }
        if ("false".equalsIgnoreCase(value.trim())) {
            return Optional.of(false);
        }
        return Optional.empty();
    }
}
