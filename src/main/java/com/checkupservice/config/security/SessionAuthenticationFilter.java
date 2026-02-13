package com.checkupservice.config.security;

import com.checkupservice.auth.AuthService;
import com.checkupservice.auth.AuthSession;
import com.checkupservice.dto.common.ApiError;
import com.checkupservice.dto.common.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private final AuthService authService;
    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return !uri.startsWith("/api/v1/users/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {

        try {
            String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "UNAUTHORIZED", "Missing Bearer token", request);
                return;
            }

            String token = authorization.substring("Bearer ".length()).trim();
            AuthSession session = authService.requireValidSession(token);

            String uri = request.getRequestURI();
            String[] parts = uri.split("/");
            if (parts.length < 5) {
                writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "UNAUTHORIZED", "Invalid request path", request);
                return;
            }

            UUID pathUserId = UUID.fromString(parts[4]);
            if (!pathUserId.equals(session.getUserId())) {
                writeError(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN", "Token does not match userId", request);
                return;
            }

            filterChain.doFilter(request, response);
        } catch (IllegalArgumentException ex) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "UNAUTHORIZED", ex.getMessage(), request);
        }
    }

    private void writeError(
        HttpServletResponse response,
        int status,
        String code,
        String message,
        HttpServletRequest request
    ) throws IOException {
        ApiError error = new ApiError(code, message, null, request.getRequestURI(), Instant.now());
        ApiResponse<Void> body = ApiResponse.error(error);

        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), body);
    }
}
