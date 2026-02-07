package com.example.gymtracker;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // Генерируем хеш для "password"
        String passwordHash = encoder.encode("password");
        System.out.println("=================================");
        System.out.println("Пароль: password");
        System.out.println("Хеш: " + passwordHash);
        System.out.println("=================================");

        // Генерируем хеш для "admin123"
        String adminHash = encoder.encode("admin123");
        System.out.println("Пароль: admin123");
        System.out.println("Хеш: " + adminHash);
        System.out.println("=================================");

        // Проверяем что хеши работают
        System.out.println("Проверка 'password': " + encoder.matches("password", passwordHash));
        System.out.println("Проверка 'admin123': " + encoder.matches("admin123", adminHash));
    }
}