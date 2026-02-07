package com.example.gymtracker.repository;

import com.example.gymtracker.domain.WorkoutSet;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkoutSetRepository extends JpaRepository<WorkoutSet, Long> {

    @Query("""
        select ws from WorkoutSet ws
        join fetch ws.exercise e
        where ws.workoutId = :workoutId
        order by ws.setNumber asc, ws.id asc
    """)
    List<WorkoutSet> findByWorkoutIdOrderBySetNumberAsc(Long workoutId);

    List<WorkoutSet> findByWorkoutIdOrderByExerciseIdAscSetNumberAsc(Long workoutId);

    void deleteByWorkoutId(Long workoutId);

    // НОВОЕ: Проверка что упражнение используется
    boolean existsByExerciseId(Long exerciseId);
}