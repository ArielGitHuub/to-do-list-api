# API de Tareas por hacer

[![CI/CD](https://github.com/ArielGitHuub/to-do-list-api/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/ArielGitHuub/to-do-list-api/actions/workflows/ci-cd.yml)

Trabajo final de **Integración y despliegue continuo** (UDLA, Grupo 20).
API REST con operaciones CRUD sobre tareas, con un pipeline de CI/CD en GitHub Actions que la compila, la prueba y la despliega en una instancia de AWS EC2 por SSH.

**Autores:** Felipe Boada, Francisco Mejía, Ariel Tejada y Yusely Zapata.

## Enlaces

| Qué | Dónde |
|-----|-------|
| API desplegada (Swagger UI) | http://13.59.72.1:8080/swagger-ui/index.html |
| Listado de tareas (JSON) | http://13.59.72.1:8080/api/tasks |
| Ejecuciones del pipeline | https://github.com/ArielGitHuub/to-do-list-api/actions |

> El servidor de AWS puede estar apagado después de la calificación. En ese caso, ejecuta el proyecto en local (ver abajo).

## Tecnologías

- Java 17 y Spring Boot 3.5 (Web, Data JPA, Validation)
- Gradle 8.14 (se incluye el *wrapper*, no hace falta instalarlo)
- Base de datos H2 en archivo
- Swagger UI con springdoc-openapi
- JUnit 5 y Mockito para las pruebas
- GitHub Actions y AWS EC2 (Ubuntu 24.04)

## Ejecutar en local

**Requisito:** tener instalado **JDK 17**. Gradle se descarga solo la primera vez (necesita internet).

En Windows (PowerShell o CMD), dentro de la carpeta del proyecto:

```powershell
.\gradlew.bat bootRun
```

En Mac o Linux:

```bash
./gradlew bootRun
```

Cuando arranque, abre:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- API: http://localhost:8080/api/tasks

Los datos se guardan en la carpeta `data/`, que se crea sola y no se sube al repositorio.

## Pruebas

```bash
./gradlew test        # en Windows: .\gradlew.bat test
```

Hay 9 pruebas automáticas: 4 del servicio (`TaskServiceTest`) y 5 del controlador (`TaskControllerTest`). Usan una base de datos en memoria, así que no tocan los datos reales.

## Endpoints

| Método | Ruta | Acción | Respuesta |
|--------|------|--------|-----------|
| GET | `/api/tasks` | Listar tareas | 200 |
| GET | `/api/tasks/{id}` | Ver una tarea | 200 / 404 |
| POST | `/api/tasks` | Crear | 201 / 400 |
| PUT | `/api/tasks/{id}` | Actualizar | 200 / 400 / 404 |
| DELETE | `/api/tasks/{id}` | Eliminar | 204 / 404 |

Cuerpo para crear o actualizar. El título es obligatorio y admite hasta 100 caracteres:

```json
{ "title": "Estudiar", "description": "Repasar CI/CD", "completed": false }
```

Ejemplo con `curl`:

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Estudiar","description":"Repasar CI/CD","completed":false}'

curl http://localhost:8080/api/tasks
```

## Estructura del proyecto

```
.github/workflows/ci-cd.yml    Pipeline de GitHub Actions
.gitlab-ci.yml                 Alternativa para GitLab (GitHub la ignora)
src/main/java/com/grupo20/todo/
    TodoApplication            Punto de entrada
    Task                       Entidad (id, title, description, completed)
    TaskRepository             Acceso a datos
    TaskService                Lógica de negocio
    TaskController             Endpoints REST
    TaskNotFoundException      Error 404
src/test/                      Pruebas unitarias
build.gradle, gradlew          Construcción del proyecto
```

## Pipeline CI/CD

El archivo es `.github/workflows/ci-cd.yml`. Tiene cinco etapas, y cada una espera a que la anterior termine bien:

```
build  →  test  →  packing  →  deploy  →  verify
```

| Etapa | Qué hace |
|-------|----------|
| **build** | Compila el proyecto y genera el `.jar` |
| **test** | Ejecuta las pruebas unitarias y guarda el reporte |
| **packing** | Copia el `.jar` a la instancia EC2 con `scp` |
| **deploy** | Detiene la versión anterior y arranca la nueva por SSH |
| **verify** | Comprueba que la API responda en el puerto 8080 |

- `build` y `test` corren en cada `push` y `pull request`.
- `packing`, `deploy` y `verify` solo corren al subir a la rama `main`.
- Si una etapa falla, las siguientes no se ejecutan. Por eso una prueba que falle impide el despliegue.

## Despliegue en AWS EC2

### Preparar la instancia (una sola vez)

1. Crear una instancia **Ubuntu Server 24.04** y guardar el archivo `.pem` del par de claves.
2. En el *Security Group*, abrir los puertos **22** (SSH) y **8080** (API).
3. Conectarse por SSH e instalar Java:

```bash
sudo apt update && sudo apt install -y openjdk-17-jre-headless
```

### Configurar GitHub

En el repositorio, **Settings → Secrets and variables → Actions**:

| Nombre | Pestaña | Valor |
|--------|---------|-------|
| `AWS_KEY` | Secrets | Contenido completo del archivo `.pem` |
| `EC2_HOST` | Variables | IP pública de la instancia |

La clave **nunca** debe subirse al repositorio. El `.gitignore` ya excluye `*.pem` y `AWS_KEY`.

## Cambios respecto al código visto en clase

- El ejemplo de clase usa la sintaxis de GitLab CI; aquí se adaptó a GitHub Actions. `.gitlab-ci.yml` queda como alternativa.
- La ruta fija de la clave se reemplazó por el secreto `AWS_KEY`, y la IP fija por la variable `EC2_HOST`.
- Se crea la carpeta de destino antes del `scp`.
- `pkill` apunta solo a `api.jar`, no a cualquier proceso `java -jar`, y se espera antes de reiniciar.
- La salida de la aplicación se guarda en `app.log` para poder diagnosticar fallos.
- Se añadió la etapa `verify`, que confirma que la API responde después del despliegue.

## Limitaciones

- La API no tiene autenticación.
- `StrictHostKeyChecking=no` omite la verificación de la identidad del servidor. Sirve para el trabajo, no para producción.
- La IP pública de la instancia cambia al detenerla y encenderla: hay que actualizar `EC2_HOST`.
- Detener o terminar la instancia al finalizar para evitar cobros.
