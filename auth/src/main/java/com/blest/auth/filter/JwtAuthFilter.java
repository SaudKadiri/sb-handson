package com.blest.auth.filter;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.blest.auth.util.JwtAuthUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private static final String BEARER_PREFIX = "Bearer ";
    private JwtAuthUtil jwtAuthUtil;

    public JwtAuthFilter(JwtAuthUtil jwtAuthUtil) {
        this.jwtAuthUtil = jwtAuthUtil;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        System.out.println(authHeader);
        if (authHeader != null
            && authHeader.startsWith(BEARER_PREFIX)
            && SecurityContextHolder.getContext().getAuthentication() == null
        ) {
            final String token = authHeader.substring(BEARER_PREFIX.length());
            try {
                Authentication auth = jwtAuthUtil.getAuthentication(token);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                System.out.println("Authentication failed");
            }
        }
        filterChain.doFilter(request, response);
    }
}
