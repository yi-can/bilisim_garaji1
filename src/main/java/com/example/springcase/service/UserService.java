package com.example.springcase.service;

import com.example.springcase.ExceptionHandling.UserNotFoundException;
import com.example.springcase.dto.CreateUserRequest;
import com.example.springcase.dto.UserResponse;
import com.example.springcase.model.User;
import com.example.springcase.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

        public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Kullanıcı oluşturma
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        // Örnek validasyon: kullanıcı adı ve email daha önce var mı kontrol et
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .id(UUID.randomUUID())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword()) // Şifre burada hashlenmeli, örnek basit
                .build();

        user = userRepository.save(user);

        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }

    

    // Kullanıcıyı id ile bulma
    public UserResponse getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(("User not found with id: " + id)));
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }
}

