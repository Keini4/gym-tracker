package com.example.gymtracker.service;

import com.example.gymtracker.domain.User;
import com.example.gymtracker.domain.Workout;
import com.example.gymtracker.domain.WorkoutSet;
import com.example.gymtracker.dto.StatisticsDto;
import com.example.gymtracker.repository.UserRepository;
import com.example.gymtracker.repository.WorkoutRepository;
import com.example.gymtracker.repository.WorkoutSetRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    private final WorkoutRepository workoutRepo;
    private final WorkoutSetRepository workoutSetRepo;
    private final UserRepository userRepo;

    public StatisticsService(WorkoutRepository workoutRepo,
                             WorkoutSetRepository workoutSetRepo,
                             UserRepository userRepo) {
        this.workoutRepo = workoutRepo;
        this.workoutSetRepo = workoutSetRepo;
        this.userRepo = userRepo;
    }

    /**
     * Статистика для ученика
     */
    public StatisticsDto getUserStatistics(Long userId) {
        StatisticsDto stats = new StatisticsDto();

        // Все тренировки пользователя
        List<Workout> workouts = workoutRepo.findByUserIdOrderByWorkoutDateDesc(userId);
        stats.setTotalWorkouts((long) workouts.size());

        // Все подходы пользователя
        List<WorkoutSet> allSets = new ArrayList<>();
        for (Workout w : workouts) {
            allSets.addAll(workoutSetRepo.findByWorkoutIdOrderBySetNumberAsc(w.getId()));
        }
        stats.setTotalSets((long) allSets.size());

        // Топ-5 упражнений
        Map<String, Long> exerciseCounts = allSets.stream()
                .filter(s -> s.getExercise() != null)
                .collect(Collectors.groupingBy(
                        s -> s.getExercise().getName(),
                        Collectors.counting()
                ));

        Map<String, Long> topExercises = exerciseCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
        stats.setTopExercises(topExercises);

        // Средний вес по упражнениям
        Map<String, BigDecimal> avgWeights = allSets.stream()
                .filter(s -> s.getExercise() != null)
                .collect(Collectors.groupingBy(
                        s -> s.getExercise().getName(),
                        Collectors.averagingDouble(s -> s.getWeight().doubleValue())
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> new BigDecimal(e.getValue()).setScale(1, BigDecimal.ROUND_HALF_UP)
                ));
        stats.setAverageWeights(avgWeights);

        // Активность за последние 30 дней
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);

        Map<String, Long> realActivity = workouts.stream()
                .filter(w -> w.getWorkoutDate().isAfter(thirtyDaysAgo) || w.getWorkoutDate().isEqual(thirtyDaysAgo))
                .collect(Collectors.groupingBy(
                        w -> w.getWorkoutDate().toString(),
                        Collectors.counting()
                ));

        Map<String, Long> activityByDate = new LinkedHashMap<>();
        for (int i = 29; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateKey = date.toString();
            activityByDate.put(dateKey, realActivity.getOrDefault(dateKey, 0L));
        }

        stats.setActivityByDate(activityByDate);

        return stats;
    }

    /**
     * Статистика для тренера (по всем ученикам)
     */
    public StatisticsDto getTrainerStatistics() {
        StatisticsDto stats = new StatisticsDto();

        // НОВОЕ: Получаем только USER (учеников)
        List<User> students = userRepo.findAll().stream()
                .filter(u -> "USER".equals(u.getRole()))
                .collect(Collectors.toList());

        stats.setTotalStudents((long) students.size());

        // НОВОЕ: Получаем ID только учеников
        Set<Long> studentIds = students.stream()
                .map(User::getId)
                .collect(Collectors.toSet());

        // Все тренировки ТОЛЬКО учеников
        List<Workout> allWorkouts = workoutRepo.findAll().stream()
                .filter(w -> studentIds.contains(w.getUserId()))
                .collect(Collectors.toList());

        stats.setTotalWorkouts((long) allWorkouts.size());

        // Все подходы ТОЛЬКО учеников
        List<WorkoutSet> allSets = new ArrayList<>();
        for (Workout w : allWorkouts) {
            allSets.addAll(workoutSetRepo.findByWorkoutIdOrderBySetNumberAsc(w.getId()));
        }
        stats.setTotalSets((long) allSets.size());

        // Топ-5 упражнений (общие)
        Map<String, Long> exerciseCounts = allSets.stream()
                .filter(s -> s.getExercise() != null)
                .collect(Collectors.groupingBy(
                        s -> s.getExercise().getName(),
                        Collectors.counting()
                ));

        Map<String, Long> topExercises = exerciseCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
        stats.setTopExercises(topExercises);

        // Топ-5 самых активных учеников (ТОЛЬКО USER)
        Map<String, Long> studentActivity = allWorkouts.stream()
                .collect(Collectors.groupingBy(
                        w -> {
                            try {
                                return userRepo.findById(w.getUserId())
                                        .filter(u -> "USER".equals(u.getRole())) // НОВОЕ: фильтруем только USER
                                        .map(u -> u.getEmail())
                                        .orElse(null);
                            } catch (Exception e) {
                                return null;
                            }
                        },
                        Collectors.counting()
                ));

        // Убираем null значения и сортируем
        Map<String, Long> topStudents = studentActivity.entrySet().stream()
                .filter(e -> e.getKey() != null) // НОВОЕ: убираем null
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
        stats.setTopStudents(topStudents);

        // Активность за последние 30 дней (ТОЛЬКО ученики)
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);

        Map<String, Long> realActivity = allWorkouts.stream()
                .filter(w -> w.getWorkoutDate().isAfter(thirtyDaysAgo) || w.getWorkoutDate().isEqual(thirtyDaysAgo))
                .collect(Collectors.groupingBy(
                        w -> w.getWorkoutDate().toString(),
                        Collectors.counting()
                ));

        Map<String, Long> activityByDate = new LinkedHashMap<>();
        for (int i = 29; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateKey = date.toString();
            activityByDate.put(dateKey, realActivity.getOrDefault(dateKey, 0L));
        }

        stats.setActivityByDate(activityByDate);

        return stats;
    }
}