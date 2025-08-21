package org.ac.cst8277.gasca.diana.controller;

import org.ac.cst8277.gasca.diana.DTO.UserDTO;
import org.ac.cst8277.gasca.diana.model.User;
import org.ac.cst8277.gasca.diana.model.Role;
import org.ac.cst8277.gasca.diana.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
public class UserProfileController {

    private final UserRepository userRepository;

    public UserProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/api/user/profile")
    public UserDTO getProfile(@RequestHeader("X-API-Key") String tokenStr) {
        UUID token = UUID.fromString(tokenStr);
        User user = userRepository.findByToken(token)
                                  .orElseThrow(() -> new RuntimeException("Invalid token"));

        List<String> roleNames = user.getRoles()
                                     .stream()
                                     .map(Role::getName)
                                     .collect(Collectors.toList());

        // Puedes incluir mensajes, seguidores y seguidos si quieres
        List<String> messages = user.getMessages().stream()
                                    .map(m -> m.getContent())
                                    .collect(Collectors.toList());

        List<String> followers = user.getSubscribers().stream()
                                     .map(s -> s.getSubscriptor().getUsername())
                                     .collect(Collectors.toList());

        List<String> following = user.getSubscriptions().stream()
                                     .map(s -> s.getProductor().getUsername())
                                     .collect(Collectors.toList());

        return new UserDTO(user.getId(), user.getUsername(), roleNames, messages, followers, following);
    }
}
