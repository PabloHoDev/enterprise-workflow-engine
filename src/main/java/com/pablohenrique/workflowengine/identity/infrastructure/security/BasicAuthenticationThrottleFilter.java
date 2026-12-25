package com.pablohenrique.workflowengine.identity.infrastructure.security;

import com.pablohenrique.workflowengine.identity.application.AccountOriginLockout;
import com.pablohenrique.workflowengine.identity.application.LoginThrottle;
import com.pablohenrique.workflowengine.identity.application.TooManyLoginAttemptsException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.www.BasicAuthenticationConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Aplica às credenciais HTTP Basic os mesmos limites do login do console: falhas por origem (#109) e por conta
 * + origem (#136). Roda antes da cadeia do Spring Security: uma origem que atingiu um limite recebe {@code 429}
 * sem que a senha seja conferida, e por isso não consegue mais testar senhas nem bloquear contas. As falhas são
 * contadas no {@link AuthenticationEventsListener}, junto com as do login do console.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
class BasicAuthenticationThrottleFilter extends OncePerRequestFilter {

    private static final String BASIC_SCHEME = "basic ";

    private final LoginThrottle loginThrottle;
    private final AccountOriginLockout accountOriginLockout;
    private final HandlerExceptionResolver exceptionResolver;
    private final BasicAuthenticationConverter credentialsConverter = new BasicAuthenticationConverter();

    BasicAuthenticationThrottleFilter(
            LoginThrottle loginThrottle,
            AccountOriginLockout accountOriginLockout,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.loginThrottle = loginThrottle;
        this.accountOriginLockout = accountOriginLockout;
        this.exceptionResolver = exceptionResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (carriesBasicCredentials(request)) {
            try {
                loginThrottle.checkAllowed(request.getRemoteAddr());
                String username = basicUsername(request);
                if (username != null) {
                    accountOriginLockout.checkAllowed(username, request.getRemoteAddr());
                }
            } catch (TooManyLoginAttemptsException tooManyAttempts) {
                // Mesmo formato (RFC 9457) e mesmo Retry-After do login do console.
                exceptionResolver.resolveException(request, response, null, tooManyAttempts);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    /** O nome enviado no Basic, ou {@code null} se o cabeçalho for inválido (a cadeia de segurança o recusa). */
    private String basicUsername(HttpServletRequest request) {
        try {
            UsernamePasswordAuthenticationToken credentials = credentialsConverter.convert(request);
            return credentials == null ? null : credentials.getName();
        } catch (AuthenticationException malformed) {
            return null;
        }
    }

    private static boolean carriesBasicCredentials(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        return authorization != null && authorization.regionMatches(true, 0, BASIC_SCHEME, 0, BASIC_SCHEME.length());
    }
}
