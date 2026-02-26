package com.kvk.backend.security;

import com.kvk.backend.user.entity.User;
import com.kvk.backend.user.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

/**
 * Обработчик успешной OAuth2 аутентификации (Google SSO).
 * Если пользователь существует → выдаёт токены.
 * Если новый → redirect на страницу выбора роли с signup token.
 */
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider tokenProvider;
    private final UserService userService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        User user = userService.processOAuthPostLogin(email);

        if (user != null) {
            // Existing user -> Normal Login
            String roleName = user.getUserRole() != null ? user.getUserRole().getRole().name() : null;
            String accessToken = tokenProvider.generateAccessToken(user.getId(), user.getEmail(), roleName);
            String refreshToken = tokenProvider.generateRefreshToken(user.getId());

            String targetUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/auth/callback")
                    .queryParam("accessToken", accessToken)
                    .queryParam("refreshToken", refreshToken)
                    .build().toUriString();

            getRedirectStrategy().sendRedirect(request, response, targetUrl);
        } else {
            // New user -> Redirect to Role Selection with signup token
            String signupToken = tokenProvider.generateSignupToken(email);

            String targetUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/auth/role-selection")
                    .queryParam("signupToken", signupToken)
                    .queryParam("email", email)
                    .build().toUriString();

            getRedirectStrategy().sendRedirect(request, response, targetUrl);
        }
    }
}
