-- =============================================
-- BASE DE DATOS: SIGE Gestión Ciudadana
-- Versión: 3.1
-- Descripción: Sistema de gestión ciudadana multiorganización
-- Historial de correcciones:
--   v1.0 → Modelo base
--   v2.0 → Nomenclatura homogénea, domicilios separados,
--           comunidad normalizada, regla promotor principal
--   v3.0 → Validaciones CHECK de formato (teléfono, correo, CP, CURP)
--           ENUMs reemplazados por catálogos extensibles
--           Control de acceso a datos sensibles (clasificación + vistas)
--   v3.1 → Control de acceso simplificado: solo columna nivel_privacidad_datos
--           (sin vistas). La lógica de filtrado se delega a la capa de aplicación.
-- =============================================

-- Eliminar la base de datos si existe
DROP DATABASE IF EXISTS sige_gestion_ciudadana;

-- Crear la base de datos
CREATE DATABASE IF NOT EXISTS sige_gestion_ciudadana
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Eliminar el usuario si ya existe
DROP USER IF EXISTS 'sige_dev'@'localhost';

-- Crear el usuario
CREATE USER 'sige_dev'@'localhost' IDENTIFIED BY 'dev_password';

-- Dar permisos
GRANT ALL PRIVILEGES ON sige_gestion_ciudadana.* TO 'sige_dev'@'localhost';

-- Aplicar cambios (opcional en MySQL moderno)
FLUSH PRIVILEGES;

USE sige_gestion_ciudadana;

-- =============================================
-- SECCIÓN 1: CATÁLOGOS
-- Reemplazan todos los ENUM del modelo anterior.
-- Ventaja: agregar o modificar valores no requiere ALTER TABLE,
-- solo un INSERT en el catálogo correspondiente.
-- Cada catálogo tiene: clave corta (para FK), etiqueta legible,
-- orden de presentación y bandera de activo.
-- =============================================

-- Catálogo: tipos de organización
CREATE TABLE cat_tipo_organizacion (
    id_tipo       TINYINT      PRIMARY KEY AUTO_INCREMENT,
    clave         VARCHAR(30)  UNIQUE NOT NULL,
    etiqueta      VARCHAR(100) NOT NULL,
    orden         TINYINT      DEFAULT 0,
    activo        BOOLEAN      DEFAULT TRUE
) ENGINE=InnoDB;

INSERT INTO cat_tipo_organizacion (clave, etiqueta, orden) VALUES
('PARTIDO',    'Partido Político',  1),
('ASOC_CIVIL', 'Asociación Civil',  2),
('MOVIMIENTO', 'Movimiento Social', 3),
('OTRO',       'Otro',              99);

-- Catálogo: estatus de promotor
CREATE TABLE cat_estatus_promotor (
    id_estatus    TINYINT      PRIMARY KEY AUTO_INCREMENT,
    clave         VARCHAR(30)  UNIQUE NOT NULL,
    etiqueta      VARCHAR(60)  NOT NULL,
    orden         TINYINT      DEFAULT 0,
    activo        BOOLEAN      DEFAULT TRUE
) ENGINE=InnoDB;

INSERT INTO cat_estatus_promotor (clave, etiqueta, orden) VALUES
('ACTIVO',     'Activo',     1),
('INACTIVO',   'Inactivo',   2),
('SUSPENDIDO', 'Suspendido', 3);

-- Catálogo: tipo de vínculo ciudadano-promotor
CREATE TABLE cat_tipo_vinculo (
    id_tipo   TINYINT      PRIMARY KEY AUTO_INCREMENT,
    clave     VARCHAR(30)  UNIQUE NOT NULL,
    etiqueta  VARCHAR(60)  NOT NULL,
    orden     TINYINT      DEFAULT 0,
    activo    BOOLEAN      DEFAULT TRUE
) ENGINE=InnoDB;

INSERT INTO cat_tipo_vinculo (clave, etiqueta, orden) VALUES
('AMIGO',    'Amigo',    1),
('FAMILIAR', 'Familiar', 2),
('CONOCIDO', 'Conocido', 3),
('VECINO',   'Vecino',   4),
('OTRO',     'Otro',     99);

-- Catálogo: medio de contacto preferido
CREATE TABLE cat_medio_contacto (
    id_medio  TINYINT      PRIMARY KEY AUTO_INCREMENT,
    clave     VARCHAR(30)  UNIQUE NOT NULL,
    etiqueta  VARCHAR(60)  NOT NULL,
    orden     TINYINT      DEFAULT 0,
    activo    BOOLEAN      DEFAULT TRUE
) ENGINE=InnoDB;

INSERT INTO cat_medio_contacto (clave, etiqueta, orden) VALUES
('TELEFONO',    'Teléfono',   1),
('WHATSAPP',    'WhatsApp',   2),
('EMAIL',       'Email',      3),
('VISITA',      'Visita',     4),
('INDISTINTO',  'Indistinto', 5);

