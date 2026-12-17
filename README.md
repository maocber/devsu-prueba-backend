# Prueba Técnica Backend — Microservicios (`ms-clientes` y `ms-cuentas`)

## Presentado por: Héctor Mauricio Castaño Bernal

Solución backend desarrollada en **Java** y **Spring Boot** con **Gradle (Groovy)**, compuesta por dos microservicios independientes comunicados de forma asíncrona mediante **RabbitMQ** y respaldados cada uno por su base de datos **PostgreSQL**, orquestados con **Docker Compose**.

---

## 1. Arquitectura y Diseño del Sistema

El sistema sigue un estilo arquitectónico de **Microservicios desacoplados** con **Base de Datos por Servicio (Database-per-Service)** y **comunicación orientada a eventos (Event-Driven)** mediante RabbitMQ, aplicando principios de **Clean Architecture** y **Clean Code**:

* **Aislamiento de Dominio y Datos:** Cada microservicio (`ms-clientes` y `ms-cuentas`) posee su propio modelo de datos y su instancia independiente de PostgreSQL (`clientes_db` en el puerto `5433` y `cuentas_db` en el puerto `5434`), evitando acoplamientos directos a nivel de tablas o consultas entre servicios.
* **Sincronización Asíncrona por Eventos:** Cuando se registran o actualizan clientes en `ms-clientes`, se publican eventos a través de `banco.direct.exchange` en RabbitMQ. `ms-cuentas` consume dichos eventos para mantener su proyección local (`ClienteRef`), permitiendo consultar información del cliente y generar reportes sin llamadas síncronas bloqueantes.
* **Clean Architecture (Separación de Capas y Reglas de Negocio):**
  * **Capa de Dominio / Entidades y Reglas:** Representa las entidades centrales (`Persona`, `Cliente`, `Cuenta`, `Movimiento`, `ClienteRef`) y las invariantes de negocio (como la validación de saldo disponible para retiros y el lanzamiento de excepciones de dominio ante falta de fondos).
  * **Capa de Aplicación / Casos de Uso y Servicios:** Orquesta las operaciones de negocio, transacciones, mapeos entre entidades y DTOs, y la coordinación de eventos y consultas de reportes.
  * **Capa de Adaptadores / Interfaces (Controllers, DTOs, Listeners, Repositories):** Expone los endpoints REST HTTP, gestiona contratos de entrada/salida (`DTO`), consume mensajes de RabbitMQ y persiste mediante Spring Data JPA.
  * **Capa de Infraestructura:** Configuraciones de mensajería, seguridad/cifrado (BCrypt), manejo global de excepciones y despliegue en contenedores Docker.
* **Clean Code:** Organización modular por paquetes y responsabilidades, nombres explícitos y coherentes con el dominio bancario, métodos enfocados en una única tarea, manejo centralizado de errores y DTOs diferenciados para evitar acoplar modelos de persistencia con contratos HTTP.

### Puertos y Servicios del Stack

| Componente | Puerto Host | Puerto Contenedor | Función Principal |
| :--- | :---: | :---: | :--- |
| `ms-clientes` | `8081` | `8081` | CRUD de personas y clientes (`Persona`, `Cliente`), cifrado de contraseñas con BCrypt y publicación de eventos en `banco.direct.exchange` |
| `ms-cuentas` | `8082` | `8082` | CRUD de cuentas y movimientos, validación de saldo (`Saldo no disponible`), sincronización de `ClienteRef` desde RabbitMQ y endpoints de reportes |
| `postgres-clientes` | `5433` | `5432` | Base de datos `clientes_db` |
| `postgres-cuentas` | `5434` | `5432` | Base de datos `cuentas_db` |
| `rabbitmq-banco` | `5672` / `15672` | `5672` / `15672` | Broker AMQP (`5672`) y consola de administración (`15672`) |

---

## 2. Estructura del Proyecto

```text
<directorio-del-proyecto>/
├── ms-clientes/                              # Proyecto Spring Boot + Gradle y Dockerfile
├── ms-cuentas/                               # Proyecto Spring Boot + Gradle y Dockerfile
├── docker-compose.yml                        # Stack de 5 contenedores y red compartida
├── BaseDatos.sql                             # Script DDL y datos iniciales
├── Devsu-PruebaBanco.postman_collection.json # Colección de Postman (F1-F4 y reportes de transacciones)
└── README.md
```

---

## 3. Requisitos Previos

