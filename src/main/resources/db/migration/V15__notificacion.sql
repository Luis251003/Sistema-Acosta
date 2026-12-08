-- PROPOSITO: CREAR ENTIDADES RELACIONADAS CON LA NOTIFICACION
-- FECHA: 03 DE DICIEMBRE DE 2026
-- AUTOR: LUIS CABRERA

CREATE TABLE IF NOT EXISTS tb_notificaciones (
      id_notificacion    BIGINT       NOT NULL AUTO_INCREMENT,
      id_usuario         BIGINT       NOT NULL REFERENCES tb_usuarios(id_usuario),
      id_operacion       BIGINT       NOT NULL REFERENCES tb_operaciones(id_operacion),
      tipo               VARCHAR(30)  NOT NULL,
      titulo             VARCHAR(120) NOT NULL,
      mensaje            VARCHAR(300) NOT NULL,
      leida              BOOLEAN      NOT NULL DEFAULT FALSE,
      fecha_hora_lectura TIMESTAMP,
      estado_push        VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE', -- PENDIENTE, ENVIADO, FALLIDO
      intentos_push      INTEGER      NOT NULL DEFAULT 0,
      fecha_envio_push   TIMESTAMP,
      enviado_at         TIMESTAMP    NOT NULL,
      created_at         TIMESTAMP    NOT NULL DEFAULT NOW(),
      updated_at         TIMESTAMP    NOT NULL DEFAULT NOW(),

      PRIMARY KEY (id_notificacion)


) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tb_dispositivos_usuario (
     id_dispositivo     BIGINT       NOT NULL AUTO_INCREMENT,
     id_usuario         BIGINT       NOT NULL REFERENCES tb_usuarios(id_usuario),
     token_fcm          VARCHAR(255) NOT NULL UNIQUE,
     activo             BOOLEAN      NOT NULL DEFAULT TRUE,
     created_at         TIMESTAMP    NOT NULL DEFAULT NOW(),
     updated_at         TIMESTAMP    NOT NULL DEFAULT NOW(),

     PRIMARY KEY (id_dispositivo)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;