-- Catálogo: tipo de actividad de seguimiento
CREATE TABLE cat_tipo_actividad (
    id_tipo   TINYINT      PRIMARY KEY AUTO_INCREMENT,
    clave     VARCHAR(30)  UNIQUE NOT NULL,
    etiqueta  VARCHAR(60)  NOT NULL,
    orden     TINYINT      DEFAULT 0,
    activo    BOOLEAN      DEFAULT TRUE
) ENGINE=InnoDB;

INSERT INTO cat_tipo_actividad (clave, etiqueta, orden) VALUES
('VISITA',        'Visita',               1),
('LLAMADA',       'Llamada',              2),
('WHATSAPP',      'WhatsApp',             3),
('REUNION',       'Reunión',              4),
('EVENTO',        'Evento',               5),
('ADMINISTRATIVA','Tarea administrativa', 6);

-- Catálogo: resultado de actividad
CREATE TABLE cat_resultado_actividad (
    id_resultado  TINYINT      PRIMARY KEY AUTO_INCREMENT,
    clave         VARCHAR(30)  UNIQUE NOT NULL,
    etiqueta      VARCHAR(60)  NOT NULL,
    orden         TINYINT      DEFAULT 0,
    activo        BOOLEAN      DEFAULT TRUE
) ENGINE=InnoDB;

INSERT INTO cat_resultado_actividad (clave, etiqueta, orden) VALUES
('PENDIENTE',     'Pendiente',      1),
('EXITOSA',       'Exitosa',        2),
('NO_CONTACTADO', 'No contactado',  3),
('RECHAZADA',     'Rechazada',      4),
('REAGENDADA',    'Reagendada',     5);

-- Catálogo: estatus de acción comunitaria
CREATE TABLE cat_estatus_accion (
    id_estatus  TINYINT      PRIMARY KEY AUTO_INCREMENT,
    clave       VARCHAR(30)  UNIQUE NOT NULL,
    etiqueta    VARCHAR(60)  NOT NULL,
    orden       TINYINT      DEFAULT 0,
    activo      BOOLEAN      DEFAULT TRUE
) ENGINE=InnoDB;

INSERT INTO cat_estatus_accion (clave, etiqueta, orden) VALUES
('PENDIENTE',   'Pendiente',  1),
('EN_PROCESO',  'En proceso', 2),
('CONCLUIDA',   'Concluida',  3),
('CANCELADA',   'Cancelada',  4);

-- Catálogo: tipo de notificación
CREATE TABLE cat_tipo_notificacion (
    id_tipo   TINYINT      PRIMARY KEY AUTO_INCREMENT,
    clave     VARCHAR(40)  UNIQUE NOT NULL,
    etiqueta  VARCHAR(80)  NOT NULL,
    orden     TINYINT      DEFAULT 0,
    activo    BOOLEAN      DEFAULT TRUE
) ENGINE=InnoDB;

INSERT INTO cat_tipo_notificacion (clave, etiqueta, orden) VALUES
('BAJA_ACTIVIDAD',       'Baja actividad',           1),
('SIN_SEGUIMIENTO',      'Sección sin seguimiento',  2),
('TAREA_PENDIENTE',      'Tarea pendiente',           3),
('CARGA_MAX_ALCANZADA',  'Carga máxima alcanzada',   4),
('SISTEMA',              'Sistema',                   5);

-- =============================================
-- SECCIÓN 2: TABLAS BASE
-- =============================================

-- Tabla: organizaciones
CREATE TABLE organizaciones (
    id_organizacion     INT          PRIMARY KEY AUTO_INCREMENT,
    nombre_organizacion VARCHAR(150) NOT NULL,
    id_tipo_organizacion TINYINT     NOT NULL,              -- antes ENUM
    partido_politico    VARCHAR(100) NULL,
    localidad           VARCHAR(150) NOT NULL,
    contrato_inicio     DATE         NOT NULL,
    contrato_fin        DATE         NULL,
    contrato_activo     BOOLEAN      DEFAULT TRUE,
    configuracion       JSON         NULL,
    fecha_registro      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    id_registrado_por   INT          NULL,
    FOREIGN KEY (id_tipo_organizacion) REFERENCES cat_tipo_organizacion(id_tipo),
    INDEX idx_organizacion_activa (contrato_activo)
) ENGINE=InnoDB;

-- Tabla: roles
CREATE TABLE roles (
    id_rol       INT          PRIMARY KEY AUTO_INCREMENT,
    nombre_rol   VARCHAR(50)  UNIQUE NOT NULL,
    descripcion  VARCHAR(255) NULL,
    nivel_acceso TINYINT      NOT NULL CHECK (nivel_acceso BETWEEN 1 AND 10),
    permisos     JSON         NULL
) ENGINE=InnoDB;

