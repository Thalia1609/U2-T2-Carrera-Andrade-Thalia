# API REST de gestión de carreras — Spring Boot + H2

**Asignatura:** Bases de la Programación Web (BPW001) — Unidad 2, Tarea 2
**Universidad:** Universidad Técnica Estatal de Quevedo (UTEQ)
**Estudiante:** Thalia Mercedes Andrade Loor
**Recurso asignado:** Carrera (`/api/carreras`)

## 1. Objetivo

Desarrollar un backend con Java y Spring Boot que gestione el recurso **Carrera** de un sistema académico, aplicando arquitectura por capas, persistencia con Spring Data JPA sobre H2, inyección de dependencias, DTO, Bean Validation, manejo centralizado de excepciones y operaciones REST (incluida la actualización parcial con `PATCH`). El proyecto toma como referencia la práctica de gestión de estudiantes realizada en clase.

## 2. Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 21 (o superior LTS) |
| Spring Boot | 4.1.3 |
| Maven | incluido mediante Maven Wrapper (`mvnw`) |
| Postman | para ejecutar la colección de pruebas |
| Conexión a internet | para descargar las dependencias la primera vez |

## 3. Configuración

Archivo `src/main/resources/application.properties`:

| Propiedad | Valor | Función |
|---|---|---|
| `server.port` | `8080` | Puerto del servidor |
| `spring.datasource.url` | `jdbc:h2:mem:carrerasdb;DB_CLOSE_DELAY=-1` | Base H2 en memoria |
| `spring.jpa.hibernate.ddl-auto` | `update` | Hibernate crea las tablas desde la entidad |
| `spring.jpa.show-sql` | `true` | Muestra el SQL en consola |
| `spring.h2.console.enabled` | `true` | Habilita la consola H2 (solo desarrollo) |
| `app.datos-iniciales` | `true` | Carga 10 carreras ficticias al iniciar |

> Los datos están en memoria: se pierden al detener la aplicación. No se usan credenciales reales ni datos personales.

## 4. Ejecución

```bash
# Windows PowerShell
java -version
.\mvnw.cmd spring-boot:run

# Linux / macOS
java -version
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

**Consola H2:** `http://localhost:8080/h2-console`

