package com.example.gymtracker.web;

import com.example.gymtracker.domain.Workout;
import com.example.gymtracker.service.UserService;
import com.example.gymtracker.service.WorkoutService;
import com.example.gymtracker.service.WorkoutSetService;
import com.example.gymtracker.service.ExerciseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/trainer/users/{userId}/workouts")
public class TrainerWorkoutController {

    private final UserService userService;
    private final WorkoutService workoutService;
    private final WorkoutSetService workoutSetService;
    private final ExerciseService exerciseService;

    public TrainerWorkoutController(UserService userService,
                                    WorkoutService workoutService,
                                    WorkoutSetService workoutSetService,
                                    ExerciseService exerciseService) {
        this.userService = userService;
        this.workoutService = workoutService;
        this.workoutSetService = workoutSetService;
        this.exerciseService = exerciseService;
    }

    // Список тренировок пользователя
    // GET /trainer/users/1/workouts
    @GetMapping
    public String list(@PathVariable Long userId, Model model) {
        var user = userService.getOrThrow(userId);

        model.addAttribute("user", user);
        model.addAttribute("items", workoutService.listByUser(userId));

        return "trainer/user_workouts";
    }

    // Детали тренировки
    // GET /trainer/users/1/workouts/5
    @GetMapping("/{workoutId}")
    public String details(@PathVariable Long userId,
                          @PathVariable Long workoutId,
                          Model model) {

        var user = userService.getOrThrow(userId);
        var workout = workoutService.getOrThrow(workoutId);

        // Проверка что тренировка принадлежит пользователю
        if (!workout.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Workout does not belong to user " + userId);
        }

        // Вычисляем порядковый номер тренировки
        List<Workout> allUserWorkouts = workoutService.listByUser(userId);
        int workoutNumber = 0;
        for (int i = 0; i < allUserWorkouts.size(); i++) {
            if (allUserWorkouts.get(i).getId().equals(workoutId)) {
                workoutNumber = i + 1;
                break;
            }
        }

        model.addAttribute("user", user);
        model.addAttribute("workout", workout);
        model.addAttribute("workoutNumber", workoutNumber);
        model.addAttribute("sets", workoutSetService.getByWorkout(workoutId));
        model.addAttribute("exercises", exerciseService.findAll());
        model.addAttribute("isTrainerView", true);

        return "trainer/workout_details";
    }

    // НОВОЕ: Обновление всей тренировки (дата + заметка + комментарий)
    // POST /trainer/users/1/workouts/5/update
    @PostMapping("/{workoutId}/update")
    public String updateWorkout(@PathVariable Long userId,
                                @PathVariable Long workoutId,
                                @RequestParam("workoutDate") LocalDate workoutDate,
                                @RequestParam(value = "note", required = false) String note,
                                @RequestParam(value = "trainerComment", required = false) String trainerComment,
                                RedirectAttributes ra) {

        workoutService.updateHeader(workoutId, userId, workoutDate, note, trainerComment);

        ra.addFlashAttribute("msg", "Тренировка обновлена");
        return "redirect:/trainer/users/" + userId + "/workouts/" + workoutId;
    }

    // НОВОЕ: Добавить подход за ученика
    // POST /trainer/users/1/workouts/5/add-set
    @PostMapping("/{workoutId}/add-set")
    public String addSet(@PathVariable Long userId,
                         @PathVariable Long workoutId,
                         @RequestParam("exerciseId") Long exerciseId,
                         @RequestParam("setNumber") Integer setNumber,
                         @RequestParam("reps") Integer reps,
                         @RequestParam("weight") BigDecimal weight,
                         @RequestParam(value = "comment", required = false) String comment,
                         RedirectAttributes ra) {

        workoutSetService.addSet(workoutId, exerciseId, setNumber, reps, weight, comment);

        ra.addFlashAttribute("msg", "Подход добавлен");
        return "redirect:/trainer/users/" + userId + "/workouts/" + workoutId;
    }

    // НОВОЕ: Удалить подход
    // POST /trainer/users/1/workouts/5/sets/10/delete
    @PostMapping("/{workoutId}/sets/{setId}/delete")
    public String deleteSet(@PathVariable Long userId,
                            @PathVariable Long workoutId,
                            @PathVariable Long setId,
                            RedirectAttributes ra) {

        workoutSetService.deleteSet(setId);

        ra.addFlashAttribute("msg", "Подход удален");
        return "redirect:/trainer/users/" + userId + "/workouts/" + workoutId;
    }

    // Старый метод для обратной совместимости (можно удалить)
    @PostMapping("/{workoutId}/comment")
    public String updateComment(@PathVariable Long userId,
                                @PathVariable Long workoutId,
                                @RequestParam("trainerComment") String trainerComment,
                                RedirectAttributes ra) {

        var workout = workoutService.getOrThrow(workoutId);

        workoutService.updateHeader(
                workoutId,
                userId,
                workout.getWorkoutDate(),
                workout.getNote(),
                trainerComment
        );

        ra.addFlashAttribute("msg", "Комментарий сохранён");
        return "redirect:/trainer/users/" + userId + "/workouts/" + workoutId;
    }
}