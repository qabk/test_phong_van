package com.quocanh.test_phong_van.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Pattern PASSWORD_FIELD = Pattern.compile(
            "\"(password|oldPassword|newPassword)\"\\s*:\\s*\"[^\"]*\""
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        ContentCachingRequestWrapper wrapped = new ContentCachingRequestWrapper(request);
        chain.doFilter(wrapped, response);

        String raw = new String(wrapped.getContentAsByteArray(), StandardCharsets.UTF_8);
        String body = PASSWORD_FIELD.matcher(raw)
                .replaceAll(m -> "\"" + m.group(1) + "\":\"[MASKED]\"");

        log.info("{} {} | status={} | body={}",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                body.isBlank() ? "(empty)" : body);
    }
}
