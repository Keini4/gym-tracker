package com.example.gymtracker.service;

import com.example.gymtracker.domain.Exercise;
import com.example.gymtracker.repository.ExerciseRepository;
import com.example.gymtracker.repository.WorkoutSetRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExerciseService {

    private final ExerciseRepository repo;
    private final WorkoutSetRepository workoutSetRepo;

    public ExerciseService(ExerciseRepository repo, WorkoutSetRepository workoutSetRepo) {
        this.repo = repo;
        this.workoutSetRepo = workoutSetRepo;
    }

    public List<Exercise> list(String q) {
        if (q == null || q.trim().isEmpty()) {
            return repo.findAll(Sort.by(Sort.Direction.ASC, "name"));
        }
        return repo.findByNameContainingIgnoreCaseOrderByNameAsc(q.trim());
    }

    public List<Exercise> findAll() {
        return repo.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    public Exercise getOrThrow(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Exercise not found: " + id));
    }

    public Exercise create(Exercise e) {
        e.setId(null); // важно для MSSQL identity
        return repo.save(e);
    }

    public Exercise update(Long id, Exercise fromForm) {
        Exercise e = getOrThrow(id);
        e.setName(fromForm.getName());
        e.setMuscleGroup(fromForm.getMuscleGroup());
        e.setDescription(fromForm.getDescription());
        return repo.save(e);
    }

    public void delete(Long id) {

        boolean isUsed = workoutSetRepo.existsByExerciseId(id);

        if (isUsed) {
            throw new IllegalStateException(
                    "Невозможно удалить упражнение - оно используется в тренировках. " +
                            "Сначала удалите все подходы с этим упражнением."
            );
        }

        repo.deleteById(id);
    }
}