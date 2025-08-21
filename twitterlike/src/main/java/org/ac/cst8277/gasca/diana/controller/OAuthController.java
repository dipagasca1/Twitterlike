package org.ac.cst8277.gasca.diana.controller;

import org.ac.cst8277.gasca.diana.model.Role;
import org.ac.cst8277.gasca.diana.model.User;
import org.ac.cst8277.gasca.diana.repository.RoleRepository;
import org.ac.cst8277.gasca.diana.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.UUID;

@RestController
public class OAuthController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public OAuthController(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @GetMapping("/api/auth/success")
    public void loginSuccess(@AuthenticationPrincipal OAuth2User principal,
                             HttpServletResponse response) throws IOException {
        String githubUsername = principal.getAttribute("login");

        // Buscar usuario por username
        User user = userRepository.findByUsername(githubUsername).orElseGet(() -> {
            // Si no existe, crearlo
            User newUser = new User();
            newUser.setUsername(githubUsername);
            newUser.setPassword("OAUTH_USER"); // marcador para usuarios OAuth

            Role defaultRole = roleRepository.findByName("Subscriber")
                    .orElseThrow(() -> new RuntimeException("Default role not found"));

            newUser.setRoles(Collections.singleton(defaultRole));

            // Token solo se genera la primera vez
            newUser.setToken(UUID.randomUUID());

            return userRepository.save(newUser);
        });

        // No regenerar token si ya existe
        if (user.getToken() == null) {
            user.setToken(UUID.randomUUID());
            userRepository.save(user);
        }

        // Redirigir con el token (el mismo siempre)
        response.sendRedirect("/index.html?token=" + user.getToken().toString());
    }
}