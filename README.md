# Workshop Spring Boot 3.x + JDK 17 (Maven)

Este repositorio es un **tutorial paso a paso** para clase/laboratorio.
Los estudiantes avanzan descomentando bloques, probando endpoints y completando ejercicios.

## Objetivo del taller

- Practicar arquitectura basica de API REST con Spring Boot.
- Aplicar validaciones con `jakarta.validation`.
- Manejar errores de forma global.
- Documentar la API con Swagger/OpenAPI.
- Implementar un endpoint de negocio mas desafiante.

---

## 0) Requisitos

- Java `17`
- Maven `3.9+`

Verifica Java:

```bash
java -version
```

Debe mostrar `17.x`.

Si usas macOS y necesitas cambiar Java temporalmente:

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH
```

---

## 1) Comando para generar el proyecto Spring Boot

Este comando usa Spring Initializr y genera un proyecto Maven con Java 17 y Spring Boot 3.x:

```bash
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.3.5 \
  -d groupId=com.ejemplo \
  -d artifactId=springboot-api-demo \
  -d name=springboot-api-demo \
  -d packageName=com.ejemplo.demo \
  -d javaVersion=17 \
  -d dependencies=web,validation \
  -o springboot-api-demo.zip
```

```bash
unzip springboot-api-demo.zip -d .
cd springboot-api-demo
```

---

## 2) Paso a paso del taller

### Paso 1 - Ejecutar base del proyecto

```bash
mvn spring-boot:run
```

Probar endpoint base:

```bash
curl http://localhost:8080/api/v1
```

Respuesta esperada:

```json
{
  "estado": "ok",
  "mensaje": "Workshop Spring Boot activo"
}
```

### Paso 2 - Habilitar endpoint GET de saludos

En `src/main/java/com/ejemplo/demo/api/controller/SaludoController.java`:

- Descomentar bloque `PASO 2`.
- Descomentar imports indicados.
- Descomentar inyeccion de `SaludoService`.
- Descomentar endpoint `@GetMapping("/saludos")`.

Probar:

```bash
curl "http://localhost:8080/api/v1/saludos?nombre=Ana"
```

### Paso 3 - Habilitar endpoint POST con validacion

En `SaludoController`:

- Descomentar bloque `PASO 3`.
- Descomentar imports (`@PostMapping`, `@RequestBody`, `@Valid`, `SaludoRequest`).

Probar caso correcto:

```bash
curl -X POST http://localhost:8080/api/v1/saludos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Ana"}'
```

Probar caso invalido:

```bash
curl -X POST http://localhost:8080/api/v1/saludos \
  -H "Content-Type: application/json" \
  -d '{"nombre":""}'
```

Debe responder `400` en el caso invalido.

### Paso 4 - Ejercicio de logica de negocio

En `src/main/java/com/ejemplo/demo/domain/service/SaludoService.java`:

- Completar logica del metodo `normalizarNombre`.
- Recomendaciones:
  - Quitar espacios al inicio/final.
  - Convertir primera letra a mayuscula.
  - Validar reglas de negocio (opcional).

### Paso 5 - Manejo de errores de negocio

En `src/main/java/com/ejemplo/demo/api/exception/GlobalExceptionHandler.java`:

- Descomentar bloque `PASO 5`.
- Ajustar respuesta para `IllegalArgumentException`.

Objetivo: si hay error de negocio, responder `400` con codigo `BUSINESS_RULE_ERROR`.

### Paso 6 - Completar pruebas

En `src/test/java/com/ejemplo/demo/api/controller/SaludoControllerTest.java`:

- Completar bloque `PASO 6`.
- Agregar pruebas para:
  - GET `/api/v1/saludos`
  - POST invalido con validacion

Ejecutar:

```bash
mvn test
```

### Paso 7 - Documentar API con Swagger/OpenAPI

Objetivo: exponer y probar endpoints desde UI de documentacion.

1. Agregar dependencia en `pom.xml`:

```xml
<dependency>
  <groupId>org.springdoc</groupId>
  <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
  <version>2.6.0</version>
</dependency>
```

2. Levantar proyecto y abrir:

- `http://localhost:8080/swagger-ui/index.html`
- `http://localhost:8080/v3/api-docs`

3. Agregar metadata (recomendado):

- Titulo
- Version
- Descripcion
- Contacto

### Paso 8 - Crear endpoint desafiante (obligatorio)

Implementar un endpoint mas real que un saludo.

#### Opcion sugerida: Simulador de Prestamo

- Endpoint: `POST /api/v1/simulaciones/prestamo`
- Request:
  - `monto` (BigDecimal, > 0)
  - `tasaAnual` (BigDecimal, > 0)
  - `meses` (int, entre 1 y 360)
- Response:
  - `cuotaMensual`
  - `interesTotal`
  - `totalPagar`

