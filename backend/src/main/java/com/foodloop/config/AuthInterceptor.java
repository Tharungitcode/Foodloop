package com.foodloop.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * Runs before every /api request. If the target method has @RequireRole it
 * checks the login token and the user's role on the SERVER, so protection
 * does not depend on the frontend.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenStore tokenStore;

    public AuthInterceptor(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        // Browsers send an OPTIONS "preflight" request first (CORS). Let it through.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // Look for @RequireRole on the method first, then on the controller class.
        RequireRole required = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (required == null) {
            required = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (required == null) {
            return true; // public endpoint
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }

        AuthUser user = tokenStore.find(header.substring(7).trim());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Your session has expired. Please log in again.");
        }

        if (required.value().length > 0 && !Arrays.asList(required.value()).contains(user.role())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have permission to do this.");
        }

        // Make the logged-in user available to the controller.
        request.setAttribute("authUser", user);
        return true;
    }
}
