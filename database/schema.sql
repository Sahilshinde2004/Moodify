CREATE DATABASE IF NOT EXISTS moodify
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE moodify;

CREATE TABLE IF NOT EXISTS moods (
    mood_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS songs (
    song_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    artist VARCHAR(150) NOT NULL,
    album VARCHAR(150),
    duration_seconds INT,
    CONSTRAINT chk_songs_duration CHECK (duration_seconds IS NULL OR duration_seconds > 0)
);

CREATE TABLE IF NOT EXISTS song_moods (
    song_id INT NOT NULL,
    mood_id INT NOT NULL,
    PRIMARY KEY (song_id, mood_id),
    CONSTRAINT fk_song_moods_song
        FOREIGN KEY (song_id) REFERENCES songs(song_id) ON DELETE CASCADE,
    CONSTRAINT fk_song_moods_mood
        FOREIGN KEY (mood_id) REFERENCES moods(mood_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS favorites (
    favorite_id INT AUTO_INCREMENT PRIMARY KEY,
    song_id INT NOT NULL,
    saved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_favorites_song UNIQUE (song_id),
    CONSTRAINT fk_favorites_song
        FOREIGN KEY (song_id) REFERENCES songs(song_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS listening_history (
    history_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    song_id INT NOT NULL,
    mood_id INT,
    played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_history_played_at (played_at),
    CONSTRAINT fk_history_song
        FOREIGN KEY (song_id) REFERENCES songs(song_id) ON DELETE CASCADE,
    CONSTRAINT fk_history_mood
        FOREIGN KEY (mood_id) REFERENCES moods(mood_id) ON DELETE SET NULL
);

INSERT IGNORE INTO moods (name) VALUES
    ('Happy'),
    ('Sad'),
    ('Relaxed'),
    ('Energetic'),
    ('Romantic');

INSERT INTO songs (title, artist, album, duration_seconds)
SELECT seed.title, seed.artist, seed.album, seed.duration_seconds
FROM (
    SELECT 'Open Window Morning' AS title, 'The Sunlit Lines' AS artist, 'Small Beginnings' AS album, 205 AS duration_seconds
    UNION ALL SELECT 'Bright Side of the Street', 'Paper Kites Club', 'Good Days Ahead', 192
    UNION ALL SELECT 'Blue Room Rain', 'Mira North', 'Quiet Weather', 228
    UNION ALL SELECT 'Last Train Home', 'The Evening Letters', 'After the Station', 214
    UNION ALL SELECT 'Still Water', 'Cedar and Coast', 'Slow Light', 240
    UNION ALL SELECT 'A Place to Breathe', 'Juniper Vale', 'Soft Horizons', 198
    UNION ALL SELECT 'Running Toward Dawn', 'Signal Fires', 'Wide Awake', 221
    UNION ALL SELECT 'Electric Horizon', 'Neon Orchard', 'Moving Forward', 207
    UNION ALL SELECT 'Between Two Stars', 'The Velvet Hour', 'Close to Midnight', 232
    UNION ALL SELECT 'A Letter in Spring', 'June and the Blue', 'Little Promises', 216
) AS seed
WHERE NOT EXISTS (
    SELECT 1
    FROM songs existing
    WHERE existing.title = seed.title AND existing.artist = seed.artist
);

INSERT IGNORE INTO song_moods (song_id, mood_id)
SELECT s.song_id, m.mood_id
FROM (
    SELECT 'Open Window Morning' AS title, 'The Sunlit Lines' AS artist, 'Happy' AS mood_name
    UNION ALL SELECT 'Bright Side of the Street', 'Paper Kites Club', 'Happy'
    UNION ALL SELECT 'Blue Room Rain', 'Mira North', 'Sad'
    UNION ALL SELECT 'Last Train Home', 'The Evening Letters', 'Sad'
    UNION ALL SELECT 'Still Water', 'Cedar and Coast', 'Relaxed'
    UNION ALL SELECT 'A Place to Breathe', 'Juniper Vale', 'Relaxed'
    UNION ALL SELECT 'Running Toward Dawn', 'Signal Fires', 'Energetic'
    UNION ALL SELECT 'Electric Horizon', 'Neon Orchard', 'Energetic'
    UNION ALL SELECT 'Between Two Stars', 'The Velvet Hour', 'Romantic'
    UNION ALL SELECT 'A Letter in Spring', 'June and the Blue', 'Romantic'
    UNION ALL SELECT 'Open Window Morning', 'The Sunlit Lines', 'Energetic'
    UNION ALL SELECT 'Still Water', 'Cedar and Coast', 'Sad'
) AS seed
JOIN songs s ON s.title = seed.title AND s.artist = seed.artist
JOIN moods m ON m.name = seed.mood_name;
