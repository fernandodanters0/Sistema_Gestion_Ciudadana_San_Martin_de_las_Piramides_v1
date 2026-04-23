<div align="center">

# 🗳️ SIGE
### Sistema Integral de Gestión Ciudadana

**Backend REST API · Spring Boot 3 · JWT · OpenAPI 3.1**

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![JWT](https://img.shields.io/badge/JWT-Auth-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)](https://jwt.io/)
[![Swagger](https://img.shields.io/badge/Swagger-OpenAPI_3.1-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)](http://localhost:8080/swagger-ui.html)

</div>

---

## 📋 Tabla de Contenidos

- [¿Qué es SIGE?](#-qué-es-sige)
- [Características](#-características)
- [Stack Tecnológico](#-stack-tecnológico)
- [Arquitectura](#-arquitectura)
- [Requisitos Previos](#-requisitos-previos)
- [Instalación y Configuración](#-instalación-y-configuración)
- [Variables de Entorno](#-variables-de-entorno)
- [Ejecutar el Proyecto](#-ejecutar-el-proyecto)
- [Endpoints de la API](#-endpoints-de-la-api)
- [Seguridad](#-seguridad)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Estado del Proyecto](#-estado-del-proyecto)

---

## 🗳️ ¿Qué es SIGE?

**SIGE** (Sistema Integral de Gestión Ciudadana) es una plataforma web de back-office diseñada para centralizar y optimizar las operaciones de campo de organizaciones políticas y electorales.

Permite a coordinadores, promotores y administradores:

- 📋 Gestionar un padrón de **ciudadanos** con control de privacidad y consentimiento de datos
- 👥 Administrar **promotores** de campo con seguimiento de estatus y carga de contactos
- 🗺️ Asignar promotores a **secciones geográficas** con control de cobertura territorial
- 📊 Registrar y dar seguimiento a **actividades de campo** (visitas, llamadas, reuniones, etc.)
- 📈 Consultar un **dashboard** con métricas clave por organización en tiempo real

---

## ✨ Características

| Categoría | Funcionalidad |
|-----------|--------------|
| 🔐 **Seguridad** | Autenticación JWT stateless con invalidación real de sesiones por logout |
| 🛡️ **Anti-fuerza bruta** | Bloqueo automático de cuenta tras 5 intentos fallidos (30 min) |
| 👤 **Control de acceso** | RBAC (Role-Based Access Control) con Spring Security |
| 🔑 **Contraseñas** | Cambio obligatorio en primer acceso, encriptación BCrypt |
| 🗑️ **Borrado seguro** | Soft delete disponible en ciudadanos, usuarios y promotores |
| ✅ **Validaciones** | Jakarta Bean Validation en todos los DTOs de entrada |
| ⚠️ **Errores unificados** | `GlobalExceptionHandler` con respuesta `ApiResponse<T>` consistente |
| 📄 **Documentación** | Swagger UI interactivo en `/swagger-ui.html` |
| 🕐 **Auditoría** | Timestamps automáticos en todas las entidades vía `@PrePersist` / `@PreUpdate` |

---

## 🛠️ Stack Tecnológico

| Capa | Tecnología | Versión |
|------|-----------|---------|
| Lenguaje | Java | 17 LTS |
| Framework | Spring Boot | 3.x |
| Seguridad | Spring Security + JJWT | 6.x |
| Persistencia | Spring Data JPA / Hibernate | 6.x |
| Base de datos | MySQL / PostgreSQL | 8.0 / 15 |
| Validación | Jakarta Bean Validation | 3.x |
| Documentación | SpringDoc OpenAPI (Swagger) | 2.x |
| Build | Maven o Gradle | — |

---

## 🏗️ Arquitectura

SIGE implementa una **arquitectura en capas** (Layered Architecture) dentro de un **monolito modular**. Cada módulo de negocio está encapsulado en su propio paquete con dependencias explícitas.

```
Cliente HTTP
     │
     ▼
┌─────────────────────────────────────┐
│         Filtro JWT (Security)        │  ← Valida token en cada petición
└─────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────┐
│            Controller Layer          │  ← Recibe la petición HTTP
└─────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────┐
│            Service Layer             │  ← Lógica de negocio y reglas
└─────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────┐
│           Repository Layer           │  ← Acceso a base de datos (JPA)
└─────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────┐
│           Base de Datos              │  ← MySQL / PostgreSQL
└─────────────────────────────────────┘

Todas las respuestas pasan por → ApiResponse<T>
Todos los errores pasan por   → GlobalExceptionHandler
```

---

## 📦 Requisitos Previos

Antes de iniciar asegúrate de tener instalado:

- ☕ **JDK 17** o superior → [Descargar](https://openjdk.org/projects/jdk/17/)
- 🗄️ **MySQL 8.0** o **PostgreSQL 15** corriendo localmente
- 🔧 **Maven 3.8+** o **Gradle 8+**
- 🐙 **Git**

---

## 🚀 Instalación y Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/fernandodanters0/Sistema_Gestion_Ciudadana_San_Martin_de_las_Piramides_v1.git
cd sige-backend
```

### 2. Crear la base de datos

```sql
CREATE DATABASE sige_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'sige_user'@'localhost' IDENTIFIED BY 'tu_password_seguro';
GRANT ALL PRIVILEGES ON sige_db.* TO 'sige_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Configurar `application.properties`

Copia el archivo de ejemplo y edítalo:

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Edita los valores según tu entorno (ver sección [Variables de Entorno](#-variables-de-entorno)).

### 4. Compilar el proyecto

```bash
# Con Maven
mvn clean install

# Con Gradle
./gradlew build
```

---

## ⚙️ Variables de Entorno

```properties
# ── Base de Datos ──────────────────────────────────────────
spring.datasource.url=jdbc:mysql://localhost:3306/sige_db
spring.datasource.username=sige_user
spring.datasource.password=tu_password_seguro
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# ── JPA / Hibernate ────────────────────────────────────────
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# ── JWT ────────────────────────────────────────────────────
jwt.secret=TU_CLAVE_SECRETA_MUY_LARGA_Y_SEGURA_MINIMO_256_BITS
jwt.expiration=86400000   # 24 horas en milisegundos

# ── Servidor ───────────────────────────────────────────────
server.port=8080

# ── Swagger ────────────────────────────────────────────────
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

> ⚠️ **Nunca** subas el `application.properties` con credenciales reales al repositorio. Añádelo a `.gitignore`.

---

## ▶️ Ejecutar el Proyecto

```bash
# Con Maven
mvn spring-boot:run

# Con Gradle
./gradlew bootRun

# O ejecutando el JAR directamente
java -jar target/sige-backend-1.0.0.jar
```

La API estará disponible en: `http://localhost:8080`

La documentación Swagger en: `http://localhost:8080/swagger-ui.html`

### Primer acceso

```bash
# 1. Hacer login con el superadmin inicial
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"nombreUsuario": "superadmin", "contrasena": "Admin2024!"}'

# 2. Copiar el token de la respuesta y usarlo en las siguientes peticiones
curl http://localhost:8080/api/dashboard?idOrganizacion=1 \
  -H "Authorization: Bearer <TOKEN>"
```

---

## 🗂️ Endpoints de la API

Todos los endpoints (excepto `/api/auth/login`) requieren el header:

```
Authorization: Bearer <token_jwt>
```

La respuesta siempre sigue el formato:

```json
{
  "success": true,
  "message": "Descripción del resultado",
  "data": { ... },
  "errores": null
}
```

### 🔐 Autenticación

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| `POST` | `/api/auth/login` | Iniciar sesión; devuelve token JWT | No |
| `POST` | `/api/auth/logout` | Cerrar sesión e invalidar token | Sí |
| `PATCH` | `/api/auth/cambiar-contrasena` | Cambiar contraseña verificando la actual | Sí |
| `GET` | `/api/auth/me` | Obtener perfil del usuario autenticado | Sí |

### 👥 Usuarios

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/usuarios` | Listar usuarios de la organización |
| `POST` | `/api/usuarios` | Crear nuevo usuario |
| `GET` | `/api/usuarios/{id}` | Detalle de un usuario |
| `PATCH` | `/api/usuarios/{id}/activo` | Activar / desactivar acceso |
| `PATCH` | `/api/usuarios/{id}/bloquear` | Bloquear cuenta manualmente |
| `PATCH` | `/api/usuarios/{id}/reactivar` | Desbloquear o reactivar cuenta |
| `GET` | `/api/usuarios/inactivos` | Listar usuarios inactivos |
| `DELETE` | `/api/usuarios/{id}/soft` | Baja lógica (soft delete) |
| `DELETE` | `/api/usuarios/{id}` | Eliminar permanentemente (hard delete) |

### 🧑‍🤝‍🧑 Ciudadanos

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/ciudadanos?idOrganizacion=1` | Listar / buscar ciudadanos |
| `POST` | `/api/ciudadanos` | Registrar nuevo ciudadano |
| `GET` | `/api/ciudadanos/{id}` | Detalle de un ciudadano |
| `PUT` | `/api/ciudadanos/{id}` | Actualizar datos completos |
| `PATCH` | `/api/ciudadanos/{id}/activo` | Activar / desactivar |
| `PATCH` | `/api/ciudadanos/{id}/reactivar` | Reactivar |
| `GET` | `/api/ciudadanos/inactivos` | Listar inactivos |
| `DELETE` | `/api/ciudadanos/{id}/soft` | Baja lógica |
| `DELETE` | `/api/ciudadanos/{id}` | Eliminar permanentemente |

### 📣 Promotores

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/promotores?idOrganizacion=1` | Listar promotores |
| `POST` | `/api/promotores` | Registrar nuevo promotor |
| `GET` | `/api/promotores/{id}` | Detalle de un promotor |
| `PATCH` | `/api/promotores/{id}/estatus` | Cambiar estatus (1=Activo, 2=Inactivo, 3=Suspendido) |
| `PATCH` | `/api/promotores/{id}/reactivar` | Reactivar promotor |
| `GET` | `/api/promotores/inactivos` | Listar inactivos |
| `DELETE` | `/api/promotores/{id}/soft` | Baja lógica |
| `DELETE` | `/api/promotores/{id}` | Eliminar permanentemente |

### 🗺️ Asignaciones

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/asignaciones` | Asignar promotor a sección |
| `GET` | `/api/asignaciones/promotor/{idPromotor}` | Asignaciones de un promotor |
| `GET` | `/api/asignaciones/seccion/{idSeccion}` | Asignaciones de una sección |
| `PATCH` | `/api/asignaciones/{id}/desactivar` | Finalizar asignación activa |

### 📋 Actividades

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/actividades` | Registrar actividad de campo |
| `GET` | `/api/actividades/{id}` | Detalle de una actividad |
| `GET` | `/api/actividades/promotor/{idPromotor}` | Actividades de un promotor |
| `GET` | `/api/actividades/ciudadano/{idCiudadano}` | Historial de un ciudadano |
| `GET` | `/api/actividades/pendientes` | Actividades pendientes |
| `PATCH` | `/api/actividades/{id}/resultado` | Actualizar resultado |

### 📊 Dashboard

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/dashboard?idOrganizacion=1` | Métricas consolidadas por organización |

---

## 🔒 Seguridad

### Flujo de Autenticación

```
1. POST /api/auth/login  →  Devuelve JWT
2. Cada petición         →  Header: Authorization: Bearer <JWT>
3. Filtro JWT            →  Valida firma + verifica hash en sesiones_activas
4. POST /api/auth/logout →  Elimina el hash de sesiones_activas (token invalidado)
```

### Protección contra Fuerza Bruta

```
Intento fallido 1-4  →  Registra intento en intentos_fallidos
Intento fallido 5    →  Bloquea cuenta por 30 minutos (bloqueado_hasta)
Login exitoso        →  Resetea intentos_fallidos = 0
```

### Roles y Niveles de Acceso

| Rol | Nivel de Acceso | Descripción |
|-----|----------------|-------------|
| Superadmin | 1 | Acceso total al sistema |
| Administrador | 2 | Gestión de la organización |
| Coordinador | 3 | Gestión de promotores y actividades |
| Promotor | 4 | Registro de actividades propias |

---

## 📁 Estructura del Proyecto

```
src/main/java/com/sige/
│
├── auth/                        # Autenticación y gestión de sesiones
│   ├── AuthController.java
│   ├── AuthService.java
│   ├── JwtUtil.java
│   ├── JwtFilter.java
│   ├── SesionActiva.java
│   ├── SesionActivaRepository.java
│   ├── LoginRequestDTO.java
│   ├── LoginResponseDTO.java
│   └── CambiarContrasenaDTO.java
│
├── common/                      # Utilidades transversales
│   ├── ApiResponse.java         # Wrapper de respuesta uniforme
│   └── GlobalExceptionHandler.java
│
├── config/                      # Configuración de Spring Security
│   └── SecurityConfig.java
│
├── usuarios/                    # Módulo de usuarios del sistema
│   ├── Usuario.java
│   ├── Rol.java
│   ├── Organizacion.java
│   ├── UsuarioRepository.java
│   ├── OrganizacionRepository.java
│   ├── UsuarioService.java
│   └── UsuarioController.java
│
├── ciudadanos/                  # Módulo de ciudadanos
│   ├── Ciudadano.java
│   ├── CiudadanoRepository.java
│   ├── CrearCiudadanoDTO.java
│   ├── CiudadanoResponseDTO.java
│   ├── CiudadanoService.java
│   └── CiudadanoController.java
│
├── secciones/                   # Entidad geográfica base
│   ├── Seccion.java
│   └── SeccionRepository.java
│
├── promotores/                  # Módulo de promotores
│   ├── Promotor.java
│   ├── PromotorRepository.java
│   ├── CrearPromotorDTO.java
│   ├── PromotorResponseDTO.java
│   ├── PromotorService.java
│   └── PromotorController.java
│
├── asignaciones/                # Asignaciones promotor-sección
│   ├── AsignacionSeccionPromotor.java
│   ├── AsignacionRepository.java
│   ├── CrearAsignacionDTO.java
│   ├── AsignacionResponseDTO.java
│   ├── AsignacionService.java
│   └── AsignacionController.java
│
├── actividades/                 # Seguimiento de actividades de campo
│   ├── SeguimientoActividad.java
│   ├── ActividadRepository.java
│   ├── CrearActividadDTO.java
│   ├── ActualizarResultadoDTO.java
│   ├── ActividadResponseDTO.java
│   ├── ActividadService.java
│   └── ActividadController.java
│
└── dashboard/                   # Panel de control y métricas
    ├── DashboardController.java
    ├── DashboardService.java
    └── DashboardResponseDTO.java
```

---

## 🗺️ Estado del Proyecto

| Sprint | Módulos | Estado |
|--------|---------|--------|
| **Sprint 1** | Autenticación JWT, usuarios, sesiones, bloqueo por intentos, cambio de contraseña | ✅ Completado |
| **Sprint 2** | Ciudadanos, promotores, secciones, dashboard con datos reales | ✅ Completado |
| **Sprint 3** | Asignaciones promotor-sección, actividades de seguimiento | ✅ Completado |
| **Sprint 4** | Frontend React (dashboard, CRUD ciudadanos y promotores) | ⏳ En progreso |
| **Sprint 5** | Reportes, exportaciones, integración con mapas | 📋 Planeado |
| **Sprint 6** | App móvil para promotores, modo offline | 📋 Planeado |

---

## 🧪 Pruebas con curl

```bash
# 1. Login y guardar token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"nombreUsuario":"superadmin","contrasena":"Admin2024!"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['token'])")

# 2. Crear ciudadano
curl -X POST http://localhost:8080/api/ciudadanos \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "idOrganizacion": 1,
    "nombre": "Juan",
    "apellidoPaterno": "García",
    "telefonoPrincipal": "5512345678",
    "consentimiento": true
  }'

# 3. Consultar dashboard
curl "http://localhost:8080/api/dashboard?idOrganizacion=1" \
  -H "Authorization: Bearer $TOKEN"
```

---

<div align="center">

**SIGE** · Sistema Integral de Gestión Electoral

*Construido con Spring Boot 3 · Java 17 · JWT · OpenAPI 3.1*

</div>