-- Tabla: usuarios
-- Validaciones:
--   correo_electronico → patrón básico con @ y al menos un punto tras él
--   telefono           → exactamente 10 dígitos numéricos
CREATE TABLE usuarios (
    id_usuario                 INT          PRIMARY KEY AUTO_INCREMENT,
    id_organizacion            INT          NOT NULL,
    nombre_usuario             VARCHAR(30)  UNIQUE NOT NULL,
    correo_electronico         VARCHAR(100) UNIQUE NOT NULL,
    contrasena_hash            VARCHAR(255) NOT NULL,
    nombre_completo            VARCHAR(150) NOT NULL,
    telefono                   VARCHAR(10)  NULL,
    id_rol                     INT          NOT NULL,
    activo                     BOOLEAN      DEFAULT TRUE,
    fecha_registro             TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso              TIMESTAMP    NULL,
    intentos_fallidos          TINYINT      DEFAULT 0,
    bloqueado_hasta            TIMESTAMP    NULL,
    requiere_cambio_contrasena BOOLEAN      DEFAULT FALSE,
    fecha_cambio_contrasena    TIMESTAMP    NULL,
    -- Validación de formato de correo: requiere texto@texto.texto
    CONSTRAINT chk_usuario_correo
        CHECK (correo_electronico REGEXP '^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$'),
    -- Validación de teléfono: exactamente 10 dígitos
    CONSTRAINT chk_usuario_telefono
        CHECK (telefono IS NULL OR telefono REGEXP '^[0-9]{10}$'),
    FOREIGN KEY (id_organizacion) REFERENCES organizaciones(id_organizacion),
    FOREIGN KEY (id_rol)          REFERENCES roles(id_rol),
    INDEX idx_usuario_organizacion (id_organizacion),
    INDEX idx_usuario_activo       (activo)
) ENGINE=InnoDB;

-- FK diferida de organizaciones hacia usuarios
ALTER TABLE organizaciones
    ADD FOREIGN KEY (id_registrado_por) REFERENCES usuarios(id_usuario);

-- =============================================
-- SECCIÓN 3: TABLAS GEOGRÁFICAS
-- =============================================

CREATE TABLE secciones (
    id_seccion       INT          PRIMARY KEY AUTO_INCREMENT,
    id_organizacion  INT          NOT NULL,
    numero_seccion   VARCHAR(10)  NOT NULL,
    comunidad        VARCHAR(100) NOT NULL,
    municipio        VARCHAR(100) NULL,
    distrito_local   VARCHAR(10)  NULL,
    distrito_federal VARCHAR(10)  NULL,
    activo           BOOLEAN      DEFAULT TRUE,
    fecha_registro   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_organizacion) REFERENCES organizaciones(id_organizacion),
    UNIQUE KEY uk_seccion_organizacion (id_organizacion, numero_seccion),
    INDEX idx_seccion_comunidad (comunidad)
) ENGINE=InnoDB;

-- =============================================
-- SECCIÓN 4: TABLAS OPERATIVAS
-- =============================================

-- Tabla: ciudadanos
-- Validaciones:
--   telefono_principal / secundario → exactamente 10 dígitos
--   correo_electronico             → patrón básico con @ y punto
--   curp                           → exactamente 18 caracteres alfanuméricos
--
-- Control de acceso a datos sensibles:
--   nivel_privacidad_datos → indica qué nivel de rol mínimo puede ver
--   los datos de contacto de este ciudadano (teléfono, correo).
--   El acceso real se refuerza con las vistas de la Sección 7.
--   Valores sugeridos: 1=público interno, 3=promotor+, 5=coordinador+, 7=admin
CREATE TABLE ciudadanos (
    id_ciudadano              INT          PRIMARY KEY AUTO_INCREMENT,
    id_organizacion           INT          NOT NULL,
    nombre                    VARCHAR(50)  NOT NULL,
    apellido_paterno          VARCHAR(50)  NOT NULL,
    apellido_materno          VARCHAR(50)  NULL,
    fecha_nacimiento          DATE         NULL,
    curp                      CHAR(18)     NULL,
    telefono_principal        VARCHAR(10)  NOT NULL,
    telefono_secundario       VARCHAR(10)  NULL,
    correo_electronico        VARCHAR(100) NULL,
    id_seccion                INT          NULL,
    consentimiento            BOOLEAN      DEFAULT FALSE,
    fecha_consentimiento      TIMESTAMP    NULL,
    id_medio_contacto         TINYINT      NOT NULL DEFAULT 5, -- 5 = Indistinto
    horario_contacto          VARCHAR(50)  NULL,
    -- Control de acceso a datos sensibles:
    -- Define el nivel_acceso mínimo del rol necesario para ver
    -- curp, teléfono y correo de este ciudadano.
    -- La capa de aplicación compara: usuario.rol.nivel_acceso >= este valor.
    nivel_privacidad_datos    TINYINT      NOT NULL DEFAULT 3
                              CHECK (nivel_privacidad_datos BETWEEN 1 AND 10),
    activo                    BOOLEAN      DEFAULT TRUE,
    fecha_registro            TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion       TIMESTAMP    NULL ON UPDATE CURRENT_TIMESTAMP,
    -- Validaciones de formato
    CONSTRAINT chk_ciudadano_tel_principal
        CHECK (telefono_principal REGEXP '^[0-9]{10}$'),
    CONSTRAINT chk_ciudadano_tel_secundario
        CHECK (telefono_secundario IS NULL OR telefono_secundario REGEXP '^[0-9]{10}$'),
    CONSTRAINT chk_ciudadano_correo
        CHECK (correo_electronico IS NULL
               OR correo_electronico REGEXP '^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$'),
    -- CURP mexicano: 4 letras + 6 dígitos + 6 alfanuméricos + 2 dígitos
    CONSTRAINT chk_ciudadano_curp
        CHECK (curp IS NULL OR curp REGEXP '^[A-Z]{4}[0-9]{6}[A-Z0-9]{8}$'),
    FOREIGN KEY (id_organizacion)  REFERENCES organizaciones(id_organizacion),
    FOREIGN KEY (id_seccion)       REFERENCES secciones(id_seccion),
    FOREIGN KEY (id_medio_contacto) REFERENCES cat_medio_contacto(id_medio),
    INDEX idx_ciudadano_organizacion (id_organizacion),
    INDEX idx_ciudadano_telefono     (telefono_principal),
    INDEX idx_ciudadano_nombre       (nombre, apellido_paterno)
) ENGINE=InnoDB;

