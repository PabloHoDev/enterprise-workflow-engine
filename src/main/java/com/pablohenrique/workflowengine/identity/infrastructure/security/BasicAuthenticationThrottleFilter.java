package com.pablohenrique.workflowengine.identity.infrastructure.security;

import com.pablohenrique.workflowengine.identity.application.LoginThrottle;
import com.pablohenrique.workflowengine.identity.application.TooManyLoginAttemptsException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

/**
 * Aplica às credenciais HTTP Basic o mesmo limite de falhas por origem do login do console (#109). Roda antes
 * da cadeia do Spring Security: uma origem que atingiu o limite recebe {@code 429} sem que a senha seja
 * conferida, e por isso não consegue mais testar senhas nem bloquear contas. As falhas são contadas no
 * {@link AuthenticationEventsListener}, junto com as do login do console.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
class BasicAuthenticationThrottleFilter extends OncePerRequestFilter {

    private static final String BASIC_SCHEME = "basic ";

    private final LoginThrottle loginThrottle;
    private final HandlerExceptionResolver exceptionResolver;

    BasicAuthenticationThrottleFilter(LoginThrottle loginThrottle,
                                      @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.loginThrottle = loginThrottle;
        this.exceptionResolver = exceptionResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (carriesBasicCredentials(request)) {
            try {
                loginThrottle.checkAllowed(request.getRemoteAddr());
            } catch (TooManyLoginAttemptsException tooManyAttempts) {
                // Mesmo formato (RFC 9457) e mesmo Retry-After do login do console.
                exceptionResolver.resolveException(request, response, null, tooManyAttempts);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private static boolean carriesBasicCredentials(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        return authorization != null && authorization.regionMatches(true, 0, BASIC_SCHEME, 0, BASIC_SCHEME.length());
    }
}
