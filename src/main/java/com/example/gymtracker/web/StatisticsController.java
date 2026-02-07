package com.example.gymtracker.web;

import com.example.gymtracker.domain.User;
import com.example.gymtracker.repository.UserRepository;
import com.example.gymtracker.service.StatisticsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final UserRepository userRepository;

    public StatisticsController(StatisticsService statisticsService, UserRepository userRepository) {
        this.statisticsService = statisticsService;
        this.userRepository = userRepository;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден"));
    }

    @GetMapping
    public String statistics(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = getCurrentUser(userDetails);

        if ("ADMIN".equals(currentUser.getRole())) {
            // Статистика тренера
            model.addAttribute("stats", statisticsService.getTrainerStatistics());
            model.addAttribute("isTrainer", true);
        } else {
            // Статистика ученика
            model.addAttribute("stats", statisticsService.getUserStatistics(currentUser.getId()));
            model.addAttribute("isTrainer", false);
        }

        return "statistics";
    }
}