package com.pablohenrique.workflowengine.identity.domain;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Política de senha alinhada ao NIST SP 800-63B: comprimento mínimo alto, sem regras de composição
 * obrigatória e recusando senhas trivialmente adivinháveis, entre elas as de uma lista local de senhas
 * comuns e vazadas ({@code common-passwords.txt}, ao lado desta classe).
 */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 12;
    public static final int MAX_LENGTH = 128;

    private static final Set<String> COMMON_PASSWORDS = loadCommonPasswords();

    private PasswordPolicy() {
    }

    public static List<String> violations(String password, String username) {
        List<String> violations = new ArrayList<>();
        if (password == null || password.length() < MIN_LENGTH) {
            violations.add("password must have at least " + MIN_LENGTH + " characters");
            return violations;
        }
        if (password.length() > MAX_LENGTH) {
            violations.add("password must have at most " + MAX_LENGTH + " characters");
        }
        if (password.chars().distinct().count() < 4) {
            violations.add("password must not repeat the same few characters");
        } else if (COMMON_PASSWORDS.contains(password.toLowerCase(Locale.ROOT))) {
            violations.add("password is too common");
        }
        if (username != null && password.toLowerCase(Locale.ROOT).contains(username.toLowerCase(Locale.ROOT))) {
            violations.add("password must not contain the username");
        }
        return violations;
    }

    public static void requireAcceptable(String password, String username) {
        List<String> violations = violations(password, username);
        if (!violations.isEmpty()) {
            throw new WeakPasswordException(violations);
        }
    }

    private static Set<String> loadCommonPasswords() {
        InputStream resource = PasswordPolicy.class.getResourceAsStream("common-passwords.txt");
        if (resource == null) {
            throw new IllegalStateException("common-passwords.txt is missing from the classpath");
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            return reader.lines()
                    .filter(line -> !line.isBlank() && !line.startsWith("#"))
                    .map(line -> line.toLowerCase(Locale.ROOT))
                    .collect(Collectors.toUnmodifiableSet());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