-- Tabla: domicilios
-- Historial de domicilios; activo=TRUE indica el vigente.
-- Validación: código postal de exactamente 5 dígitos.
CREATE TABLE domicilios (
    id_domicilio         INT          PRIMARY KEY AUTO_INCREMENT,
    id_ciudadano         INT          NOT NULL,
    calle                VARCHAR(150) NULL,
    numero_exterior      VARCHAR(10)  NULL,
    numero_interior      VARCHAR(10)  NULL,
    colonia              VARCHAR(100) NULL,
    codigo_postal        CHAR(5)      NULL,
    referencia_domicilio TEXT         NULL,
    activo               BOOLEAN      DEFAULT TRUE,
    fecha_inicio         DATE         NOT NULL,
    fecha_fin            DATE         NULL,
    id_registrado_por    INT          NULL,
    fecha_registro       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_domicilio_cp
        CHECK (codigo_postal IS NULL OR codigo_postal REGEXP '^[0-9]{5}$'),
    FOREIGN KEY (id_ciudadano)      REFERENCES ciudadanos(id_ciudadano) ON DELETE CASCADE,
    FOREIGN KEY (id_registrado_por) REFERENCES usuarios(id_usuario),
    INDEX idx_domicilio_ciudadano (id_ciudadano),
    INDEX idx_domicilio_activo    (activo)
) ENGINE=InnoDB;

-- Tabla: etiquetas
CREATE TABLE etiquetas (
    id_etiqueta     INT          PRIMARY KEY AUTO_INCREMENT,
    id_organizacion INT          NOT NULL,
    nombre_etiqueta VARCHAR(50)  NOT NULL,
    descripcion     VARCHAR(255) NULL,
    color           VARCHAR(7)   NULL,
    activo          BOOLEAN      DEFAULT TRUE,
    CONSTRAINT chk_etiqueta_color
        CHECK (color IS NULL OR color REGEXP '^#[0-9A-Fa-f]{6}$'),
    FOREIGN KEY (id_organizacion) REFERENCES organizaciones(id_organizacion),
    UNIQUE KEY uk_etiqueta_organizacion (id_organizacion, nombre_etiqueta)
) ENGINE=InnoDB;

