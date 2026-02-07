package com.example.gymtracker.web;

import com.example.gymtracker.domain.Exercise;
import com.example.gymtracker.service.ExerciseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/exercises")
public class AdminExerciseController {

    private final ExerciseService service;

    public AdminExerciseController(ExerciseService service) {
        this.service = service;
    }

    // LIST + поиск
    // GET /admin/exercises?q=bench
    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("items", service.list(q));
        return "admin/exercises/list";
    }

    // CREATE form
    // GET /admin/exercises/new
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("exercise", new Exercise());
        model.addAttribute("mode", "create");
        return "admin/exercises/form";
    }

    // CREATE submit
    // POST /admin/exercises
    @PostMapping
    public String create(@ModelAttribute("exercise") Exercise exercise, RedirectAttributes ra) {
        service.create(exercise);
        ra.addFlashAttribute("msg", "Упражнение добавлено");
        return "redirect:/admin/exercises";
    }

    // EDIT form
    // GET /admin/exercises/{id}/edit
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Exercise e = service.getOrThrow(id);
        model.addAttribute("exercise", e);
        model.addAttribute("mode", "edit");
        return "admin/exercises/form";
    }

    // EDIT submit
    // POST /admin/exercises/{id}
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("exercise") Exercise exercise,
                         RedirectAttributes ra) {
        service.update(id, exercise);
        ra.addFlashAttribute("msg", "Упражнение обновлено");
        return "redirect:/admin/exercises";
    }

    // DELETE
    // POST /admin/exercises/{id}/delete
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.delete(id);
            ra.addFlashAttribute("msg", "Упражнение удалено");
        } catch (IllegalStateException e) {
            // Упражнение используется - показываем ошибку
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/exercises";
    }
}