-- База данных редактора аудио (по ER-диаграмме)
CREATE DATABASE IF NOT EXISTS audio_editor
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE audio_editor;

-- Пользователь
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Трек
CREATE TABLE IF NOT EXISTS tracks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    artist VARCHAR(255),
    album VARCHAR(255),
    genre VARCHAR(100),
    release_year INT,
    duration_sec INT NOT NULL,
    file_path VARCHAR(500) NOT NULL,   -- текущая версия файла
    cover_path VARCHAR(500),           -- текущая обложка
    status VARCHAR(20) NOT NULL DEFAULT 'READY',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Обложки
CREATE TABLE IF NOT EXISTS covers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    track_id INT NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    mime_type VARCHAR(50) NOT NULL,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (track_id) REFERENCES tracks(id) ON DELETE CASCADE
);

-- История обработок
CREATE TABLE IF NOT EXISTS audio_edits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    track_id INT NOT NULL,
    edit_type VARCHAR(30) NOT NULL,
    parameters VARCHAR(500),
    result_path VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (track_id) REFERENCES tracks(id) ON DELETE CASCADE
);

-- Лог действий
CREATE TABLE IF NOT EXISTS operations_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    track_id INT NULL,                 -- NULL, если трек удален
    action VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    -- запись о действии остается после удаления трека
    FOREIGN KEY (track_id) REFERENCES tracks(id) ON DELETE SET NULL
);
