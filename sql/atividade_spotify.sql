USE streaming_musical;

DROP TEMPORARY TABLE IF EXISTS tmp_seed_spotify_users;
CREATE TEMPORARY TABLE tmp_seed_spotify_users (
  seq INT NOT NULL PRIMARY KEY,
  usuario_id INT NOT NULL,
  data_cadastro DATE NOT NULL
);

DROP TEMPORARY TABLE IF EXISTS tmp_seed_spotify_tracks;
CREATE TEMPORARY TABLE tmp_seed_spotify_tracks (
  seq INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  musica_id INT NOT NULL,
  duracao_segundos INT NOT NULL
);

INSERT INTO tmp_seed_spotify_tracks (musica_id, duracao_segundos)
SELECT id, GREATEST(1, FLOOR(duracao_ms / 1000))
FROM musica
WHERE spotify_id IS NOT NULL;

DROP PROCEDURE IF EXISTS seed_spotify_activity;
DELIMITER $$
CREATE PROCEDURE seed_spotify_activity()
BEGIN
  DECLARE i INT DEFAULT 1;
  DECLARE j INT DEFAULT 1;
  DECLARE v_tipo VARCHAR(8);
  DECLARE v_email VARCHAR(120);
  DECLARE v_nome VARCHAR(100);
  DECLARE v_cadastro DATE;
  DECLARE v_usuario_id INT;
  DECLARE v_plano_id INT;
  DECLARE v_total_musicas INT;
  DECLARE v_usuario_seq INT;
  DECLARE v_musica_seq INT;
  DECLARE v_musica_id INT;
  DECLARE v_duracao INT;
  DECLARE v_segundos INT;
  DECLARE v_inicio DATETIME;
  DECLARE v_reproducao DATETIME;
  DECLARE v_intervalo INT;
  DECLARE v_transacao_iniciada BOOLEAN DEFAULT FALSE;

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    IF v_transacao_iniciada THEN
      ROLLBACK;
    END IF;
    RESIGNAL;
  END;

  SELECT COUNT(*) INTO v_total_musicas FROM tmp_seed_spotify_tracks;
  IF v_total_musicas = 0 THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Importe faixas do Spotify antes de gerar reproducoes.';
  END IF;

  START TRANSACTION;
  SET v_transacao_iniciada = TRUE;

  INSERT IGNORE INTO plano (nome, preco_mensal, qualidade_audio, max_dispositivos)
  VALUES ('Individual', 21.90, 'ALTA', 1);
  SELECT id INTO v_plano_id FROM plano WHERE nome = 'Individual';

  DELETE FROM usuario
  WHERE email LIKE 'demo.spotify.%@example.invalid';

  SET i = 1;
  WHILE i <= 40 DO
    SET v_tipo = IF(i <= 28, 'PREMIUM', 'FREE');
    SET v_email = CONCAT('demo.spotify.', LPAD(i, 2, '0'), '@example.invalid');
    SET v_nome = CONCAT('Ouvinte Spotify ', LPAD(i, 2, '0'));
    SET v_cadastro = DATE_SUB(CURDATE(), INTERVAL FLOOR(RAND() * 365) DAY);

    INSERT INTO usuario
      (nome, email, data_cadastro, tipo, limite_pulos_hora, offline_habilitado)
    VALUES
      (v_nome, v_email, v_cadastro, v_tipo,
       IF(v_tipo = 'FREE', 6, NULL),
       IF(v_tipo = 'PREMIUM', RAND() >= 0.5, NULL));

    SELECT id INTO v_usuario_id FROM usuario WHERE email = v_email;
    INSERT INTO tmp_seed_spotify_users (seq, usuario_id, data_cadastro)
    VALUES (i, v_usuario_id, v_cadastro);

    IF v_tipo = 'PREMIUM' THEN
      INSERT INTO assinatura (usuario_id, plano_id, data_inicio, data_fim, status)
      VALUES (v_usuario_id, v_plano_id, v_cadastro, NULL, 'ATIVA');
    END IF;

    SET i = i + 1;
  END WHILE;

  WHILE j <= 4500 DO
    SET v_usuario_seq = 1 + FLOOR(RAND() * 40);
    SELECT usuario_id, data_cadastro
      INTO v_usuario_id, v_cadastro
    FROM tmp_seed_spotify_users
    WHERE seq = v_usuario_seq;

    SET v_musica_seq = 1 + FLOOR(RAND() * v_total_musicas);
    SELECT musica_id, duracao_segundos
      INTO v_musica_id, v_duracao
    FROM tmp_seed_spotify_tracks
    WHERE seq = v_musica_seq;

    IF RAND() < 0.7 OR v_duracao <= 30 THEN
      SET v_segundos = v_duracao;
    ELSE
      SET v_segundos = 30 + FLOOR(RAND() * (v_duracao - 29));
    END IF;

    SET v_inicio = GREATEST(v_cadastro, DATE_SUB(NOW(), INTERVAL 180 DAY));
    SET v_intervalo = GREATEST(0, TIMESTAMPDIFF(SECOND, v_inicio, NOW()));
    SET v_reproducao = DATE_ADD(v_inicio, INTERVAL FLOOR(RAND() * (v_intervalo + 1)) SECOND);

    INSERT INTO reproducao
      (usuario_id, musica_id, data_hora, segundos_ouvidos, dispositivo)
    VALUES
      (v_usuario_id, v_musica_id, v_reproducao, v_segundos,
       ELT(1 + FLOOR(RAND() * 4), 'Celular', 'Computador', 'Smart TV', 'Carro'));

    SET j = j + 1;
  END WHILE;

  COMMIT;
  SET v_transacao_iniciada = FALSE;
END$$
DELIMITER ;

CALL seed_spotify_activity();
DROP PROCEDURE seed_spotify_activity;

SELECT
  (SELECT COUNT(*) FROM usuario WHERE email LIKE 'demo.spotify.%@example.invalid') AS usuarios_demo,
  (SELECT COUNT(*) FROM usuario WHERE email LIKE 'demo.spotify.%@example.invalid' AND tipo = 'FREE') AS usuarios_free,
  (SELECT COUNT(*) FROM usuario WHERE email LIKE 'demo.spotify.%@example.invalid' AND tipo = 'PREMIUM') AS usuarios_premium,
  (SELECT COUNT(*) FROM reproducao r JOIN usuario u ON u.id = r.usuario_id
   WHERE u.email LIKE 'demo.spotify.%@example.invalid') AS reproducoes_demo;
