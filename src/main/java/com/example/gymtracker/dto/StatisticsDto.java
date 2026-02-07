package com.example.gymtracker.dto;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class StatisticsDto {

    // Общая статистика
    private Long totalWorkouts = 0L;
    private Long totalSets = 0L;
    private Long totalStudents = 0L;

    // Топ упражнений: название -> количество подходов
    private Map<String, Long> topExercises = new HashMap<>();

    // Средний вес по упражнениям: название -> средний вес
    private Map<String, BigDecimal> averageWeights = new HashMap<>();

    // Активность за последние 30 дней: дата -> количество тренировок
    private Map<String, Long> activityByDate = new HashMap<>();

    // Топ учеников (для тренера): email -> количество тренировок
    private Map<String, Long> topStudents = new HashMap<>();

    // Конструктор
    public StatisticsDto() {
    }

    // Getters & Setters
    public Long getTotalWorkouts() {
        return totalWorkouts;
    }

    public void setTotalWorkouts(Long totalWorkouts) {
        this.totalWorkouts = totalWorkouts;
    }

    public Long getTotalSets() {
        return totalSets;
    }

    public void setTotalSets(Long totalSets) {
        this.totalSets = totalSets;
    }

    public Long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(Long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public Map<String, Long> getTopExercises() {
        return topExercises;
    }

    public void setTopExercises(Map<String, Long> topExercises) {
        this.topExercises = topExercises;
    }

    public Map<String, BigDecimal> getAverageWeights() {
        return averageWeights;
    }

    public void setAverageWeights(Map<String, BigDecimal> averageWeights) {
        this.averageWeights = averageWeights;
    }

    public Map<String, Long> getActivityByDate() {
        return activityByDate;
    }

    public void setActivityByDate(Map<String, Long> activityByDate) {
        this.activityByDate = activityByDate;
    }

    public Map<String, Long> getTopStudents() {
        return topStudents;
    }

    public void setTopStudents(Map<String, Long> topStudents) {
        this.topStudents = topStudents;
    }
}