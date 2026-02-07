package com.example.gymtracker.web;

import com.example.gymtracker.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/trainer")
public class TrainerController {

    private final UserService userService;

    public TrainerController(UserService userService) {
        this.userService = userService;
    }

    // Список пользователей для тренера
    // GET /trainer/users?q=...
    @GetMapping("/users")
    public String users(@RequestParam(value = "q", required = false) String q,
                        HttpSession session,
                        Model model) {

        // Временно без проверки авторизации
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("users", userService.list(q));
        return "trainer/users";
    }
}