-- Tabla: ciudadano_etiquetas
CREATE TABLE ciudadano_etiquetas (
    id_ciudadano     INT       NOT NULL,
    id_etiqueta      INT       NOT NULL,
    fecha_asignacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_asignado_por  INT       NULL,
    PRIMARY KEY (id_ciudadano, id_etiqueta),
    FOREIGN KEY (id_ciudadano)   REFERENCES ciudadanos(id_ciudadano) ON DELETE CASCADE,
    FOREIGN KEY (id_etiqueta)    REFERENCES etiquetas(id_etiqueta),
    FOREIGN KEY (id_asignado_por) REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

-- Tabla: promotores
-- Validaciones: teléfono 10 dígitos, correo con formato.
CREATE TABLE promotores (
    id_promotor            INT          PRIMARY KEY AUTO_INCREMENT,
    id_organizacion        INT          NOT NULL,
    id_usuario             INT          UNIQUE NULL,
    nombre                 VARCHAR(50)  NOT NULL,
    apellido_paterno       VARCHAR(50)  NOT NULL,
    apellido_materno       VARCHAR(50)  NULL,
    telefono               VARCHAR(10)  NOT NULL,
    correo_electronico     VARCHAR(100) UNIQUE NULL,
    fecha_ingreso          DATE         NOT NULL,
    id_estatus             TINYINT      NOT NULL DEFAULT 1, -- 1 = Activo
    carga_maxima_contactos SMALLINT     DEFAULT 100,
    notas_internas         TEXT         NULL,
    fecha_registro         TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_promotor_telefono
        CHECK (telefono REGEXP '^[0-9]{10}$'),
    CONSTRAINT chk_promotor_correo
        CHECK (correo_electronico IS NULL
               OR correo_electronico REGEXP '^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$'),
    FOREIGN KEY (id_organizacion) REFERENCES organizaciones(id_organizacion),
    FOREIGN KEY (id_usuario)      REFERENCES usuarios(id_usuario),
    FOREIGN KEY (id_estatus)      REFERENCES cat_estatus_promotor(id_estatus),
    INDEX idx_promotor_organizacion (id_organizacion),
    INDEX idx_promotor_estatus      (id_estatus)
) ENGINE=InnoDB;

-- Tabla: asignacion_secciones_promotor
CREATE TABLE asignacion_secciones_promotor (
    id_asignacion   INT     PRIMARY KEY AUTO_INCREMENT,
    id_promotor     INT     NOT NULL,
    id_seccion      INT     NOT NULL,
    fecha_inicio    DATE    NOT NULL,
    fecha_fin       DATE    NULL,
    activo          BOOLEAN DEFAULT TRUE,
    motivo          TEXT    NULL,
    id_asignado_por INT     NOT NULL,
    fecha_registro  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_promotor)     REFERENCES promotores(id_promotor),
    FOREIGN KEY (id_seccion)      REFERENCES secciones(id_seccion),
    FOREIGN KEY (id_asignado_por) REFERENCES usuarios(id_usuario),
    UNIQUE KEY uk_asignacion_activa (id_promotor, id_seccion, activo)
) ENGINE=InnoDB;

-- Tabla: ciudadano_promotor
-- Regla de negocio: un solo promotor activo con es_principal=TRUE
-- por ciudadano. Reforzado con triggers en la Sección 5.
CREATE TABLE ciudadano_promotor (
    id_relacion       INT     PRIMARY KEY AUTO_INCREMENT,
    id_ciudadano      INT     NOT NULL,
    id_promotor       INT     NOT NULL,
    id_tipo_vinculo   TINYINT NOT NULL,               -- antes ENUM
    es_principal      BOOLEAN DEFAULT FALSE,
    fecha_inicio      DATE    NOT NULL,
    fecha_fin         DATE    NULL,
    motivo            TEXT    NULL,
    id_autorizado_por INT     NULL,
    activo            BOOLEAN DEFAULT TRUE,
    fecha_registro    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_ciudadano)      REFERENCES ciudadanos(id_ciudadano),
    FOREIGN KEY (id_promotor)       REFERENCES promotores(id_promotor),
    FOREIGN KEY (id_tipo_vinculo)   REFERENCES cat_tipo_vinculo(id_tipo),
    FOREIGN KEY (id_autorizado_por) REFERENCES usuarios(id_usuario),
    INDEX idx_relacion_activa (activo)
) ENGINE=InnoDB;

-- =============================================
-- SECCIÓN 5: REGLAS DE NEGOCIO (TRIGGERS)
-- =============================================

DELIMITER $$

-- Promotor principal único — INSERT
CREATE TRIGGER trg_valida_promotor_principal
BEFORE INSERT ON ciudadano_promotor
FOR EACH ROW
BEGIN
    DECLARE v_count INT;
    IF NEW.es_principal = TRUE AND NEW.activo = TRUE THEN
        SELECT COUNT(*) INTO v_count
        FROM ciudadano_promotor
        WHERE id_ciudadano = NEW.id_ciudadano
          AND es_principal  = TRUE
          AND activo        = TRUE;
        IF v_count > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'El ciudadano ya cuenta con un promotor principal activo. Desactive el actual antes de asignar uno nuevo.';
        END IF;
    END IF;
END$$

-- Promotor principal único — UPDATE
CREATE TRIGGER trg_valida_promotor_principal_upd
BEFORE UPDATE ON ciudadano_promotor
FOR EACH ROW
BEGIN
    DECLARE v_count INT;
    IF NEW.es_principal = TRUE AND NEW.activo = TRUE THEN
        SELECT COUNT(*) INTO v_count
        FROM ciudadano_promotor
        WHERE id_ciudadano = NEW.id_ciudadano
          AND es_principal  = TRUE
          AND activo        = TRUE
          AND id_relacion  != NEW.id_relacion;
        IF v_count > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'El ciudadano ya cuenta con un promotor principal activo. Desactive el actual antes de asignar uno nuevo.';
        END IF;
    END IF;
