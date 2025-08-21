package org.ac.cst8277.gasca.diana.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.ac.cst8277.gasca.diana.service.AuthService;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class TokenAuthFilter implements Filter {

    private final AuthService authService;

    public TokenAuthFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Permitir preflight CORS
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        // Solo proteger lo que empieza por /api/protected
        if (req.getRequestURI().startsWith("/api/protected")) {
            String token = req.getHeader("X-API-Key");
            if (token == null || token.isBlank()) {
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or missing token");
                return;
            }
            // Validar formato UUID
            UUID uuid;
            try {
                uuid = UUID.fromString(token);
            } catch (IllegalArgumentException ex) {
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token format");
                return;
            }
            // Validar existencia en BD
            if (!authService.isValidToken(uuid)) {
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
