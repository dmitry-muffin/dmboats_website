package com.dmboats.dmboats_website.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CanonicalHostFilter extends OncePerRequestFilter {

    private static final String CANONICAL_ORIGIN = "https://dmboat.ru";

    private static final String YANDEX_VERIFICATION_PATH = "/yandex_eb4fe560b8534556.html";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain
    ) throws ServletException, IOException {
        if (!"www.dmboat.ru".equalsIgnoreCase(request.getServerName())
                || YANDEX_VERIFICATION_PATH.equals(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }

        String location = CANONICAL_ORIGIN + request.getRequestURI();
        if (request.getQueryString() != null) {
            location += "?" + request.getQueryString();
        }

        String method = request.getMethod();
        HttpStatus status = "GET".equals(method) || "HEAD".equals(method)
                ? HttpStatus.MOVED_PERMANENTLY
                : HttpStatus.PERMANENT_REDIRECT;
        response.setStatus(status.value());
        response.setHeader(HttpHeaders.LOCATION, location);
    }
}
