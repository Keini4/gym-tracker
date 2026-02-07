package com.example.gymtracker.web;

import com.example.gymtracker.dto.RegistrationDto;
import com.example.gymtracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registrationDto", new RegistrationDto());
        return "register";
    }


    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegistrationDto dto,
                           BindingResult result,
                           Model model,
                           RedirectAttributes ra) {


        if (result.hasErrors()) {
            return "register";
        }


        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            model.addAttribute("error", "Пароли не совпадают");
            return "register";
        }

        try {

            userService.register(dto.getEmail(), dto.getPassword());

            ra.addFlashAttribute("success", "Регистрация успешна! Войдите в систему.");
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
}