END$$


-- Evita eliminar el promotor principal sin un relevo activo
CREATE TRIGGER trg_valida_promotor_principal_del
BEFORE DELETE ON ciudadano_promotor
FOR EACH ROW
BEGIN
    -- Solo aplica si la relación que se borra
    -- era la del promotor principal activo
    IF OLD.es_principal = TRUE AND OLD.activo = TRUE THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede eliminar el promotor principal activo. '
                               'Desactívelo o reasigne el rol principal antes de borrar.';
    END IF;
END$$

DELIMITER ;


-- =============================================
-- SECCIÓN 6: TABLAS DE SEGUIMIENTO Y ACTIVIDADES
-- =============================================

-- Tabla: acciones_comunitarias
CREATE TABLE acciones_comunitarias (
    id_accion             INT          PRIMARY KEY AUTO_INCREMENT,
    id_organizacion       INT          NOT NULL,
    nombre                VARCHAR(200) NOT NULL,
    descripcion           TEXT         NULL,
    tipo                  VARCHAR(50)  NULL,
    fecha_inicio          DATE         NULL,
    fecha_fin             DATE         NULL,
    id_responsable        INT          NULL,
    id_estatus_accion     TINYINT      NOT NULL DEFAULT 1, -- 1 = Pendiente
    notas_administrativas TEXT         NULL,
    fecha_registro        TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    id_registrado_por     INT          NULL,
    FOREIGN KEY (id_organizacion)   REFERENCES organizaciones(id_organizacion),
    FOREIGN KEY (id_responsable)    REFERENCES usuarios(id_usuario),
    FOREIGN KEY (id_registrado_por) REFERENCES usuarios(id_usuario),
    FOREIGN KEY (id_estatus_accion) REFERENCES cat_estatus_accion(id_estatus),
    INDEX idx_accion_organizacion (id_organizacion),
    INDEX idx_accion_estatus      (id_estatus_accion)
) ENGINE=InnoDB;

-- Tabla: participacion_acciones
CREATE TABLE participacion_acciones (
    id_participacion    INT     PRIMARY KEY AUTO_INCREMENT,
    id_accion           INT     NOT NULL,
    id_ciudadano        INT     NOT NULL,
    fecha_participacion DATE    NOT NULL,
    confirmado          BOOLEAN DEFAULT FALSE,
    observaciones       TEXT    NULL,
    id_registrado_por   INT     NULL,
    fecha_registro      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_accion)          REFERENCES acciones_comunitarias(id_accion),
    FOREIGN KEY (id_ciudadano)       REFERENCES ciudadanos(id_ciudadano),
    FOREIGN KEY (id_registrado_por)  REFERENCES usuarios(id_usuario),
    UNIQUE KEY uk_participacion (id_accion, id_ciudadano)
) ENGINE=InnoDB;

-- Tabla: seguimiento_actividades
CREATE TABLE seguimiento_actividades (
    id_actividad            INT          PRIMARY KEY AUTO_INCREMENT,
    id_ciudadano            INT          NULL,
    id_promotor             INT          NOT NULL,
    id_tipo_actividad       TINYINT      NOT NULL,       -- antes ENUM tipo
    titulo                  VARCHAR(200) NOT NULL,
    descripcion             TEXT         NULL,
    fecha_programada        DATE         NOT NULL,
    hora_programada         TIME         NULL,
    fecha_realizacion       DATE         NULL,
    id_resultado_actividad  TINYINT      NOT NULL DEFAULT 1, -- 1 = Pendiente
    observaciones_resultado TEXT         NULL,
    reagendada_para         DATE         NULL,
    fecha_registro          TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    id_registrado_por       INT          NULL,
    FOREIGN KEY (id_ciudadano)           REFERENCES ciudadanos(id_ciudadano),
    FOREIGN KEY (id_promotor)            REFERENCES promotores(id_promotor),
    FOREIGN KEY (id_tipo_actividad)      REFERENCES cat_tipo_actividad(id_tipo),
    FOREIGN KEY (id_resultado_actividad) REFERENCES cat_resultado_actividad(id_resultado),
    FOREIGN KEY (id_registrado_por)      REFERENCES usuarios(id_usuario),
    INDEX idx_actividad_fecha     (fecha_programada),
    INDEX idx_actividad_promotor  (id_promotor),
    INDEX idx_actividad_resultado (id_resultado_actividad)
) ENGINE=InnoDB;

-- =============================================
-- SECCIÓN 7: AUDITORÍA Y NOTIFICACIONES
-- =============================================

