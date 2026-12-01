-- PROPOSITO: CREAR ENTIDAD DE EVENTO OPERACION
-- FECHA: 29 DE NOVIEMBRE 2026
-- AUTOR: LUIS CABRERA

-- TIPO EVENTO
CREATE TABLE IF NOT EXISTS tb_tipo_eventos (
     id_tipo_evento BIGINT NOT NULL AUTO_INCREMENT,

     codigo VARCHAR(50) NOT NULL,
     nombre VARCHAR(255) NOT NULL,
     activo BOOLEAN NOT NULL,

     PRIMARY KEY (id_tipo_evento),

     CONSTRAINT uk_tipo_eventos_codigo
         UNIQUE (codigo),

     CONSTRAINT uk_tipo_eventos_nombre
         UNIQUE (nombre)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- VIAJES
CREATE TABLE IF NOT EXISTS tb_viajes (
       id_viaje BIGINT NOT NULL AUTO_INCREMENT,

       estado VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADO',

       hora_llegada_partida DATETIME NULL,
       hora_salida_partida DATETIME NULL,
       hora_llegada_destino DATETIME NULL,
       hora_planificada_llegada DATETIME NULL,
       eta_actual DATETIME NULL,

       retraso_minutos INT NULL,

       nivel_retraso VARCHAR(30) NOT NULL DEFAULT 'A_TIEMPO',

       created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
       updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
           ON UPDATE CURRENT_TIMESTAMP,

       id_flota_detalle BIGINT NOT NULL,

       PRIMARY KEY (id_viaje),

       CONSTRAINT uk_viajes_id_flota_detalle
           UNIQUE (id_flota_detalle),

       CONSTRAINT fk_viajes_flota_detalle
       FOREIGN KEY (id_flota_detalle)
       REFERENCES tb_flotas_detalle (id_flota_detalle)
            ON DELETE RESTRICT
            ON UPDATE CASCADE

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- VIAJES EVENTOS

CREATE TABLE IF NOT EXISTS tb_viajes_eventos (
       id_viaje_evento BIGINT NOT NULL AUTO_INCREMENT,

       id_viaje BIGINT NOT NULL,
       id_evento BIGINT NOT NULL,

       fecha_hora_evento DATETIME NOT NULL,

       latitud DECIMAL(10, 7) NOT NULL,
       longitud DECIMAL(10, 7) NOT NULL,

       observacion VARCHAR(1000) NULL,

       created_at DATETIME NOT NULL,

       PRIMARY KEY (id_viaje_evento),

       CONSTRAINT fk_viajes_eventos_viaje
           FOREIGN KEY (id_viaje)
               REFERENCES tb_viajes (id_viaje)
               ON DELETE CASCADE
               ON UPDATE CASCADE,

       CONSTRAINT fk_viajes_eventos_tipo_evento
           FOREIGN KEY (id_evento)
               REFERENCES tb_tipo_eventos (id_tipo_evento)
               ON DELETE RESTRICT
               ON UPDATE CASCADE

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;