-- =====================================================
--  Plataforma de Streaming Musical - Esquema (MySQL 8)
-- =====================================================
DROP DATABASE IF EXISTS streaming_musical;
CREATE DATABASE streaming_musical CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE streaming_musical;

-- Herança Usuario -> UsuarioFree / UsuarioPremium: tabela única (coluna "tipo")
CREATE TABLE usuario (
  id                 INT AUTO_INCREMENT PRIMARY KEY,
  nome               VARCHAR(100) NOT NULL,
  email              VARCHAR(120) NOT NULL UNIQUE,
  data_cadastro      DATE         NOT NULL,
  tipo               ENUM('FREE','PREMIUM') NOT NULL,
  limite_pulos_hora  INT      NULL,
  offline_habilitado BOOLEAN  NULL
) ENGINE=InnoDB;

CREATE TABLE plano (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  nome             VARCHAR(50)  NOT NULL UNIQUE,
  preco_mensal     DECIMAL(8,2) NOT NULL,
  qualidade_audio  ENUM('NORMAL','ALTA','MUITO_ALTA') NOT NULL,
  max_dispositivos INT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE assinatura (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  usuario_id  INT  NOT NULL,
  plano_id    INT  NOT NULL,
  data_inicio DATE NOT NULL,
  data_fim    DATE NULL,
  status      ENUM('ATIVA','CANCELADA','EXPIRADA') NOT NULL,
  FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
  FOREIGN KEY (plano_id)   REFERENCES plano(id)
) ENGINE=InnoDB;

CREATE TABLE artista (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  nome       VARCHAR(120) NOT NULL,
  pais       VARCHAR(60),
  seguidores INT NOT NULL DEFAULT 0,
  spotify_id VARCHAR(30) UNIQUE
) ENGINE=InnoDB;

CREATE TABLE genero (
  id   INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(60) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE album (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  artista_id      INT NOT NULL,
  titulo          VARCHAR(150) NOT NULL,
  data_lancamento DATE,
  capa_url        VARCHAR(255),
  spotify_id      VARCHAR(30) UNIQUE,
  FOREIGN KEY (artista_id) REFERENCES artista(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Composição: a música não existe sem o álbum
CREATE TABLE musica (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  album_id      INT NOT NULL,
  titulo        VARCHAR(150) NOT NULL,
  duracao_ms    INT NOT NULL,
  numero_faixa  INT NOT NULL,
  popularidade  INT NOT NULL DEFAULT 0,
  explicita     BOOLEAN NOT NULL DEFAULT FALSE,
  spotify_id    VARCHAR(30) UNIQUE,
  FOREIGN KEY (album_id) REFERENCES album(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE musica_artista (
  musica_id  INT NOT NULL,
  artista_id INT NOT NULL,
  papel      ENUM('PRINCIPAL','PARTICIPACAO') NOT NULL,
  PRIMARY KEY (musica_id, artista_id),
  FOREIGN KEY (musica_id)  REFERENCES musica(id)  ON DELETE CASCADE,
  FOREIGN KEY (artista_id) REFERENCES artista(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE musica_genero (
  musica_id INT NOT NULL,
  genero_id INT NOT NULL,
  PRIMARY KEY (musica_id, genero_id),
  FOREIGN KEY (musica_id) REFERENCES musica(id) ON DELETE CASCADE,
  FOREIGN KEY (genero_id) REFERENCES genero(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE artista_genero (
  artista_id INT NOT NULL,
  genero_id  INT NOT NULL,
  PRIMARY KEY (artista_id, genero_id),
  FOREIGN KEY (artista_id) REFERENCES artista(id) ON DELETE CASCADE,
  FOREIGN KEY (genero_id)  REFERENCES genero(id)  ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE playlist (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  usuario_id   INT NOT NULL,
  nome         VARCHAR(100) NOT NULL,
  descricao    VARCHAR(255),
  publica      BOOLEAN NOT NULL DEFAULT TRUE,
  data_criacao DATE NOT NULL,
  FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE playlist_musica (
  playlist_id INT NOT NULL,
  musica_id   INT NOT NULL,
  posicao     INT NOT NULL,
  data_adicao DATETIME NOT NULL,
  PRIMARY KEY (playlist_id, musica_id),
  FOREIGN KEY (playlist_id) REFERENCES playlist(id) ON DELETE CASCADE,
  FOREIGN KEY (musica_id)   REFERENCES musica(id)   ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE reproducao (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id       INT NOT NULL,
  musica_id        INT NOT NULL,
  data_hora        DATETIME NOT NULL,
  segundos_ouvidos INT NOT NULL,
  dispositivo      VARCHAR(30),
  FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
  FOREIGN KEY (musica_id)  REFERENCES musica(id)  ON DELETE CASCADE,
  INDEX idx_repr_data (data_hora)
) ENGINE=InnoDB;

CREATE TABLE curtida (
  usuario_id   INT NOT NULL,
  musica_id    INT NOT NULL,
  data_curtida DATETIME NOT NULL,
  PRIMARY KEY (usuario_id, musica_id),
  FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
  FOREIGN KEY (musica_id)  REFERENCES musica(id)  ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE usuario_segue_artista (
  usuario_id   INT NOT NULL,
  artista_id   INT NOT NULL,
  data_seguida DATE NOT NULL,
  PRIMARY KEY (usuario_id, artista_id),
  FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
  FOREIGN KEY (artista_id) REFERENCES artista(id) ON DELETE CASCADE
) ENGINE=InnoDB;
