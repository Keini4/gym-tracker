package com.example.gymtracker.repository;

import com.example.gymtracker.domain.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    List<Exercise> findByNameContainingIgnoreCaseOrderByNameAsc(String q);
}

