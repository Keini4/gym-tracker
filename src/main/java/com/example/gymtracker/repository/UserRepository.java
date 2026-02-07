package com.example.gymtracker.repository;

import com.example.gymtracker.domain.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {


    List<User> findByEmailContainingIgnoreCase(String emailPart, Sort sort);


    Optional<User> findByEmail(String email);
}