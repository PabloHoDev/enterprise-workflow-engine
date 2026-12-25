package com.pablohenrique.workflowengine.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class AccountOriginLockoutTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
    private final AccountOriginLockout lockout = new AccountOriginLockout(3, Duration.ofMinutes(15), clock);

    private void fail(String username, String origin, int times) {
        for (int i = 0; i < times; i++) {
            lockout.checkAllowed(username, origin);
            lockout.recordFailure(username, origin);
        }
    }

    @Test
    void blocksTheOriginForTheAccountAfterTheMaximumFailures() {
        fail("ana", "10.0.0.1", 3);

        TooManyLoginAttemptsException exception = catchThrowableOfType(
                TooManyLoginAttemptsException.class, () -> lockout.checkAllowed("ana", "10.0.0.1"));
        assertThat(exception.retryAfterSeconds())
                .isEqualTo(Duration.ofMinutes(15).toSeconds());
    }

    @Test
    void failuresFromOneOriginDoNotBlockTheSameAccountFromAnotherOrigin() {
        // Reproduz a #136: quem erra a senha de propósito não impede o login da pessoa vindo de outra origem.
        fail("ana", "10.0.0.1", 3);

        assertThatCode(() -> lockout.checkAllowed("ana", "10.0.0.2")).doesNotThrowAnyException();
    }

    @Test
    void failuresAgainstOneAccountDoNotBlockOtherAccountsFromTheSameOrigin() {
        fail("ana", "10.0.0.1", 3);

        assertThatCode(() -> lockout.checkAllowed("bruno", "10.0.0.1")).doesNotThrowAnyException();
    }

    @Test
    void theTypedNameIsComparedAsTheAccountLookupWouldTreatIt() {
        fail("Ana", "10.0.0.1", 2);
        lockout.recordFailure("an\u0000a", "10.0.0.1");

        assertThatThrownBy(() -> lockout.checkAllowed("ana", "10.0.0.1"))
                .isInstanceOf(TooManyLoginAttemptsException.class);
    }

    @Test
    void aSuccessfulLoginClearsTheFailuresOfThatOrigin() {
        fail("ana", "10.0.0.1", 2);
        lockout.clear("ana", "10.0.0.1");
        fail("ana", "10.0.0.1", 2);

        assertThatCode(() -> lockout.checkAllowed("ana", "10.0.0.1")).doesNotThrowAnyException();
    }

    @Test
    void longNamesAreTruncatedSoTheyCannotGrowTheState() {
        String longName = "a".repeat(64);
        fail(longName + "-first", "10.0.0.1", 2);
        lockout.recordFailure(longName + "-second", "10.0.0.1");

        assertThatThrownBy(() -> lockout.checkAllowed(longName, "10.0.0.1"))
                .isInstanceOf(TooManyLoginAttemptsException.class);
    }
}
