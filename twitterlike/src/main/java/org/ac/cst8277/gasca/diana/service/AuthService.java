package org.ac.cst8277.gasca.diana.service;

import org.ac.cst8277.gasca.diana.model.User;
import org.ac.cst8277.gasca.diana.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UUID login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Aquí debes validar la contraseña, por ejemplo, comparando con la guardada (en texto claro o hasheada)
            if (user.getPassword().equals(password)) {
                // Generar token, guardarlo si quieres (por ejemplo, en User) y devolverlo
                UUID token = UUID.randomUUID();
                user.setToken(token);
                userRepository.save(user);
                return token;
            }
        }
        return null; // Credenciales inválidas
    }
    
    
    public boolean isValidToken(UUID token) {
        if (token == null) {
            return false;
        }

        // Buscar un usuario que tenga ese token
        Optional<User> userOpt = userRepository.findByToken(token);
        return userOpt.isPresent();
    }

    
}