| Campo | Valor |
|---|---|
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:mem:carrerasdb;DB_CLOSE_DELAY=-1` |
| User Name | `sa` |
| Password | *(vacío)* |

```sql
SELECT * FROM CARRERAS;
SELECT COUNT(*) FROM CARRERAS;
```

Pruebas unitarias de las reglas de negocio: `./mvnw test`

## 5. Arquitectura y paquetes

```
src/main/java/ec/edu/uteq/carreras/
├── GestionCarrerasApplication.java   # clase principal (@SpringBootApplication)
├── model/        Carrera.java                       # entidad JPA
├── repository/   CarreraRepository.java             # Spring Data JPA
├── service/      CarreraService.java                # reglas de negocio
├── controller/   CarreraController.java             # endpoints REST
├── component/    GeneradorCodigo.java, CargadorDatos.java
├── dto/          CarreraRequest, CarreraPatchRequest, CarreraDTO
└── error/        excepciones + ManejadorExcepciones (@RestControllerAdvice)
```

Flujo de una petición: **Cliente → DispatcherServlet → Controller → Service → Repository → H2**, y la respuesta regresa por las mismas capas.

## 6. Entidad `Carrera`

| Atributo | Tipo | Restricciones |
|---|---|---|
| `id` | `Long` | Clave primaria autogenerada |
| `nombre` | `String` | **Único**, obligatorio, 5–100 caracteres |
| `facultad` | `String` | Obligatorio, máx. 100 |
| `modalidad` | `String` | `PRESENCIAL`, `EN_LINEA` o `HIBRIDA` |
| `duracionSemestres` | `Integer` | Entre 4 y 12 |
| `fechaCreacion` | `LocalDate` | Obligatoria (`AAAA-MM-DD`) |
| `costoMatricula` | `BigDecimal` | ≥ 0, hasta 2 decimales |
| `estado` | `boolean` | **Campo de estado** (`true` = activa) |

El código `CAR-0001` se calcula a partir del ID con el componente `GeneradorCodigo`; no se almacena en la base.

### Reglas de negocio

1. **Nombre único:** no puede haber dos carreras con el mismo nombre (sin distinguir mayúsculas) → `409`.
2. **Una carrera activa no se puede eliminar:** primero debe inactivarse (`estado=false`) → `409`.
3. **La fecha de creación no puede ser posterior a la fecha actual** → `400`.

## 7. Endpoints

| Método | Endpoint | Funcionalidad | Éxito |
|---|---|---|---|
| GET | `/api/carreras` | Listar registros | 200 |
| GET | `/api/carreras/{id}` | Consultar por ID | 200 |
| POST | `/api/carreras` | Crear un registro | 201 |
| PUT | `/api/carreras/{id}` | Actualizar completamente | 200 |
| PATCH | `/api/carreras/{id}` | Actualizar parcialmente | 200 |
| DELETE | `/api/carreras/{id}` | Eliminar (solo carreras inactivas) | 204 |
| GET | `/api/carreras/activos` | Consultar registros activos | 200 |
| GET | `/api/carreras/total` | Contar registros | 200 |
| GET | `/api/carreras/buscar?valor=...` | Buscar por nombre (contiene) | 200 |
| GET | `/api/carreras/filtrar?criterio=...` | Filtrar por modalidad | 200 |

### Códigos de error

| Código | Cuándo ocurre |
|---|---|
| `400` | Bean Validation, JSON/fecha inválidos, fecha futura, criterio inválido, PATCH vacío |
| `404` | La carrera no existe |
| `409` | Nombre duplicado o intento de eliminar una carrera activa |

Formato de error:

```json
{
  "timestamp": "2026-12-08T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Datos de entrada inválidos",
  "detalles": { "duracionSemestres": "La duración máxima es 12 semestres" }
}
```

## 8. Ejemplos

**POST `/api/carreras`**

```json
{
  "nombre": "Ingeniería en Ciberseguridad",
  "facultad": "Facultad de Ciencias de la Computación",
  "modalidad": "HIBRIDA",
  "duracionSemestres": 8,
  "fechaCreacion": "2024-02-01",
  "costoMatricula": 230.00
}
```

Respuesta `201 Created` (encabezado `Location: /api/carreras/11`):

```json
{
  "id": 11, "codigo": "CAR-0011",
  "nombre": "Ingeniería en Ciberseguridad",
  "facultad": "Facultad de Ciencias de la Computación",
  "modalidad": "HIBRIDA", "duracionSemestres": 8,
  "fechaCreacion": "2024-02-01", "costoMatricula": 230.00,
  "estado": true
}
```

**PATCH `/api/carreras/11`** — modifica solo lo enviado y conserva el resto:

```json
{ "costoMatricula": 199.99 }
```

```json
{ "duracionSemestres": 10, "modalidad": "EN_LINEA", "costoMatricula": 210.50 }
```

**PUT vs PATCH:** `PUT` exige el cuerpo completo (si falta un campo obligatorio responde `400`); `PATCH` acepta cualquier subconjunto de atributos.

## 9. Colección Postman

Importar `postman/Gestion_de_carreras.postman_collection.json` y ejecutarla en orden con el *Collection Runner* (con la aplicación iniciada). Contiene 24 pruebas con scripts de verificación, organizadas en: CRUD básico, PUT vs PATCH, consultas, casos de error y estado/eliminación. Verifica los códigos 200, 201, 204, 400, 404 y 409. La variable `baseUrl` es `http://localhost:8080` y `carreraId` se guarda automáticamente al crear la carrera.

## 10. Uso de IA

Se utilizó inteligencia artificial como apoyo en la programación y documentación; el código fue revisado y es comprendido y explicado por la estudiante.