-- Tabla: bitacora
CREATE TABLE bitacora (
    id_bitacora    INT         PRIMARY KEY AUTO_INCREMENT,
    id_usuario     INT         NOT NULL,
    accion         VARCHAR(50) NOT NULL,
    tabla_afectada VARCHAR(50) NULL,
    id_registro    INT         NULL,
    datos_previos  JSON        NULL,
    datos_nuevos   JSON        NULL,
    direccion_ip   VARCHAR(45) NULL,
    agente_usuario TEXT        NULL,
    fecha          TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    INDEX idx_bitacora_usuario (id_usuario),
    INDEX idx_bitacora_fecha   (fecha),
    INDEX idx_bitacora_tabla   (tabla_afectada)
) ENGINE=InnoDB;

-- Tabla: notificaciones
CREATE TABLE notificaciones (
    id_notificacion    INT     PRIMARY KEY AUTO_INCREMENT,
    id_usuario_destino INT     NOT NULL,
    id_tipo_notif      TINYINT NOT NULL,               -- antes ENUM tipo
    mensaje            TEXT    NOT NULL,
    leido              BOOLEAN DEFAULT FALSE,
    fecha_leido        TIMESTAMP NULL,
    fecha_notificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario_destino) REFERENCES usuarios(id_usuario),
    FOREIGN KEY (id_tipo_notif)      REFERENCES cat_tipo_notificacion(id_tipo),
    INDEX idx_notificacion_usuario (id_usuario_destino),
    INDEX idx_notificacion_leido   (leido)
) ENGINE=InnoDB;

-- =============================================
-- SECCIÓN 8: CONTROL DE ACCESO A DATOS SENSIBLES
-- Estrategia: columna de clasificación en tabla (nivel_privacidad_datos).
--
-- El campo nivel_privacidad_datos en ciudadanos (TINYINT 1-10) indica
-- el nivel_acceso mínimo de rol requerido para leer los campos sensibles
-- de ese ciudadano: curp, telefono_principal, telefono_secundario,
-- correo_electronico.
--
-- Correspondencia sugerida con los roles del sistema:
--   1  → Consultor y superiores pueden ver el dato
--   3  → Promotor y superiores (valor por defecto)
--   5  → Coordinador y superiores
--   7  → Administrador Organización y superiores
--   10 → Solo Administrador Sistema
--
-- Responsabilidad de la capa de aplicación:
--   Al recuperar un ciudadano, comparar:
--     usuario.rol.nivel_acceso >= ciudadano.nivel_privacidad_datos
--   Si la condición es FALSE, los campos sensibles NO deben incluirse
--   en la respuesta de la API ni mostrarse en la interfaz.
--   Esta lógica debe aplicarse en el servicio de backend, no en el cliente.
--
-- Nota: el campo consentimiento registra si el ciudadano autorizó
-- el uso de sus datos. La aplicación debe verificar consentimiento = TRUE
-- antes de utilizar los datos de contacto para cualquier comunicación.
-- =============================================

-- =============================================
-- SECCIÓN 9: DATOS INICIALES
-- =============================================


-- 1. Insertar roles
INSERT INTO roles (nombre_rol, descripcion, nivel_acceso, permisos) VALUES
('Administrador Sistema',     'Acceso total al sistema',                        10, '{"todo": true}'),
('Coordinador General',       'Gestión de organizaciones y supervisión',          8, '{"organizaciones": "all", "usuarios": "all"}'),
('Administrador Organización','Administración de una organización específica',    7, '{"organizacion": "admin"}'),
('Coordinador',               'Coordinación de promotores y seguimiento',         5, '{"promotores": "all", "seguimiento": "all"}'),
('Promotor',                  'Gestión de ciudadanos y actividades',              3, '{"ciudadanos": "crud", "actividades": "crud"}'),
('Consultor',                 'Solo consulta de información',                     1, '{"read": "all"}');

-- 2. Insertar organización (con id_registrado_por NULL por ahora)
INSERT INTO organizaciones (
    nombre_organizacion,
    id_tipo_organizacion,
    partido_politico,
    localidad,
    contrato_inicio,
    contrato_fin,
    contrato_activo,
    id_registrado_por
) VALUES (
    'Organización Ejemplo SIGE',
    1,  -- Partido Político
    'Partido de Ejemplo',
    'Zumpango, Estado de México',
    '2024-01-01',  -- Fecha fija para consistencia
    '2025-01-01',
    TRUE,
    NULL
);

-- 3. Insertar usuario administrador (con la organización que acabamos de crear)
-- Nota: Debes generar un hash real de contraseña. Este es solo un ejemplo.
INSERT INTO usuarios (
    id_organizacion, 
    nombre_usuario, 
    correo_electronico, 
    contrasena_hash, 
    nombre_completo, 
    telefono, 
    id_rol,
    activo
) VALUES (
    1,                       -- ID de la organización que acabamos de insertar
    'admin_root',            
    'admin@sistema.com',     
    '$2a$12$g/5q4o3bAPdJP7zuMgNf4u1ZPhu382Dm5w0nn2SX5y5FzzMfch/qq', -- Hash de ejemplo
    'Administrador Global',  
    '5512345678',            
    1,  -- Rol Administrador Sistema
    TRUE
);

