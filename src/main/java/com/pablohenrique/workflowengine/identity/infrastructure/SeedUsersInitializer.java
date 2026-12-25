package com.pablohenrique.workflowengine.identity.infrastructure;

import com.pablohenrique.workflowengine.identity.application.UserAccountService;
import com.pablohenrique.workflowengine.identity.domain.PasswordPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

/**
 * Cria as contas da configuração de implantação e garante que exista ao menos um administrador ativo:
 * sem ele, ninguém conseguiria administrar o sistema, então a aplicação não inicia.
 *
 * <p>Uma senha que já vem como hash precisa ser {@code {bcrypt}}. {@code {noop}} grava a senha em texto puro
 * e só é aceito com {@code allow-noop-seed-passwords}, ligado apenas nos testes (ADR-005, #111).
 */
@Component
class SeedUsersInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedUsersInitializer.class);
    private static final String BCRYPT_PREFIX = "{bcrypt}";
    private static final String NOOP_PREFIX = "{noop}";

    private final IdentityProperties properties;
    private final UserAccountService service;

    SeedUsersInitializer(IdentityProperties properties, UserAccountService service) {
        this.properties = properties;
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        properties.seedUsers().forEach(seed -> requireAcceptedHashFormat(seed, properties.allowNoopSeedPasswords()));
        for (IdentityProperties.SeedUser seed : properties.seedUsers()) {
            try {
                if (service.seed(seed.username(), seed.displayNameOrUsername(), seed.password(), seed.roles())) {
                    log.info("Seeded user '{}' with roles {}", seed.username(), seed.roles());
                    warnIfWeak(seed);
                }
            } catch (DataIntegrityViolationException concurrentSeed) {
                // Outra instância criou a mesma conta ao mesmo tempo.
                log.debug("User '{}' was seeded concurrently", seed.username());
            }
        }
        if (!service.hasEnabledAdministrator()) {
            throw new IllegalStateException("No enabled administrator exists. Configure one with "
                    + "workflow-engine.identity.seed-users (see docs/architecture/SECURITY.md)");
        }
    }

    static void requireAcceptedHashFormat(IdentityProperties.SeedUser seed, boolean allowNoop) {
        String password = seed.password();
        if (!password.startsWith("{")) {
            return;
        }
        boolean accepted = password.startsWith(BCRYPT_PREFIX) || (password.startsWith(NOOP_PREFIX) && allowNoop);
        if (!accepted) {
            throw new IllegalStateException("Seed user '" + seed.username() + "' must have a plain password or a "
                    + BCRYPT_PREFIX + " hash (see docs/architecture/SECURITY.md)");
        }
    }

    private void warnIfWeak(IdentityProperties.SeedUser seed) {
        if (!seed.password().startsWith("{")
                && !PasswordPolicy.violations(seed.password(), seed.username()).isEmpty()) {
            log.warn(
                    "Seeded user '{}' has a password that does not meet the password policy. "
                            + "Acceptable only for local development",
                    seed.username());
        }
    }
}
