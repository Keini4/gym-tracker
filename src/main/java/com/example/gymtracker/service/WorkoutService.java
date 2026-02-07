package com.example.gymtracker.service;

import com.example.gymtracker.domain.Workout;
import com.example.gymtracker.repository.WorkoutRepository;
import com.example.gymtracker.repository.WorkoutSetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WorkoutService {

    private final WorkoutRepository repo;
    private final WorkoutSetRepository workoutSetRepo;

    public WorkoutService(WorkoutRepository repo, WorkoutSetRepository workoutSetRepo) {
        this.repo = repo;
        this.workoutSetRepo = workoutSetRepo;
    }

    public Workout getOrThrow(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Workout not found: " + id));
    }

    public List<Workout> listByUser(Long userId) {
        return repo.findByUserIdOrderByWorkoutDateDesc(userId);
    }

    public Workout create(Long userId) {
        Workout w = new Workout();
        w.setUserId(userId);
        w.setWorkoutDate(LocalDate.now());
        w.setCreatedAt(LocalDateTime.now());
        return repo.save(w);
    }

    public Workout updateHeader(Long workoutId, Long userId, LocalDate date, String note, String trainerComment) {
        Workout w = getOrThrow(workoutId);

        // Проверка что тренировка принадлежит пользователю
        if (!w.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Access denied");
        }

        w.setWorkoutDate(date);
        w.setNote(note);
        w.setTrainerComment(trainerComment);
        return repo.save(w);
    }

    @Transactional
    public void deleteWorkout(Long workoutId, Long userId) {
        Workout w = getOrThrow(workoutId);

        // Проверка что тренировка принадлежит пользователю
        if (!w.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Access denied");
        }

        // НОВОЕ: Проверяем что в тренировке нет подходов
        long setsCount = workoutSetRepo.findByWorkoutIdOrderBySetNumberAsc(workoutId).size();

        if (setsCount > 0) {
            throw new IllegalStateException(
                    "Невозможно удалить тренировку - в ней есть " + setsCount + " подход(ов). " +
                            "Сначала удалите все подходы."
            );
        }

        // Удаляем тренировку (подходов уже нет, проверили выше)
        repo.deleteById(workoutId);
    }
}