* **Docker Desktop** con **Docker Compose** (`docker compose version`) en ejecución.
* **JDK** y **Gradle** (si deseas ejecutar pruebas o compilaciones locales fuera de Docker).
* **Postman** (para importar y ejecutar `Devsu-PruebaBanco.postman_collection.json`).

---

## 4. Paso a Paso para Poner el Proyecto en Funcionamiento

### Paso 1: Construir y levantar todos los contenedores

Abre una terminal en la raíz del repositorio y ejecuta:

```bash
docker compose up -d --build
```

Verifica que todos los contenedores (`postgres-clientes`, `postgres-cuentas`, `rabbitmq-banco`, `ms-clientes` y `ms-cuentas`) queden activos:

```bash
docker compose ps
```

### Paso 2: Revisar logs de arranque y conexión

Comprueba que ambos microservicios se conectaron correctamente a PostgreSQL y RabbitMQ sin errores:

```bash
docker compose logs -n 40 ms-clientes ms-cuentas
```

### Paso 3: Cargar el script de base de datos (`BaseDatos.sql`)

Ejecuta `BaseDatos.sql` en cada base de datos (`clientes_db` y `cuentas_db`) para crear el esquema y cargar los datos iniciales:

```bash
# En Linux / macOS / Git Bash
docker exec -i postgres-clientes psql -U postgres -d clientes_db < BaseDatos.sql
docker exec -i postgres-cuentas psql -U postgres -d cuentas_db < BaseDatos.sql
```

```powershell
# En Windows PowerShell
Get-Content .\BaseDatos.sql | docker exec -i postgres-clientes psql -U postgres -d clientes_db
Get-Content .\BaseDatos.sql | docker exec -i postgres-cuentas psql -U postgres -d cuentas_db
```
---

## 5. Endpoints Disponibles

### `ms-clientes` (`http://localhost:8081`)

* `GET /clientes` — Lista todos los clientes.
* `GET /clientes/{id}` — Obtiene un cliente por ID.
* `POST /clientes` — Crea un cliente y publica el evento correspondiente en RabbitMQ.
* `PUT /clientes/{id}` — Actualiza los datos del cliente (cifrando la contraseña con BCrypt cuando corresponda).
* `DELETE /clientes/{id}` — Elimina un cliente por ID.

### `ms-cuentas` (`http://localhost:8082`)

* `GET /cuentas` / `GET /cuentas/{id}` / `POST /cuentas` / `PUT /cuentas/{id}` — Gestión de cuentas bancarias.
* `GET /movimientos` / `GET /movimientos/{id}` / `POST /movimientos` / `PUT /movimientos/{id}` — Registro y consulta de depósitos y retiros. Valida saldo disponible y devuelve `400 Bad Request` con `"Saldo no disponible"` cuando no alcanza.
* `GET /reportes?clienteId={clienteId}&fechaInicio={YYYY-MM-DD}&fechaFin={YYYY-MM-DD}` — Estado de cuenta por cliente y rango de fechas (F4).
* `GET /reportes/cuentas/{numeroCuenta}/transacciones` — Registro de transacciones realizadas por cuenta (`fechaInicio` y `fechaFin` opcionales).
* `GET /reportes/transacciones` — Registro consolidado de transacciones de todas las cuentas (`clienteId`, `fechaInicio` y `fechaFin` opcionales).

---

## 6. Pruebas Unitarias, de Integración y Validación en Postman

### Ejecutar tests en Gradle

Desde el directorio raíz de cada microservicio puedes correr las pruebas unitarias y de integración con Gradle:

```bash
# En ms-clientes
gradle test

# En ms-cuentas
gradle test
```

*(Los `Dockerfile` compilan los artefactos usando `gradle bootJar -x test --no-daemon` para agilizar la generación de imágenes Docker.)*

### Validar con Postman

1. Abre **Postman** y haz clic en **Import**.
2. Selecciona `Devsu-PruebaBanco.postman_collection.json`.
3. Verifica las variables de colección (`baseUrlClientes` en `http://localhost:8081`, `baseUrlCuentas` en `http://localhost:8082`, `clienteId`, `numeroCuenta`, etc.).
4. Los endpoints están organizados según los requerimientos funcionales **Clientes (F1)**, **Cuentas (F1)**, **Movimientos (F2 y F3)** y **Reportes (F4 y consultas de transacciones)**.


## 6. Repositorio Github

### URL: https://github.com/maocber/devsu-prueba-backend.git