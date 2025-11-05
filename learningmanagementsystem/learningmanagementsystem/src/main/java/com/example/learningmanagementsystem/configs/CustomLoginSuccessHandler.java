package com.example.learningmanagementsystem.configs;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import jakarta.servlet.http.*;
import java.io.IOException;

public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        for (GrantedAuthority auth : authentication.getAuthorities()) {
            String role = auth.getAuthority();

            switch (role) {
                case "ROLE_ADMIN":
                    response.sendRedirect("/admin/dashboard");
                    return;

                case "ROLE_INSTRUCTOR":
                    response.sendRedirect("/instructor/dashboard");
                    return;

                case "ROLE_STUDENT":
                    response.sendRedirect("/user-home");
                    return;
            }
        }

        // fallback (if no role matches)
        response.sendRedirect("/");
    }
}
