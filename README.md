# API de Tareas por hacer — Grupo 20

API REST con Spring Boot 3.5, Java 17, Gradle y base de datos H2.

## Endpoints

| Método | Ruta | Acción | Respuesta |
|--------|------|--------|-----------|
| GET | `/api/tasks` | Listar tareas | 200 |
| GET | `/api/tasks/{id}` | Ver una tarea | 200 / 404 |
| POST | `/api/tasks` | Crear | 201 / 400 |
| PUT | `/api/tasks/{id}` | Actualizar | 200 / 400 / 404 |
| DELETE | `/api/tasks/{id}` | Eliminar | 204 / 404 |

Cuerpo para crear o actualizar:

```json
{ "title": "Estudiar", "description": "Repasar CI/CD", "completed": false }
```

## Ejecutar localmente

Requiere JDK 17 y Gradle 8 (IntelliJ IDEA puede gestionar ambos).

```bash
gradle test
gradle bootRun
```

La API queda en `http://localhost:8080/api/tasks`.

Para probarla con botones (Swagger UI): `http://localhost:8080/swagger-ui/index.html`.

## Pipeline CI/CD (`.github/workflows/ci-cd.yml`)

1. **build**: compila y genera el jar.
2. **test**: ejecuta las pruebas unitarias y guarda el reporte.
3. **packing**: copia el jar a EC2 con `scp`.
4. **deploy**: detiene la versión anterior y arranca la nueva.
5. **verify**: comprueba que la API responda.

`packing`, `deploy` y `verify` solo corren en la rama principal.

## Preparar la instancia EC2 (una sola vez)

1. Crear una instancia **Ubuntu** y guardar el archivo `.pem`.
2. En el *Security Group*, abrir los puertos **22** (SSH) y **8080** (API).
3. Conectarse por SSH e instalar Java:

```bash
sudo apt update && sudo apt install -y openjdk-17-jre-headless
```

## Configurar GitHub

En el repositorio, **Settings > Secrets and variables > Actions**:

| Nombre | Pestaña | Valor |
|--------|---------|-------|
| `AWS_KEY` | Secrets | Contenido completo del `.pem` |
| `EC2_HOST` | Variables | IP pública de la instancia |

El resultado de cada ejecución se ve en la pestaña **Actions**.

Luego subir el proyecto (el contenido de esta carpeta va en la raíz del repositorio):

```bash
git init -b main
git add .
git commit -m "API de tareas con CI/CD"
git remote add origin <URL-del-repositorio>
git push -u origin main
```

## Cambios respecto al código visto en clase

- El ejemplo de clase usa la sintaxis de GitLab CI; aquí se adaptó a GitHub Actions. `.gitlab-ci.yml` queda como alternativa y GitHub lo ignora.
- La ruta fija de la clave se reemplazó por el secreto `AWS_KEY`, y la IP fija por `EC2_HOST`.
- Se crea la carpeta de destino antes del `scp`.
- `pkill` apunta solo a `api.jar`, no a cualquier proceso `java -jar`, y se espera antes de reiniciar.
- La salida de la aplicación se guarda en `app.log` para poder diagnosticar fallos.

## Notas

- La IP pública cambia al detener y encender la instancia: actualizar `EC2_HOST`.
- La API no tiene autenticación y `StrictHostKeyChecking=no` omite la verificación del servidor. Sirve para el trabajo, no para producción.
- Detener o terminar la instancia al finalizar para evitar cobros.
