package com.example.gymtracker.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "workout_sets", schema = "dbo")
public class WorkoutSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // workout_sets.workout_id
    @Column(name = "workout_id", nullable = false)
    private Long workoutId;

    // workout_sets.exercise_id
    @Column(name = "exercise_id", nullable = false)
    private Long exerciseId;

    // JOIN на exercises по exercise_id (только для чтения)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", referencedColumnName = "id", insertable = false, updatable = false)
    private Exercise exercise;

    @Column(name = "set_number", nullable = false)
    private Integer setNumber;

    @Column(name = "weight", nullable = false, precision = 10, scale = 2)
    private BigDecimal weight;

    @Column(name = "reps", nullable = false)
    private Integer reps;

    @Column(name = "comment")
    private String comment;

    public WorkoutSet() {}

    public Long getId() { return id; }
    public Long getWorkoutId() { return workoutId; }
    public Long getExerciseId() { return exerciseId; }
    public Exercise getExercise() { return exercise; }
    public Integer getSetNumber() { return setNumber; }
    public BigDecimal getWeight() { return weight; }
    public Integer getReps() { return reps; }
    public String getComment() { return comment; }

    public void setId(Long id) { this.id = id; }
    public void setWorkoutId(Long workoutId) { this.workoutId = workoutId; }
    public void setExerciseId(Long exerciseId) { this.exerciseId = exerciseId; }
    public void setSetNumber(Integer setNumber) { this.setNumber = setNumber; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
    public void setReps(Integer reps) { this.reps = reps; }
    public void setComment(String comment) { this.comment = comment; }
}
