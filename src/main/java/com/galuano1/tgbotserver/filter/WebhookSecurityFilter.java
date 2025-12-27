package com.galuano1.tgbotserver.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Security filter to validate Telegram webhook requests using the secret token.
 * This filter checks the X-Telegram-Bot-Api-Secret-Token header against the configured secret.
 * If no secret is configured, all requests are allowed.
 */
@Component
public class WebhookSecurityFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookSecurityFilter.class);
    private static final String TELEGRAM_SECRET_HEADER = "X-Telegram-Bot-Api-Secret-Token";
    private static final String WEBHOOK_PATH = "/webhook";
    
    @Value("${telegram.bot.webhook.secret:}")
    private String configuredSecret;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        
        // Only apply security to webhook endpoint
        if (!requestPath.endsWith(WEBHOOK_PATH)) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // If no secret is configured, allow all requests
        if (!StringUtils.hasText(configuredSecret)) {
            logger.debug("No webhook secret configured, allowing request");
            filterChain.doFilter(request, response);
            return;
        }
        
        // Get the secret token from request header
        String requestSecret = request.getHeader(TELEGRAM_SECRET_HEADER);
        
        // Validate the secret token
        if (!StringUtils.hasText(requestSecret)) {
            logger.warn("Webhook request rejected: Missing {} header", TELEGRAM_SECRET_HEADER);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Unauthorized: Missing secret token\"}");
            return;
        }
        
        if (!configuredSecret.equals(requestSecret)) {
            logger.warn("Webhook request rejected: Invalid secret token");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Forbidden: Invalid secret token\"}");
            return;
        }
        
        logger.debug("Webhook request authenticated successfully");
        filterChain.doFilter(request, response);
    }
}

