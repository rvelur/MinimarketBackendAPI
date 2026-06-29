-- 1. Registrar Roles obligatorios
INSERT INTO rol (id, nombre) VALUES (1, 'ADMINISTRADOR');
INSERT INTO rol (id, nombre) VALUES (2, 'CAJERO');

-- 2. Registrar Usuarios (Contraseña encriptada exacta de '123456')
INSERT INTO usuario (id, username, password) VALUES (1, 'admin', '$2a$10$8.V943fNBKstC0E933uVJeYjW6uFjG6vA.D1e2W3k3Z3y3u3uKzG.');
INSERT INTO usuario (id, username, password) VALUES (2, 'cajero', '$2a$10$8.V943fNBKstC0E933uVJeYjW6uFjG6vA.D1e2W3k3Z3y3u3uKzG.');

-- 3. Mapear Relaciones en la Tabla Intermedia
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (1, 1);
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (2, 2);

-- Insertar Categorías de prueba indispensables
INSERT INTO categoria (id, nombre) VALUES (1, 'Bebidas');
INSERT INTO categoria (id, nombre) VALUES (2, 'Abarrotes');