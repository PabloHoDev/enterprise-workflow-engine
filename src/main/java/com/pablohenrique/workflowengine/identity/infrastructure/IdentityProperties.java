package com.pablohenrique.workflowengine.identity.infrastructure;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Configuração do módulo Identity ({@code workflow-engine.identity.*}).
 *
 * @param seedUsers contas criadas na inicialização quando ainda não existem (ex.: o primeiro administrador)
 * @param allowNoopSeedPasswords aceita senhas {@code {noop}} (texto puro gravado como "hash") nas contas iniciais;
 *                               só o perfil de testes liga, para evitar o custo do BCrypt a cada requisição
 */
@Validated
@ConfigurationProperties("workflow-engine.identity")
record IdentityProperties(
        @DefaultValue List<@Valid SeedUser> seedUsers,
        @DefaultValue @Valid Lockout lockout,
        @DefaultValue @Valid LoginRateLimit loginRateLimit,
        @DefaultValue("false") boolean allowNoopSeedPasswords) {

    record SeedUser(
            @NotBlank String username,
            String displayName,
            @NotBlank String password,
            @NotEmpty Set<@NotBlank String> roles) {

        String displayNameOrUsername() {
            return displayName == null || displayName.isBlank() ? username : displayName;
        }
    }

    /**
     * Bloqueio após senhas erradas (DL-037).
     *
     * @param maxFailedAttempts falhas consecutivas, de qualquer origem, que bloqueiam a conta inteira no banco
     * @param maxFailedAttemptsPerOrigin falhas na janela que impedem uma origem de tentar a conta; deve ser menor
     *                                   que {@code maxFailedAttempts}, para que uma origem sozinha não bloqueie
     *                                   a conta
     * @param duration duração dos dois bloqueios
     */
    record Lockout(
            @DefaultValue("20") @Min(1) int maxFailedAttempts,
            @DefaultValue("5") @Min(1) int maxFailedAttemptsPerOrigin,
            @DefaultValue("15m") @NotNull Duration duration) {}

    /** Limite de tentativas de login por origem. */
    record LoginRateLimit(
            @DefaultValue("10") @Min(1) int maxAttempts,
            @DefaultValue("1m") @NotNull Duration window) {}
}
