package org.ac.cst8277.gasca.diana.controller;

import org.ac.cst8277.gasca.diana.DTO.UserDTO;
import org.ac.cst8277.gasca.diana.model.Role;
import org.ac.cst8277.gasca.diana.model.User;
import org.ac.cst8277.gasca.diana.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/protected/users")
public class UserController {

    private final UserRepository userRepo;

    public UserController(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

 // Perfil del usuario logueado
    @GetMapping("/me")
    public ResponseEntity<UserDTO> getLoggedUser(@RequestHeader(value = "X-API-Key", required = false) String tokenStr) {
        if (tokenStr == null || tokenStr.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UUID token;
        try {
            token = UUID.fromString(tokenStr);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User loggedUser = userRepo.findByToken(token).orElse(null);
        if (loggedUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        if (loggedUser.getTokenExpiry() != null && loggedUser.getTokenExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Roles y mensajes
        List<String> roleNames = loggedUser.getRoles().stream()
                                           .map(Role::getName)
                                           .collect(Collectors.toList());

        List<String> messages = loggedUser.getMessages().stream()
                                          .map(m -> m.getContent())
                                          .collect(Collectors.toList());

     // Followers
        List<String> followers = loggedUser.getSubscribers().stream()
            .map(s -> s.getSubscriptor().getUsername())
            .collect(Collectors.toList());

        // Following
        List<String> following = loggedUser.getSubscriptions().stream()
            .map(s -> s.getProductor().getUsername())
            .collect(Collectors.toList());

        UserDTO dto = new UserDTO(loggedUser.getId(), loggedUser.getUsername(),
                                  roleNames, messages, followers, following);

        return ResponseEntity.ok(dto);
    }
    @GetMapping("/all")
    public ResponseEntity<List<UserDTO>> getAllUsers(@RequestHeader("X-API-Key") String tokenStr) {
        UUID token = UUID.fromString(tokenStr);
        User loggedUser = userRepo.findByToken(token).orElse(null);
        if (loggedUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        // IDs de usuarios que ya sigo
        List<Long> followingIds = loggedUser.getSubscriptions().stream()
                                           .map(s -> s.getProductor().getId())
                                           .toList();

        List<UserDTO> users = userRepo.findAll().stream()
            .filter(u -> !u.getId().equals(loggedUser.getId())) // excluirme a mí mismo
            .filter(u -> !followingIds.contains(u.getId()))     // excluir usuarios que ya sigo
            .map(u -> new UserDTO(u.getId(), u.getUsername(), 
                                  u.getRoles().stream().map(Role::getName).collect(Collectors.toList()),
                                  null, null, null))
            .collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }
    @PostMapping("/unfollow/{username}")
    public ResponseEntity<Void> unfollowUser(
            @PathVariable String username,
            @RequestHeader("X-API-Key") String tokenStr) {

        UUID token = UUID.fromString(tokenStr);
        User loggedUser = userRepo.findByToken(token).orElse(null);
        if (loggedUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        User toUnfollow = userRepo.findByUsername(username).orElse(null);
        if (toUnfollow == null) return ResponseEntity.notFound().build();

        loggedUser.getSubscriptions().removeIf(s -> s.getProductor().getId().equals(toUnfollow.getId()));
        userRepo.save(loggedUser);

        return ResponseEntity.ok().build();
    }

}
