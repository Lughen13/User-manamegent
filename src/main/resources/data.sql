-- ========================================
-- TEDDIT - DATI INIZIALI
-- ========================================

-- 1. UTENTI

INSERT INTO users
(username, name, surname, email, password, active, created_at)
VALUES
('luca', 'Luca', 'Loi', 'luca@teddit.local',
 'NO_LOGIN', TRUE, CURRENT_TIMESTAMP);

INSERT INTO users
(username, name, surname, email, password, active, created_at)
VALUES
('mario', 'Mario', 'Rossi', 'mario@teddit.local',
 'NO_LOGIN', TRUE, CURRENT_TIMESTAMP);

INSERT INTO users
(username, name, surname, email, password, active, created_at)
VALUES
('anna', 'Anna', 'Bianchi', 'anna@teddit.local',
 'NO_LOGIN', TRUE, CURRENT_TIMESTAMP);


-- 2. COMMUNITY

INSERT INTO communities
(name, description, created_at)
VALUES
('Java', 'Community dedicata a Java e Spring Boot',
 CURRENT_TIMESTAMP);

INSERT INTO communities
(name, description, created_at)
VALUES
('Technology', 'Tecnologia, programmazione e innovazione',
 CURRENT_TIMESTAMP);

INSERT INTO communities
(name, description, created_at)
VALUES
('Gaming', 'Videogiochi, console e PC gaming',
 CURRENT_TIMESTAMP);


-- 3. ISCRIZIONI

INSERT INTO membership
(user_id, community_id, role, joined_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'luca'),
 (SELECT id FROM communities WHERE name = 'Java'),
 'MEMBER',
 CURRENT_TIMESTAMP
);

INSERT INTO membership
(user_id, community_id, role, joined_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'mario'),
 (SELECT id FROM communities WHERE name = 'Java'),
 'MEMBER',
 CURRENT_TIMESTAMP
);

INSERT INTO membership
(user_id, community_id, role, joined_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'anna'),
 (SELECT id FROM communities WHERE name = 'Gaming'),
 'MEMBER',
 CURRENT_TIMESTAMP
);


-- 4. POST

INSERT INTO posts
(user_id, community_id, title, content, created_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'luca'),
 (SELECT id FROM communities WHERE name = 'Java'),
 'Benvenuti su Teddit!',
 'Questo è il nostro primo post.',
 CURRENT_TIMESTAMP
);

INSERT INTO posts
(user_id, community_id, title, content, created_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'mario'),
 (SELECT id FROM communities WHERE name = 'Java'),
 'Spring Boot 4',
 'Parliamo delle novità di Spring Boot.',
 CURRENT_TIMESTAMP
);

INSERT INTO posts
(user_id, community_id, title, content, created_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'anna'),
 (SELECT id FROM communities WHERE name = 'Gaming'),
 'Qual è il vostro gioco preferito?',
 'Condividiamo i nostri videogiochi preferiti.',
 CURRENT_TIMESTAMP
);


-- 5. COMMENTI

INSERT INTO comments
(user_id, post_id, content, created_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'mario'),
 (SELECT id FROM posts
  WHERE title = 'Benvenuti su Teddit!'),
 'Ottimo lavoro!',
 CURRENT_TIMESTAMP
);

INSERT INTO comments
(user_id, post_id, content, created_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'anna'),
 (SELECT id FROM posts
  WHERE title = 'Benvenuti su Teddit!'),
 'Finalmente Teddit!',
 CURRENT_TIMESTAMP
);


-- 6. VOTI SUI POST

INSERT INTO post_votes
(user_id, post_id, vote_value, created_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'mario'),
 (SELECT id FROM posts
  WHERE title = 'Benvenuti su Teddit!'),
 1,
 CURRENT_TIMESTAMP
);

INSERT INTO post_votes
(user_id, post_id, vote_value, created_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'anna'),
 (SELECT id FROM posts
  WHERE title = 'Benvenuti su Teddit!'),
 1,
 CURRENT_TIMESTAMP
);


-- 7. VOTI SUI COMMENTI

INSERT INTO comment_votes
(user_id, comment_id, vote_value, created_at)
VALUES
(
 (SELECT id FROM users WHERE username = 'luca'),
 (SELECT id FROM comments
  WHERE content = 'Ottimo lavoro!'),
 1,
 CURRENT_TIMESTAMP
);
