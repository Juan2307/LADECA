<div align="center">

# LADECA
### API REST · Gestión de Usuarios

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL_Server-2022-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9.6-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI_3.0-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)

</div>

---

## 📋 Descripción

**LADECA** es un microservicio REST empresarial construido con **Spring Boot 3.4.4** y **Java 21**, diseñado para la gestión integral de usuarios. Expone operaciones de creación, actualización y consulta de usuarios, con persistencia en **Microsoft SQL Server**.

Implementa un patrón arquitectónico típico de sistemas financieros/empresariales con validación estricta de headers HTTP para trazabilidad y control de acceso.

---

## 🛠️ Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| ![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white) **Java** | 21 | Lenguaje principal |
| ![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat&logo=springboot&logoColor=white) **Spring Boot** | 3.4.4 | Framework base, servidor embebido Tomcat |
| ![JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat&logo=spring&logoColor=white) **Spring Data JPA** | 3.4.4 | ORM y acceso a base de datos |
| ![SQL Server](https://img.shields.io/badge/SQL_Server-CC2927?style=flat&logo=microsoftsqlserver&logoColor=white) **SQL Server** | 2022 | Base de datos principal |
| ![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=flat&logo=swagger&logoColor=black) **SpringDoc OpenAPI** | 2.8.6 | Documentación interactiva |
| ![Lombok](https://img.shields.io/badge/Lombok-FF0000?style=flat&logoColor=white) **Lombok** | Latest | Reducción de código boilerplate |
| ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white) **Apache Maven** | 3.9.6 | Gestión de dependencias y build |
| ![Resilience4j](https://img.shields.io/badge/Resilience4J-2.2.0-brightgreen?style=flat) **Resilience4J** | 2.2.0 | Circuit breaker y tolerancia a fallos |
| ![Feign](https://img.shields.io/badge/OpenFeign-6DB33F?style=flat&logo=spring&logoColor=white) **Spring Cloud OpenFeign** | Latest | Cliente HTTP declarativo |

---

## 🏗️ Arquitectura

La API sigue una arquitectura de **tres capas** limpiamente separadas:

```
┌─────────────────────────────────────────────────────┐
│          CLIENTE  (Postman / Frontend / App)         │
│              HTTP Request + Headers + JSON           │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│   🌐  CAPA DE PRESENTACIÓN  ·  ObjectController     │
│  • Recibe solicitudes HTTP                          │
│  • Valida los 4 headers obligatorios                │
│  • Delega al Service y devuelve respuesta JSON      │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│   ⚙️  CAPA DE NEGOCIO  ·  ObjectServiceImpl         │
│  • Valida reglas: duplicados, campos obligatorios   │
│  • Asigna fechas automáticamente                    │
│  • Coordina Repository + Mapper                     │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│   🗄️  CAPA DE DATOS  ·  UsuarioRepository           │
│  • Extiende JpaRepository                           │
│  • Query personalizado con filtros dinámicos        │
│  • Paginación con Spring Data Pageable              │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│   🗃️  SQL Server 2022  ·  Tabla SEG_USUARIO         │
└─────────────────────────────────────────────────────┘
```

---

## ⚙️ Configuración

### Variables de entorno

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `ENV` | `dev` | Perfil activo (`dev`, `qa`, `prd`) |
| `PORT` | `8081` | Puerto del servidor |
| `RUTA` | `/service/seg/usuario` | Context path |
| `CORS` | `*` | Orígenes permitidos |

### URL base

```
http://localhost:8081/service/seg/usuario
```

---

## 🗝️ Configuración de credenciales SQL Server

La API usa **autenticación SQL Server** (no Windows Authentication). Sigue estos pasos una sola vez antes de ejecutar el proyecto.

### 1 · Habilitar autenticación mixta en SSMS

> Si SQL Server ya tiene autenticación mixta activa, salta al paso 2.

1. Abre **SQL Server Management Studio (SSMS)** y conéctate al servidor.
2. Clic derecho sobre el servidor → **Properties** → pestaña **Security**.
3. Selecciona **SQL Server and Windows Authentication mode**.
4. Haz clic en **OK**.
5. Reinicia el servicio SQL Server: clic derecho sobre el servidor → **Restart**.

### 2 · Crear el login de base de datos

Ejecuta este script en SSMS (conectado como `sa` o usuario con permisos de administrador):

```sql
-- Crear login de SQL Server
CREATE LOGIN ladeca_user WITH PASSWORD = 'Ladeca2024!';

-- Dar permisos sobre la base de datos master
USE master;
CREATE USER ladeca_user FOR LOGIN ladeca_user;
ALTER ROLE db_owner ADD MEMBER ladeca_user;
```

### 3 · Cambiar las credenciales en el proyecto

Edita el archivo `src/main/resources/application-dev.properties` y ajusta los valores:

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=master;trustServerCertificate=true
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver
spring.datasource.username=ladeca_user
spring.datasource.password=Ladeca2024!
```

> Si usas un nombre de base de datos distinto a `master`, cambia `databaseName=master` por el nombre correcto.  
> Si el login tiene otro nombre o contraseña, actualiza `username` y `password` en consecuencia.

### Verificación rápida

Si la conexión es exitosa, al arrancar la app verás en consola:

```
HikariPool-1 - Start completed.
```

Si ves `Login failed for user 'ladeca_user'`, verifica que:
- SQL Server está en modo de autenticación mixta (paso 1).
- El login existe y la contraseña es correcta (paso 2).
- El puerto `1433` está habilitado en la configuración TCP/IP del SQL Server Configuration Manager.

---

## 🚀 Cómo ejecutar

### Pre-requisitos

- ☕ **Java 21+** instalado
- 📦 **Apache Maven 3.9+** instalado
- 🗄️ **SQL Server** corriendo en `localhost:1433` con TCP/IP habilitado
- 📋 Tabla `SEG_USUARIO` creada en la base de datos `master` (ver sección Base de Datos)
- 🐍 **Python 3** instalado (para el servidor del frontend)

---

### ▶️ 1 · Iniciar la API (Spring Boot)

Abre una terminal en la carpeta raíz del proyecto:

```bash
# Compilar y ejecutar
mvn spring-boot:run
```

También puedes compilar primero y luego ejecutar el JAR:

```bash
mvn clean package
java -jar target/ladeca-*.jar
```

La API quedará disponible en:

```
http://localhost:8081/service/seg/usuario
```

> Si el puerto `8081` está ocupado, cambia `server.port` en `application.properties`.

### 📖 Swagger UI

```
http://localhost:8081/service/seg/usuario/swagger-ui.html
```

---

### ▶️ 2 · Iniciar el Frontend

El frontend es un HTML estático que se sirve con Python. Abre una **segunda terminal** apuntando a la carpeta `public/`:

**Windows (PowerShell o CMD):**

```powershell
cd LADECA\public
python -m http.server 3000
```

**macOS / Linux:**

```bash
cd LADECA/public
python3 -m http.server 3000
```

Abre el navegador en:

```
http://localhost:3000
```

> El frontend se comunica con la API en `http://localhost:8081`. Ambos servicios deben estar corriendo al mismo tiempo.

---

### Resumen de puertos

| Servicio | URL | Comando |
|---|---|---|
| **API REST** | `http://localhost:8081/service/seg/usuario` | `mvn spring-boot:run` |
| **Swagger UI** | `http://localhost:8081/service/seg/usuario/swagger-ui.html` | (incluido con la API) |
| **Frontend** | `http://localhost:3000` | `python -m http.server 3000` (en `public/`) |

---

## 📡 Endpoints

**URL base:** `http://localhost:8081/service/seg/usuario/api/usuarios`

### Headers obligatorios en todos los endpoints

| Header | Ejemplo | Descripción |
|---|---|---|
| `X-RqUID` | `1` | ID único del request para trazabilidad |
| `X-Channel` | `WEB` | Canal que consume el servicio |
| `X-CompanyId` | `LADECA` | Empresa que consume la API |
| `X-IPAddr` | `127.0.0.1` | IP del cliente |

---

### 🟢 POST `/api/usuarios/v1/crear`

Registra un nuevo usuario en el sistema.

**Request Body:**
```json
{
  "usuarioId":       "USR001",
  "nombre":          "Carlos",
  "apellido":        "Gómez",
  "cedula":          12345678,
  "activo":          "S",
  "estadoRegistro":  "ACTIVO",
  "usuarioCreacion": "admin"
}
```

**Respuestas:**

| Código | Descripción |
|---|---|
| `201 Created` | Usuario creado exitosamente |
| `400 Bad Request` | Falta `usuarioCreacion` o datos inválidos |
| `409 Conflict` | Ya existe un usuario con ese ID |
| `500 Internal Server Error` | Error inesperado |

---

### 🟡 PUT `/api/usuarios/v1/actualizar`

Modifica los datos de un usuario existente.

**Request Body:**
```json
{
  "usuarioId":           "USR001",
  "nombre":              "Carlos",
  "apellido":            "Gómez",
  "cedula":              12345678,
  "activo":              "S",
  "estadoRegistro":      "ACTIVO",
  "usuarioModificacion": "admin"
}
```

**Respuestas:**

| Código | Descripción |
|---|---|
| `200 OK` | Actualizado correctamente |
| `400 Bad Request` | Falta `usuarioModificacion` |
| `404 Not Found` | Usuario no encontrado |
| `500 Internal Server Error` | Error inesperado |

---

### 🔵 POST `/api/usuarios/v1/consultar`

Consulta usuarios con filtros opcionales y paginación.

**Request Body:**
```json
{
  "usuarioId": "USR001",
  "cedula":    12345678,
  "estado":    "ACTIVO",
  "page": {
    "page": 1,
    "size": 10
  }
}
```

> 💡 Los campos `usuarioId`, `cedula` y `estado` son opcionales. Sin filtros, retorna todos los usuarios paginados.

**Respuesta exitosa:**
```json
{
  "status": {
    "statusCode": 200,
    "statusDescription": "OK"
  },
  "data": {
    "page": {
      "totalElement": 1,
      "totalPage":    1,
      "actualPage":   0
    },
    "usuario": [
      {
        "usuarioId":           "USR001",
        "nombre":              "Carlos",
        "apellido":            "Gómez",
        "cedula":              12345678,
        "activo":              "S",
        "estadoRegistro":      "ACTIVO",
        "usuarioCreacion":     "admin",
        "usuarioModificacion": "admin",
        "fechaCreacion":       "2024-01-15",
        "fechaModificacion":   "2024-06-10"
      }
    ]
  }
}
```

---

## 🗃️ Base de Datos

**Motor:** Microsoft SQL Server 2022 · **Base de datos:** `master` · **Tabla:** `SEG_USUARIO`

```sql
CREATE TABLE SEG_USUARIO (
    USUARIO_ID                    VARCHAR(50)   PRIMARY KEY,
    NOMBRE                        VARCHAR(100),
    APELLIDO                      VARCHAR(100),
    CEDULA                        DECIMAL(18,0),
    ACTIVO                        VARCHAR(1),
    ESTADO_REGISTRO               VARCHAR(50),
    FECHA_CREACION                DATE,
    USUARIO_CREACION              VARCHAR(50),
    FECHA_ULTIMA_MODIFICACION     DATE,
    USUARIO_ULTIMA_MODIFICACION   VARCHAR(50)
);
```

---

## 📁 Estructura del Proyecto

```
LADECA/
├── 📂 public/                           # Frontend HTML
│   ├── index.html
│   ├── css/styles.css
│   └── js/
│       ├── config.js                    # URL base y headers de la API
│       ├── ui.js                        # Tabs, toast, paginación
│       ├── consultar.js                 # Módulo consultar usuarios
│       ├── crear.js                     # Módulo crear usuario
│       ├── actualizar.js                # Módulo actualizar usuario
│       └── main.js                      # Entry point
│
└── 📂 src/main/java/org/example/
    ├── 📂 web/
    │   ├── ObjectController.java        # Endpoints REST
    │   └── AdviceController.java        # Manejo global de errores
    ├── 📂 domain/
    │   ├── dto/request/                 # DTOs de entrada
    │   ├── dto/response/                # DTOs de salida
    │   └── service/
    │       ├── ObjectService.java       # Interfaz del servicio
    │       └── impl/ObjectServiceImpl.java
    ├── 📂 persistence/
    │   ├── entity/UsuarioEntity.java    # Entidad JPA → SEG_USUARIO
    │   ├── mappers/UsuarioMapper.java   # Entity ↔ DTO
    │   └── repository/UsuarioRepository.java
    ├── 📂 config/
    │   └── OpenApiConfig.java           # Configuración Swagger
    └── 📂 util/
        ├── validation/HeaderValidation.java
        └── RequestResponseUtils.java
```

---

## ✅ Buenas Prácticas Implementadas

| Práctica | Descripción |
|---|---|
| 🏛️ **Arquitectura en capas** | Controller / Service / Repository desacoplados |
| 📦 **DTOs** | Objetos de transferencia separados de la entidad de BD |
| 🔍 **Validación de headers** | Trazabilidad empresarial en cada request |
| 📐 **Respuestas estandarizadas** | Mismo esquema JSON en todos los endpoints |
| 🛡️ **Manejo global de errores** | `@RestControllerAdvice` centralizado |
| 📄 **Paginación** | Consultas eficientes con Spring Data Pageable |
| 📖 **Documentación OpenAPI** | Swagger con ejemplos de request/response |
| 🔧 **Multi-perfil** | Configuraciones separadas para `dev`, `qa` y `prd` |
| 📝 **Logging estructurado** | Trazabilidad completa del flujo en cada operación |

---

<div align="center">
  <sub>LADECA · Spring Boot 3.4.4 · Java 21 · SQL Server 2022</sub>
</div>
