package com.example.hnjava.config.security;

import com.example.hnjava.common.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         org.springframework.security.core.AuthenticationException authException) throws IOException {
        ApiError err = new ApiError(request.getRequestURI(), HttpStatus.UNAUTHORIZED.value(), "UNAUTHORIZED", "Authentication required", null);
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        response.getWriter().write("""
            {"timestamp":"%s","path":"%s","status":401,"code":"UNAUTHORIZED","message":"Authentication required"}
            """.formatted(err.getTimestamp().toString(), err.getPath()));
    }
}
