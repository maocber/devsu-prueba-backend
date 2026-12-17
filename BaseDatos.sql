-- ============================================================================
-- BASE DE DATOS 1: clientes_db (Microservicio ms-clientes - Puerto 8081)
-- ============================================================================
-- Conéctate a la base de datos `clientes_db` antes de ejecutar esta sección:
--   psql -U postgres -d clientes_db -f BaseDatos.sql (o desde tu cliente SQL)

CREATE TABLE IF NOT EXISTS persona (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    genero          VARCHAR(30)  NOT NULL,
    edad            INTEGER      NOT NULL CHECK (edad >= 0),
    identificacion VARCHAR(40)  NOT NULL UNIQUE,
    direccion       VARCHAR(200) NOT NULL,
    telefono        VARCHAR(40)  NOT NULL
);

CREATE TABLE IF NOT EXISTS cliente (
    id              BIGINT       PRIMARY KEY REFERENCES persona(id) ON DELETE CASCADE,
    cliente_id      VARCHAR(60)  NOT NULL UNIQUE,
    contrasena      VARCHAR(255) NOT NULL,
    estado          BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_cliente_cliente_id ON cliente(cliente_id);

-- Datos iniciales en clientes_db
-- Contraseña de ejemplo ("1234") cifrada con BCrypt ($2a$10$...)
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono)
VALUES ('Jose Lema', 'Masculino', 35, '1712345678', 'Otavalo sn y principal', '098254785')
ON CONFLICT (identificacion) DO NOTHING;

INSERT INTO cliente (id, cliente_id, contrasena, estado)
SELECT p.id,
       'CLI-001',
       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
       TRUE
FROM persona p
WHERE p.identificacion = '1712345678'
ON CONFLICT (cliente_id) DO NOTHING;


-- ============================================================================
-- BASE DE DATOS 2: cuentas_db (Microservicio ms-cuentas - Puerto 8082)
-- ============================================================================
-- Conéctate a la base de datos `cuentas_db` para ejecutar esta sección:
--   psql -U postgres -d cuentas_db -f BaseDatos.sql (o desde tu cliente SQL)

CREATE TABLE IF NOT EXISTS cliente_ref (
    cliente_id      VARCHAR(60)  PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    estado          BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS cuenta (
    id                BIGSERIAL      PRIMARY KEY,
    numero_cuenta     VARCHAR(30)    NOT NULL UNIQUE,
    tipo_cuenta       VARCHAR(30)    NOT NULL,
    saldo_inicial     NUMERIC(15, 2) NOT NULL,
    saldo_disponible  NUMERIC(15, 2) NOT NULL,
    estado            BOOLEAN        NOT NULL DEFAULT TRUE,
    cliente_id        VARCHAR(60)    NOT NULL
);

CREATE TABLE IF NOT EXISTS movimiento (
    id                BIGSERIAL      PRIMARY KEY,
    fecha             DATE           NOT NULL,
    tipo_movimiento   VARCHAR(40)    NOT NULL,
    valor             NUMERIC(15, 2) NOT NULL,
    saldo             NUMERIC(15, 2) NOT NULL,
    cuenta_id         BIGINT         NOT NULL REFERENCES cuenta(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_cuenta_cliente_id ON cuenta(cliente_id);
CREATE INDEX IF NOT EXISTS idx_movimiento_cuenta_fecha ON movimiento(cuenta_id, fecha);

-- Datos iniciales en cuentas_db
INSERT INTO cliente_ref (cliente_id, nombre, estado)
VALUES ('CLI-001', 'Jose Lema', TRUE)
ON CONFLICT (cliente_id) DO NOTHING;

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_disponible, estado, cliente_id)
VALUES ('478758', 'Ahorros', 2000.00, 2000.00, TRUE, 'CLI-001')
ON CONFLICT (numero_cuenta) DO NOTHING;

-- Movimiento inicial de ejemplo para la cuenta 478758 (retiro de 575 -> saldo 1425.00)
INSERT INTO movimiento (fecha, tipo_movimiento, valor, saldo, cuenta_id)
SELECT DATE '2026-12-16', 'Retiro', -575.00, 1425.00, c.id
FROM cuenta c
WHERE c.numero_cuenta = '478758'
  AND NOT EXISTS (
      SELECT 1 FROM movimiento m WHERE m.cuenta_id = c.id
  );

UPDATE cuenta
SET saldo_disponible = 1425.00
WHERE numero_cuenta = '478758'
  AND EXISTS (
      SELECT 1 FROM movimiento m WHERE m.cuenta_id = cuenta.id AND m.id IS NOT NULL
  );