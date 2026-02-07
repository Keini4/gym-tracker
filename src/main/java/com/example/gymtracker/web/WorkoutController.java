package com.example.gymtracker.web;

import com.example.gymtracker.domain.User;
import com.example.gymtracker.domain.Workout;
import com.example.gymtracker.repository.UserRepository;
import com.example.gymtracker.service.ExerciseService;
import com.example.gymtracker.service.WorkoutService;
import com.example.gymtracker.service.WorkoutSetService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/workouts")
public class WorkoutController {

    private final WorkoutService workoutService;
    private final WorkoutSetService workoutSetService;
    private final ExerciseService exerciseService;
    private final UserRepository userRepository;

    public WorkoutController(WorkoutService workoutService,
                             WorkoutSetService workoutSetService,
                             ExerciseService exerciseService,
                             UserRepository userRepository) {
        this.workoutService = workoutService;
        this.workoutSetService = workoutSetService;
        this.exerciseService = exerciseService;
        this.userRepository = userRepository;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден"));
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = getCurrentUser(userDetails);

        model.addAttribute("userId", currentUser.getId());
        model.addAttribute("items", workoutService.listByUser(currentUser.getId()));

        return "workouts";
    }

    @PostMapping("/create")
    public String create(@AuthenticationPrincipal UserDetails userDetails, RedirectAttributes ra) {
        User currentUser = getCurrentUser(userDetails);
        var workout = workoutService.create(currentUser.getId());

        ra.addFlashAttribute("msg", "Тренировка создана");
        return "redirect:/workouts/" + workout.getId();
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id,
                          @AuthenticationPrincipal UserDetails userDetails,
                          Model model) {
        User currentUser = getCurrentUser(userDetails);

        var workout = workoutService.getOrThrow(id);

        if (!workout.getUserId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("Доступ запрещен");
        }

        List<Workout> allUserWorkouts = workoutService.listByUser(currentUser.getId());
        int workoutNumber = 0;
        for (int i = 0; i < allUserWorkouts.size(); i++) {
            if (allUserWorkouts.get(i).getId().equals(id)) {
                workoutNumber = i + 1;
                break;
            }
        }

        model.addAttribute("userId", currentUser.getId());
        model.addAttribute("workout", workout);
        model.addAttribute("workoutNumber", workoutNumber);
        model.addAttribute("exercises", exerciseService.findAll());
        model.addAttribute("sets", workoutSetService.getByWorkout(id));

        return "workout_details";
    }

    @PostMapping("/{id}/update")
    public String updateHeader(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam("workoutDate") LocalDate workoutDate,
                               @RequestParam(value = "note", required = false) String note,
                               RedirectAttributes ra) {

        User currentUser = getCurrentUser(userDetails);

        var workout = workoutService.getOrThrow(id);
        workoutService.updateHeader(id, currentUser.getId(), workoutDate, note, workout.getTrainerComment());

        ra.addFlashAttribute("msg", "Тренировка обновлена");
        return "redirect:/workouts/" + id;
    }

    @PostMapping("/{id}/add-set")
    public String addSet(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         @RequestParam("exerciseId") Long exerciseId,
                         @RequestParam("setNumber") Integer setNumber,
                         @RequestParam("reps") Integer reps,
                         @RequestParam("weight") BigDecimal weight,
                         @RequestParam(value = "comment", required = false) String comment,
                         RedirectAttributes ra) {

        User currentUser = getCurrentUser(userDetails);

        var workout = workoutService.getOrThrow(id);
        if (!workout.getUserId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("Доступ запрещен");
        }

        workoutSetService.addSet(id, exerciseId, setNumber, reps, weight, comment);

        ra.addFlashAttribute("msg", "Подход добавлен");
        return "redirect:/workouts/" + id;
    }

    @PostMapping("/{workoutId}/sets/{setId}/delete")
    public String deleteSet(@PathVariable Long workoutId,
                            @PathVariable Long setId,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes ra) {

        User currentUser = getCurrentUser(userDetails);

        var workout = workoutService.getOrThrow(workoutId);
        if (!workout.getUserId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("Доступ запрещен");
        }

        workoutSetService.deleteSet(setId);

        ra.addFlashAttribute("msg", "Подход удален");
        return "redirect:/workouts/" + workoutId;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes ra) {
        User currentUser = getCurrentUser(userDetails);

        try {
            workoutService.deleteWorkout(id, currentUser.getId());
            ra.addFlashAttribute("msg", "Тренировка удалена");
        } catch (IllegalStateException e) {
            // Тренировка содержит подходы - показываем ошибку
            ra.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/workouts";
    }
}