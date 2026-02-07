package com.example.gymtracker.service;

import com.example.gymtracker.domain.User;
import com.example.gymtracker.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository repo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    public User getOrThrow(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    // Для кабинета тренера: список ТОЛЬКО учеников (USER) + поиск
    public List<User> list(String q) {
        Sort sort = Sort.by(Sort.Direction.ASC, "email");

        if (q == null || q.trim().isEmpty()) {
            // Все пользователи, НО только с ролью USER
            return repo.findAll(sort).stream()
                    .filter(u -> "USER".equals(u.getRole()))
                    .collect(Collectors.toList());
        }

        // Поиск, НО только среди USER
        return repo.findByEmailContainingIgnoreCase(q.trim(), sort).stream()
                .filter(u -> "USER".equals(u.getRole()))
                .collect(Collectors.toList());
    }

    // Регистрация нового пользователя
    public User register(String email, String password) {
        // Проверяем что email свободен
        if (repo.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole("USER");
        user.setCreatedAt(LocalDateTime.now());

        return repo.save(user);
    }
}