-- 4. Actualizar la organización con el usuario que la registró
UPDATE organizaciones 
SET id_registrado_por = 1  -- Asumiendo que el usuario admin_root tiene id_usuario = 1
WHERE id_organizacion = 1;

-- 5. Ahora sí, puedes hacer tus pruebas (PRUEBAS 1 y PRUEBAS 2)

-- PRUEBAS 1
SELECT * FROM roles;
SHOW TABLES FROM sige_gestion_ciudadana;


SHOW TRIGGERS;


-- 


-- PRUEBAS 2

-- Secciones de prueba
INSERT INTO secciones (id_organizacion, numero_seccion, comunidad, municipio, activo) VALUES
(1, '0101', 'Col. Centro',        'Zumpango', TRUE),
(1, '0102', 'Col. San Juan',      'Zumpango', TRUE),
(1, '0103', 'Col. Las Flores',    'Zumpango', TRUE),
(1, '0104', 'Col. El Mirador',    'Zumpango', TRUE);

-- Ciudadanos de prueba
INSERT INTO ciudadanos (
    id_organizacion, nombre, apellido_paterno, apellido_materno,
    fecha_nacimiento, telefono_principal, correo_electronico,
    id_seccion, consentimiento, id_medio_contacto,
    nivel_privacidad_datos, activo
) VALUES
(1, 'Juan',    'García',    'López',    '1990-05-15', '5512345601', 'juan.garcia@gmail.com',    1, TRUE,  1, 3, TRUE),
(1, 'María',   'Hernández', 'Torres',   '1985-08-22', '5512345602', 'maria.hernandez@gmail.com',1, TRUE,  2, 3, TRUE),
(1, 'Carlos',  'Martínez',  'Ruiz',     '1992-03-10', '5512345603', NULL,                       2, FALSE, 5, 3, TRUE),
(1, 'Ana',     'López',     'Sánchez',  '1988-11-30', '5512345604', 'ana.lopez@hotmail.com',    2, TRUE,  3, 3, TRUE),
(1, 'Pedro',   'Ramírez',   'González', '1995-07-04', '5512345605', NULL,                       3, FALSE, 4, 3, TRUE),
(1, 'Laura',   'Torres',    'Jiménez',  '1993-01-18', '5512345606', 'laura.torres@gmail.com',   3, TRUE,  2, 3, TRUE),
(1, 'Roberto', 'Flores',    'Morales',  '1987-09-25', '5512345607', NULL,                       4, FALSE, 5, 5, TRUE),
(1, 'Sandra',  'Díaz',      'Vargas',   '1991-12-08', '5512345608', 'sandra.diaz@gmail.com',    4, TRUE,  1, 3, TRUE);

-- Promotores de prueba
INSERT INTO promotores (
    id_organizacion, nombre, apellido_paterno, apellido_materno,
    telefono, correo_electronico, fecha_ingreso, id_estatus, carga_maxima_contactos
) VALUES
(1, 'Luis',    'Mendoza',  'Castro',   '5598765401', 'luis.mendoza@sige.local',   '2024-01-15', 1, 100),
(1, 'Carmen',  'Reyes',    'Medina',   '5598765402', 'carmen.reyes@sige.local',   '2024-02-01', 1, 80),
(1, 'Miguel',  'Vargas',   'Ortiz',    '5598765403', 'miguel.vargas@sige.local',  '2024-03-10', 1, 120),
(1, 'Patricia','Guzmán',   'Navarro',  '5598765404', 'patricia.guzman@sige.local','2024-01-20', 2, 100);


SELECT COUNT(*) AS secciones   FROM secciones   WHERE id_organizacion = 1;
SELECT COUNT(*) AS ciudadanos  FROM ciudadanos   WHERE id_organizacion = 1;
SELECT COUNT(*) AS promotores  FROM promotores   WHERE id_organizacion = 1;


SELECT * FROM usuarios;
SELECT * FROM ciudadanos;
SELECT * FROM promotores;

ALTER TABLE promotores 
ADD COLUMN activo BOOLEAN DEFAULT TRUE NOT NULL;


SELECT * FROM usuarios;

UPDATE usuarios
SET contrasena_hash = '$2a$12$g/5q4o3bAPdJP7zuMgNf4u1ZPhu382Dm5w0nn2SX5y5FzzMfch/qq'
WHERE nombre_usuario = 'admin_root';
SELECT nombre_usuario, contrasena_hash FROM usuarios WHERE nombre_usuario = 'admin_root';

SELECT LENGTH(nombre_usuario) FROM usuarios WHERE nombre_usuario = 'admin_root';

SELECT * FROM asignacion_secciones_promotor;

-- 