Requisitos:

- Validar datos de entrada con `jakarta.validation`.
- Implementar logica en una clase de servicio.
- Manejar errores de negocio en `GlobalExceptionHandler`.
- Documentar endpoint en Swagger.
- Crear al menos 2 pruebas:
  - caso exitoso
  - caso invalido

Formula sugerida (cuota fija):

```text
cuota = P * (r * (1 + r)^n) / ((1 + r)^n - 1)
```

Donde:

- `P` = monto
- `r` = tasa mensual (`tasaAnual / 12 / 100`)
- `n` = numero de meses

### Paso 9 - Contract-first: OpenAPI en YAML + OpenAPI Generator *(desafio)*

Objetivo: adoptar enfoque **contract-first**: definir la API en un archivo OpenAPI (YAML), generar desde Maven las **interfaces** Spring que describen cada endpoint, y hacer que sus `@RestController` **implementen** esas interfaces. **No deben cambiar** las rutas ni la forma del JSON que ya probamos en pasos anteriores (los `curl` y `mvn test` deben seguir comportandose igual).

#### 9.1 Inventario: todo debe estar en el YAML

Cada operacion existente en el codigo tiene que aparecer en el contrato. Referencia de **tags** (sirven para agrupar; con `useTags` el generador suele crear **una interfaz Java por tag**), metodo, ruta y notas:

| Tag sugerido | Metodo HTTP | Ruta actual | Notas |
| :--- | :--- | :--- | :--- |
| `workshop` | GET | `/api/v1` | Objeto con `estado` y `mensaje`. |
| `workshop` | GET | `/api/v1/saludos` | Query `nombre`, valor por defecto `Mundo`. |
| `workshop` | POST | `/api/v1/saludos` | Cuerpo/respuesta alineados con `SaludoRequest` / `SaludoResponse`. |
| `simulaciones` | POST | `/api/v1/simulaciones/prestamo` | `PrestamoRequest` / `PrestamoResponse`. |
| `demo-estado` | POST | `/api/v1/demo/estado/singleton/{valor}` | Respuesta `{ tipo, valorActual }`. |
| `demo-estado` | GET | `/api/v1/demo/estado/singleton` | Idem. |
| `demo-estado` | POST | `/api/v1/demo/estado/singleton/reset` | Idem. |
| `demo-estado` | POST | `/api/v1/demo/estado/manual/{valor}` | Idem. |
| `demo-estado` | GET | `/api/v1/demo/estado/manual` | Idem. |

En cada operacion definan un **`operationId`** claro (sera el nombre del metodo en la interfaz generada). Ejemplos: `getWorkshopHealth`, `saludarPorGet`, `saludarPorPost`, `simularPrestamo`; para la demo de estado, nombres explicitos como `actualizarSingleton`, `obtenerSingleton`, `reiniciarSingleton`, `actualizarManual`, `obtenerManual`.

Ubicacion recomendada del archivo: `src/main/resources/openapi/openapi.yaml`.

#### 9.2 Que deben hacer (orden sugerido)

1. **Escribir el contrato**  
   Completar `openapi.yaml` con `paths`, `components.schemas`, tags y `operationId` de forma que refleje **exactamente** las rutas y los cuerpos/respuestas actuales (tipos, query params, path params).

2. **Configurar Maven**  
   - Agregar el plugin `openapi-generator-maven-plugin` (generator `spring`) ejecutado en fase `generate-sources`.  
   - Opciones utiles: `interfaceOnly`, `useTags`, `useSpringBoot3`, `useJakartaEe`, validacion de beans si aplica.  
   - Para **no** generar modelos duplicados encima de los records/DTO que ya tienen en `com.ejemplo.demo.api.dto`, investiguen `importMappings` y `generateModels=false` (buena practica cuando el modelo Java ya existe).  
   - Registrar la carpeta de fuentes generadas (por ejemplo con `build-helper-maven-plugin` y `add-source`) para que compile en IDE y CI.

3. **Refactorizar controladores**  
   Tras `mvn generate-sources`, localicen las interfaces generadas (por ejemplo `WorkshopApi`, `SimulacionesApi`, y una tercera para `demo-estado`). Hagan que cada `@RestController` **implemente** la interfaz que le corresponda, muevan la logica a los metodos `@Override` y eliminen anotaciones duplicadas si Spring ya las hereda de la interfaz (comprueben con una prueba). **Mantengan** inyeccion de servicios y reglas de negocio igual que antes.

4. **Congelar el contrato publico**  
   Si `mvn test` falla, lo mas probable es que el YAML no coincida con lo que esperan los tests (nombres de campos JSON, rutas, metodos). Ajusten el contrato o el mapeo hasta que todo pase; no cambien los tests salvo que el docente lo autorice.

