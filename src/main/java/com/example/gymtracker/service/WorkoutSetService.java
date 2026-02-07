package com.example.gymtracker.service;

import com.example.gymtracker.domain.WorkoutSet;
import com.example.gymtracker.repository.WorkoutSetRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WorkoutSetService {

    private final WorkoutSetRepository repo;

    public WorkoutSetService(WorkoutSetRepository repo) {
        this.repo = repo;
    }

    public List<WorkoutSet> getByWorkout(Long workoutId) {

        return repo.findByWorkoutIdOrderByExerciseIdAscSetNumberAsc(workoutId);
    }
    public void deleteByWorkout(Long workoutId) {
        repo.deleteByWorkoutId(workoutId);
    }


    public void addSet(Long workoutId, Long exerciseId, Integer setNumber, Integer reps, BigDecimal weight, String comment) {
        WorkoutSet s = new WorkoutSet();
        s.setWorkoutId(workoutId);
        s.setExerciseId(exerciseId);
        s.setSetNumber(setNumber);
        s.setReps(reps);
        s.setWeight(weight);
        s.setComment(comment);
        repo.save(s);
    }

    public void deleteSet(Long setId) {
        repo.deleteById(setId);
    }
}
