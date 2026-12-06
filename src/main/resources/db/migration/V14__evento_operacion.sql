-- PROPOSITO: CREAR ENTIDADES RELACIONADAS AL VIAJE Y SUS EVENTOS
-- FECHA: 02 DE DICIEMBRE DE 2026
-- AUTOR: LUIS CABRERA

-- TIPO EVENTO
CREATE TABLE IF NOT EXISTS tb_tipos_evento (
     id_tipo_evento  BIGINT       NOT NULL AUTO_INCREMENT,
     codigo          VARCHAR(30)  NOT NULL,
     nombre          VARCHAR(100) NOT NULL,
     es_hito         BOOLEAN      NOT NULL,
     es_final        BOOLEAN      NOT NULL,
     genera_alerta   BOOLEAN      NOT NULL,
     orden_secuencia INT          NULL,
     activo          BOOLEAN      NOT NULL DEFAULT TRUE,

     PRIMARY KEY (id_tipo_evento),
     CONSTRAINT uk_tipo_evento_codigo UNIQUE (codigo),
     CONSTRAINT uk_tipo_evento_nombre UNIQUE (nombre),

     CONSTRAINT ck_evento_operacion_tipo CHECK (codigo IN (
       'INICIO_VIAJE', 'LLEGADA_TERMINAL', 'RECOJO_CONTENEDOR',
       'SALIDA_TERMINAL', 'LLEGADA_ALMACEN',
       'PARADA', 'TRAFICO', 'INCIDENCIA'
     ))

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO tb_tipos_evento VALUES
(1,'INICIO_VIAJE','Inicio del Viaje',true,false,true,10,true),
(2, 'LLEGADA_TERMINAL', 'Llegada a Terminal', true, false, false, 20, true),
(3, 'RECOJO_CONTENEDOR', 'Contenedor Cargado', true, false, false, 30, true),
(4, 'SALIDA_TERMINAL', 'Salida de Terminal', true, false, false, 40, true),
(5, 'LLEGADA_ALMACEN', 'Llegada a Almacén', true, true, true, 50, true),
(6, 'PARADA', 'Parada', false, false, false, null, true),
(7, 'TRAFICO', 'Tráfico', false, false, true, null, true),
(8, 'INCIDENCIA', 'Incidencia', false, false, true, null, true);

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

       created_at DATETIME NOT NULL,
       updated_at DATETIME NOT NULL,

       id_flota_detalle BIGINT NOT NULL,

       PRIMARY KEY (id_viaje),

       CONSTRAINT uk_viajes_flota_detalle
       UNIQUE (id_flota_detalle),

       CONSTRAINT fk_viajes_flota_detalle
       FOREIGN KEY (id_flota_detalle)
       REFERENCES tb_flotas_detalle(id_flota_detalle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- EVENTOS OPERACION
CREATE TABLE IF NOT EXISTS tb_eventos_operacion (
      id_evento_operacion BIGINT        NOT NULL AUTO_INCREMENT,
      fecha_hora_evento   DATETIME      NOT NULL,
      latitud             DECIMAL(10,7) NOT NULL,
      longitud            DECIMAL(10,7) NOT NULL,
      observacion         VARCHAR(1000) NULL,
      created_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
      id_viaje            BIGINT        NOT NULL,
      uuid_registro       VARCHAR(36)   NOT NULL,
      id_tipo_evento      BIGINT        NOT NULL,
      motivo_parada       VARCHAR(20),
      nivel_congestion    VARCHAR(20),
      causa_trafico       VARCHAR(20),
      tipo_incidencia     VARCHAR(20),
      puede_continuar     BOOLEAN,

      PRIMARY KEY (id_evento_operacion),
      CONSTRAINT uk_evento_operacion_uuid UNIQUE (uuid_registro),

      CONSTRAINT fk_evento_operacion_viaje
      FOREIGN KEY (id_viaje) REFERENCES tb_viajes (id_viaje),

      CONSTRAINT fk_evento_operacion_tipo
      FOREIGN KEY (id_tipo_evento) REFERENCES tb_tipos_evento (id_tipo_evento)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- FOTOS
CREATE TABLE IF NOT EXISTS tb_eventos_operacion_fotos (
        id_evento_foto BIGINT NOT NULL AUTO_INCREMENT,

        nombre_archivo VARCHAR(255) NOT NULL,
        ruta_archivo VARCHAR(255) NOT NULL,
        tipo_contenido VARCHAR(255) NOT NULL,

        uuid_registro VARCHAR(255) NULL,

        id_evento_operacion BIGINT NOT NULL,

        PRIMARY KEY (id_evento_foto),

        CONSTRAINT uk_eventos_operacion_fotos_uuid
        UNIQUE (uuid_registro),

        CONSTRAINT fk_eventos_operacion_fotos_evento
        FOREIGN KEY (id_evento_operacion)
        REFERENCES tb_eventos_operacion(id_evento_operacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;