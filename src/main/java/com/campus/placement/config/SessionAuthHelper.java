package com.campus.placement.config;

import com.campus.placement.dto.AuthUserResponse;
import com.campus.placement.entity.enums.Role;
import com.campus.placement.exception.ForbiddenException;
import com.campus.placement.exception.UnauthorizedException;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

/**
 * Helper for managing server-side HttpSession authentication and role checks.
 */
@Component
public class SessionAuthHelper {

    public static final String SESSION_USER_KEY = "AUTH_USER";

    public void storeUser(HttpSession session, AuthUserResponse user) {
        session.setAttribute(SESSION_USER_KEY, user);
    }

    public AuthUserResponse requireAuthenticatedUser(HttpSession session) {
        if (session == null) {
            throw new UnauthorizedException("Please log in to continue");
        }
        Object attr = session.getAttribute(SESSION_USER_KEY);
        if (!(attr instanceof AuthUserResponse user)) {
            throw new UnauthorizedException("Please log in to continue");
        }
        return user;
    }

    public AuthUserResponse requireRole(HttpSession session, Role requiredRole) {
        AuthUserResponse user = requireAuthenticatedUser(session);
        if (user.getRole() != requiredRole) {
            throw new ForbiddenException("Access denied: requires role " + requiredRole.name());
        }
        return user;
    }
}
