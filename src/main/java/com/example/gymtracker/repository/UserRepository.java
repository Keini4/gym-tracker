package com.example.gymtracker.repository;

import com.example.gymtracker.domain.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Поиск по email (частичное совпадение)
    List<User> findByEmailContainingIgnoreCase(String emailPart, Sort sort);

    // Поиск по точному email (для авторизации)
    Optional<User> findByEmail(String email);
}