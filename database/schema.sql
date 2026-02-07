-- Create Database
CREATE DATABASE GymTracker;
GO

USE GymTracker;
GO

-- Create Login and User
CREATE LOGIN gym_user WITH PASSWORD = 'YOUR_PASSWORD_HERE';
CREATE USER gym_user FOR LOGIN gym_user;
GO

GRANT SELECT, INSERT, UPDATE, DELETE ON SCHEMA::dbo TO gym_user;
GO

-- Users table
CREATE TABLE users (
                       id BIGINT IDENTITY(1,1) PRIMARY KEY,
                       email NVARCHAR(255) NOT NULL UNIQUE,
                       password_hash NVARCHAR(255) NOT NULL,
                       role NVARCHAR(50) NOT NULL,
                       created_at DATETIME2 DEFAULT GETDATE()
);

-- Exercises table
CREATE TABLE exercises (
                           id BIGINT IDENTITY(1,1) PRIMARY KEY,
                           name NVARCHAR(255) NOT NULL,
                           muscle_group NVARCHAR(100),
                           description NVARCHAR(MAX),
                           created_at DATETIME2 DEFAULT GETDATE()
);

-- Workouts table
CREATE TABLE workouts (
                          id BIGINT IDENTITY(1,1) PRIMARY KEY,
                          user_id BIGINT NOT NULL,
                          workout_date DATE NOT NULL,
                          note NVARCHAR(MAX),
                          trainer_comment NVARCHAR(MAX),
                          created_at DATETIME2 DEFAULT GETDATE(),
                          FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Workout Sets table
CREATE TABLE workout_sets (
                              id BIGINT IDENTITY(1,1) PRIMARY KEY,
                              workout_id BIGINT NOT NULL,
                              exercise_id BIGINT NOT NULL,
                              set_number INT NOT NULL,
                              reps INT NOT NULL,
                              weight DECIMAL(5,2) NOT NULL,
                              comment NVARCHAR(MAX),
                              FOREIGN KEY (workout_id) REFERENCES workouts(id) ON DELETE CASCADE,
                              FOREIGN KEY (exercise_id) REFERENCES exercises(id)
);