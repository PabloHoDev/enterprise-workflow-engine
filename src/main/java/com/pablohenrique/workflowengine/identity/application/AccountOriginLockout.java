package com.pablohenrique.workflowengine.identity.application;

import java.time.Clock;
import java.time.Duration;
import java.util.Locale;

/**
 * Bloqueia o par conta + origem depois de senhas erradas (#136). Quem erra a senha de uma conta a partir de uma
 * origem deixa de poder tentar essa conta dali, mas o login da pessoa vindo de outra origem continua: errar a
 * senha de propósito não basta para negar o acesso de alguém.
 *
 * <p>O bloqueio da conta inteira, no banco, continua como defesa contra força bruta distribuída, com um limite
 * maior: como cada origem contribui com no máximo {@code maxFailures} falhas por janela, bloquear a conta exige
 * várias origens (DL-037). O nome digitado vale para contas que não existem, então a resposta não revela quais
 * contas existem. O estado é local à instância, como o do {@link LoginThrottle} (TD-009).
 */
public class AccountOriginLockout {

    /** Mesmo teto do nome de usuário válido; um nome maior não corresponde a nenhuma conta. */
    private static final int MAX_USERNAME_LENGTH = 64;

    private final LoginThrottle failuresByPair;

    public AccountOriginLockout(int maxFailures, Duration window, Clock clock) {
        this.failuresByPair = new LoginThrottle(maxFailures, window, clock);
    }

    /**
     * Verifica se a origem ainda pode tentar a senha desta conta.
     *
     * @throws TooManyLoginAttemptsException quando a origem atingiu o limite de falhas para a conta
     */
    public void checkAllowed(String username, String origin) {
        failuresByPair.checkAllowed(key(username, origin));
    }

    public void recordFailure(String username, String origin) {
        failuresByPair.recordFailure(key(username, origin));
    }

    /** Um login certo vindo da origem zera as falhas dela para a conta. */
    public void clear(String username, String origin) {
        failuresByPair.clear(key(username, origin));
    }

    /**
     * Normaliza o nome digitado como a busca da conta o trataria: sem caracteres de controle, em minúsculas e
     * truncado. O {@code |} separa as partes e não aparece em nome de usuário válido nem em endereço IP.
     */
    private static String key(String username, String origin) {
        String clean =
                username == null ? "" : username.replaceAll("\\p{Cntrl}", "").toLowerCase(Locale.ROOT);
        if (clean.length() > MAX_USERNAME_LENGTH) {
            clean = clean.substring(0, MAX_USERNAME_LENGTH);
        }
        return clean + "|" + origin;
    }
}
