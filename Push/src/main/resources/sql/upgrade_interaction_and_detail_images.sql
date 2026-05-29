-- Run this SQL manually in database `gemaning`

CREATE TABLE IF NOT EXISTS tb_game_detail_image (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  game_id BIGINT NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_game_id (game_id),
  CONSTRAINT fk_detail_image_game FOREIGN KEY (game_id) REFERENCES tb_game(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_game_like (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  game_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_game_user (game_id, user_id),
  KEY idx_like_game_id (game_id),
  KEY idx_like_user_id (user_id),
  CONSTRAINT fk_game_like_game FOREIGN KEY (game_id) REFERENCES tb_game(id) ON DELETE CASCADE,
  CONSTRAINT fk_game_like_user FOREIGN KEY (user_id) REFERENCES tb_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_game_favorite (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  game_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_game_user (game_id, user_id),
  KEY idx_fav_game_id (game_id),
  KEY idx_fav_user_id (user_id),
  CONSTRAINT fk_game_fav_game FOREIGN KEY (game_id) REFERENCES tb_game(id) ON DELETE CASCADE,
  CONSTRAINT fk_game_fav_user FOREIGN KEY (user_id) REFERENCES tb_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_game_rating (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  game_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  score INT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_game_user (game_id, user_id),
  KEY idx_rating_game_id (game_id),
  KEY idx_rating_user_id (user_id),
  CONSTRAINT fk_game_rating_game FOREIGN KEY (game_id) REFERENCES tb_game(id) ON DELETE CASCADE,
  CONSTRAINT fk_game_rating_user FOREIGN KEY (user_id) REFERENCES tb_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tb_game_comment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  game_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  parent_id BIGINT NOT NULL DEFAULT 0,
  reply_to_user_id BIGINT NULL,
  content VARCHAR(1000) NOT NULL,
  like_count BIGINT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_comment_game_id (game_id),
  KEY idx_comment_parent_id (parent_id),
  KEY idx_comment_user_id (user_id),
  CONSTRAINT fk_game_comment_game FOREIGN KEY (game_id) REFERENCES tb_game(id) ON DELETE CASCADE,
  CONSTRAINT fk_game_comment_user FOREIGN KEY (user_id) REFERENCES tb_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_game_comment_reply_to_user FOREIGN KEY (reply_to_user_id) REFERENCES tb_user(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Compatibility upgrade for existing tb_game_comment table
ALTER TABLE tb_game_comment ADD COLUMN IF NOT EXISTS parent_id BIGINT NOT NULL DEFAULT 0 AFTER user_id;
ALTER TABLE tb_game_comment ADD COLUMN IF NOT EXISTS reply_to_user_id BIGINT NULL AFTER parent_id;
ALTER TABLE tb_game_comment ADD COLUMN IF NOT EXISTS like_count BIGINT NOT NULL DEFAULT 0 AFTER content;
ALTER TABLE tb_game_comment ADD KEY idx_comment_parent_id (parent_id);

CREATE TABLE IF NOT EXISTS tb_game_comment_like (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  comment_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_comment_user (comment_id, user_id),
  KEY idx_comment_like_comment_id (comment_id),
  KEY idx_comment_like_user_id (user_id),
  CONSTRAINT fk_comment_like_comment FOREIGN KEY (comment_id) REFERENCES tb_game_comment(id) ON DELETE CASCADE,
  CONSTRAINT fk_comment_like_user FOREIGN KEY (user_id) REFERENCES tb_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