5. **Documentacion y buenas practicas (lectura)**  
   Revisen la guia del generator `spring` en [OpenAPI Generator](https://openapi-generator.tech/docs/generation/) y, si quieren contexto de diseno, [Contract-first con OpenAPI](https://swagger.io/blog/api-design/openapi-driven-contract-first-development/). Idea clave: el YAML es la fuente de verdad; los cambios de API conscientes empiezan ahi.

Comando util durante el trabajo:

```bash
mvn generate-sources
```

Verificar al final:

```bash
mvn test
```

---

## Demo adicional: Singleton vs no singleton

Esta comparacion ya esta implementada en el proyecto para demostracion en clase.

### Caso singleton (con `@Service`)

```bash
curl -X POST http://localhost:8080/api/v1/demo/estado/singleton/reset
curl -X POST http://localhost:8080/api/v1/demo/estado/singleton/25
curl http://localhost:8080/api/v1/demo/estado/singleton
```

En la segunda llamada se mantiene el valor (`25`), porque Spring reutiliza la misma instancia.

### Caso manual (sin `@Service`, usando `new`)

```bash
curl -X POST http://localhost:8080/api/v1/demo/estado/manual/25
curl http://localhost:8080/api/v1/demo/estado/manual
```

La consulta devuelve `0`, porque cada endpoint crea una instancia nueva.

---

## Checklist final

- [ ] Proyecto corre en local
- [ ] GET `/api/v1` responde OK
- [ ] GET `/api/v1/saludos` habilitado
- [ ] POST `/api/v1/saludos` habilitado y validando
- [ ] Reglas de negocio implementadas
- [ ] Manejo de errores de negocio implementado
- [ ] Swagger/OpenAPI habilitado y accesible
- [ ] Endpoint nuevo implementado
- [ ] Tests del endpoint nuevo en verde
- [ ] Pruebas pasando (`mvn test`)
- [ ] (Paso 9) YAML contract-first completo; interfaces generadas desde `pom.xml`
- [ ] (Paso 9) Controladores implementan interfaces; rutas y JSON sin regresiones

---

## Incremento progresivo (semana 13 al 17 de abril)

Como siguiente etapa del curso, este proyecto incorpora un incremento progresivo enfocado en persistencia con JPA.

- Periodo de trabajo: **del 13 al 17 de abril**.
- Guia oficial del incremento: [`TareaJpa.md`](TareaJpa.md).
- Alcance general:
  - Integrar Spring Data JPA.
  - Configurar base de datos (PostgreSQL en la tarea principal).
  - Modelar 2 entidades relacionadas.
  - Exponer 2 APIs con CRUD completo y buenas practicas.

Recomendacion para clase: pueden realizar una demo inicial con H2 para reducir friccion de entorno, y luego completar la entrega final siguiendo los lineamientos de `TareaJpa.md`.

---

## Notas de entrega

### Paso 9 — Contract-first: decisiones de implementacion

El archivo `src/main/resources/openapi/openapi.yaml` es la **fuente de verdad** de la API. Cubre todos los endpoints descritos en la tabla del Paso 9, con `operationId` explicitos y schemas alineados con los DTOs existentes.

El `pom.xml` incluye el plugin `openapi-generator-maven-plugin` (generator `spring`) con las opciones:
- `interfaceOnly=true`: solo genera interfaces, no implementaciones.
- `useTags=true`: una interfaz Java por tag (`WorkshopApi`, `SimulacionesApi`, `DemoEstadoApi`, etc.).
- `useSpringBoot3=true` + `useJakartaEe=true`: compatibilidad con Spring Boot 3 y Jakarta EE.

Las fuentes generadas se registran con `build-helper-maven-plugin` para que compile en IDE y CI.

Comando para regenerar:

```bash
mvn generate-sources
```

---

### TareaJpa — Decisiones de configuracion

**`ddl-auto=update` en desarrollo**: Hibernate aplica cambios incrementales al esquema (agrega columnas/tablas nuevas sin borrar datos). Es comodo durante el desarrollo activo del modelo, pero **no se recomienda en produccion** porque no puede revertir cambios (no elimina columnas, no renombra).

**En produccion la alternativa recomendada es**:
```properties
spring.jpa.hibernate.ddl-auto=validate
```
Hibernate valida que el esquema existente coincida con las entidades y falla si hay diferencias. Los cambios se aplican con una herramienta de migraciones como **Flyway** o **Liquibase**, que versionan el esquema y permiten rollback controlado.

**Tests con H2**: el perfil `test` usa H2 en memoria con `ddl-auto=create-drop` para mayor aislamiento. Limitacion: H2 no tiene exactamente el mismo dialecto que PostgreSQL (tipos, funciones especificas); pruebas criticas de esquema deben correr contra PostgreSQL real (con Testcontainers).

