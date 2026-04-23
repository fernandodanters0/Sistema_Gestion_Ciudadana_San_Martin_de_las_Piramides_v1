-- Al inicio de V4__datos_iniciales.sql
SET FOREIGN_KEY_CHECKS = 0; -- Desactivar temporalmente para evitar errores de llaves foráneas
TRUNCATE TABLE roles;       -- Borra todo el contenido de la tabla
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO roles (nombre_rol, descripcion, nivel_acceso, permisos) VALUES
                                                                        ('Administrador Sistema',      'Acceso total al sistema',                        10, '{"todo": true}'),
                                                                        ('Coordinador General',        'Gestión de organizaciones y supervisión',          8, '{"organizaciones": "all", "usuarios": "all"}'),
                                                                        ('Administrador Organización', 'Administración de una organización específica',    7, '{"organizacion": "admin"}'),
                                                                        ('Coordinador',                'Coordinación de promotores y seguimiento',         5, '{"promotores": "all", "seguimiento": "all"}'),
                                                                        ('Promotor',                   'Gestión de ciudadanos y actividades',              3, '{"ciudadanos": "crud", "actividades": "crud"}'),
                                                                        ('Consultor',                  'Solo consulta de información',                     1, '{"read": "all"}');

INSERT INTO organizaciones (nombre_organizacion, id_tipo_organizacion, localidad, contrato_inicio, contrato_activo) VALUES
    ('Organización Principal', 1, 'Ciudad de México', '2024-01-01', TRUE);

INSERT INTO usuarios (
    id_organizacion, nombre_usuario, correo_electronico,
    contrasena_hash, nombre_completo, id_rol,
    activo, requiere_cambio_contrasena
) VALUES (
             1,
             'superadmin',
             'admin@sige.local',
             '$2a$10$8.uEqn96Z7I.p8J6G5D7du.P5t8G0K8J3u5uU7L8K5X5D6C7B8A9',
             'Super Administrador',
             1,
             TRUE,
             TRUE
         );
