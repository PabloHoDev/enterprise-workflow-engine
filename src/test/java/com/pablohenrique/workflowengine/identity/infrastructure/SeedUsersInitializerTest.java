package com.pablohenrique.workflowengine.identity.infrastructure;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SeedUsersInitializerTest {

    private static IdentityProperties.SeedUser seed(String password) {
        return new IdentityProperties.SeedUser("admin", null, password, Set.of("ADMIN"));
    }

    @Test
    void acceptsPlainPasswordsAndBcryptHashes() {
        assertThatCode(() -> SeedUsersInitializer.requireAcceptedHashFormat(seed("workflow-demo-2026"), false))
                .doesNotThrowAnyException();
        assertThatCode(() -> SeedUsersInitializer.requireAcceptedHashFormat(seed("{bcrypt}$2a$10$hash"), false))
                .doesNotThrowAnyException();
    }

    @Test
    void refusesNoopPasswordsUnlessExplicitlyAllowed() {
        assertThatThrownBy(() -> SeedUsersInitializer.requireAcceptedHashFormat(seed("{noop}admin-secret"), false))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("admin")
                .hasMessageNotContaining("admin-secret");
        assertThatCode(() -> SeedUsersInitializer.requireAcceptedHashFormat(seed("{noop}admin-secret"), true))
                .doesNotThrowAnyException();
    }

    @Test
    void refusesWeakOrUnknownHashFormats() {
        assertThatThrownBy(() -> SeedUsersInitializer.requireAcceptedHashFormat(seed("{sha256}abc123"), true))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> SeedUsersInitializer.requireAcceptedHashFormat(seed("{MD5}abc123"), true))
                .isInstanceOf(IllegalStateException.class);
    }
}
