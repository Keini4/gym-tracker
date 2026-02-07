package com.example.gymtracker.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "workouts", schema = "dbo")
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "workout_date", nullable = false)
    private LocalDate workoutDate;

    @Column(name = "note", length = 1000)
    private String note;

    @Column(name = "trainer_comment", length = 1000)
    private String trainerComment;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Workout() {}

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (workoutDate == null) {
            workoutDate = LocalDate.now();
        }
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public LocalDate getWorkoutDate() { return workoutDate; }
    public void setWorkoutDate(LocalDate workoutDate) { this.workoutDate = workoutDate; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getTrainerComment() { return trainerComment; }
    public void setTrainerComment(String trainerComment) { this.trainerComment = trainerComment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}