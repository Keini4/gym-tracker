USE GymTracker;
GO

-- Insert test users
-- Password for user1@mail.com: "password"
INSERT INTO users (email, password_hash, role, created_at)
VALUES ('user1@mail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IaGsWfJnpWqVLGdNv2P.5WaV8bLz8O', 'USER', GETDATE());

-- Password for admin@gym.local: "admin123"
INSERT INTO users (email, password_hash, role, created_at)
VALUES ('admin@gym.local', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cyhQQH/z5WNVX3G5rNv4S.TfuYj8q', 'ADMIN', GETDATE());

-- Insert sample exercises
INSERT INTO exercises (name, muscle_group, description, created_at) VALUES
                                                                        ('Жим лежа', 'Грудь', 'Базовое упражнение для грудных мышц', GETDATE()),
                                                                        ('Приседания', 'Ноги', 'Базовое упражнение для ног', GETDATE()),
                                                                        ('Становая тяга', 'Спина', 'Базовое упражнение для спины', GETDATE()),
                                                                        ('Жим стоя', 'Плечи', 'Жим штанги стоя', GETDATE()),
                                                                        ('Подтягивания', 'Спина', 'Подтягивания на турнике', GETDATE()),
                                                                        ('Отжимания на брусьях', 'Грудь', 'Отжимания на брусьях', GETDATE());