# Tarea 3 - Ingeniería de Software

- Estudiante: Benjamin Valenzuela Novoa
- Usuario de GitHub: 06-Benjamin-V

Validación de solicitudes de préstamo de la Biblioteca Central (Java 21, Spring Boot 4.1.1, Maven).

## Ejecución

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.

## Pruebas

```powershell
.\mvnw.cmd test
```

## Endpoint

`POST /api/prestamos/validar`

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena": "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

En PowerShell:

```powershell
'{"cadena": "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}' | curl.exe -X POST http://localhost:8080/api/prestamos/validar -H "Content-Type: application/json" --data-binary '@-'
```

Respuesta (HTTP 200):

```json
{
  "valido": true,
  "mensaje": "Préstamo validado correctamente",
  "timestamp": "2026-12-20T10:20:00Z"
}
```

Si la solicitud tiene errores en sus campos responde HTTP 200 con `valido: false` y la lista `errores` (`campo` y `mensaje`) en el orden de la cadena. Si la cadena no tiene exactamente 5 campos responde HTTP 400 con un único error del campo `cadena`.

## Informe SonarQube

Ambos análisis se ejecutaron sobre `develop` con cobertura de JaCoCo. El análisis inicial corresponde a `4e3368d` y el final a `0cef779`, después de integrar las correcciones de `feature/SonarQube`.

| Métrica | Antes | Después |
| --- | ---: | ---: |
| Bugs | 1 | 0 |
| Vulnerabilidades | 0 | 0 |
| Cobertura | 74,9 % | 75,3 % |
| Code Smells | 1 | 0 |

| Commit | Problema reportado por SonarQube | Cambio realizado |
| --- | --- | --- |
| `9df98e2` | `java:S2677`. Se descartaba el retorno de `readLine()` al saltar la cabecera. | Se comprobó si la primera lectura devolvía `null` para detectar un CSV vacío. El siguiente análisis mantuvo el hallazgo. |
| `efc3ed0` | `java:S8688`. Se obtenía la fecha con `LocalDate.now()` sin indicar una zona horaria. | Se indicó `ZoneId.systemDefault()` para conservar la fecha local del sistema. |
| `1487f8e` | `java:S2677`. SonarQube seguía marcando la lectura separada de la cabecera. | Se unificó la lectura del CSV en un bucle que utiliza cada línea leída y omite la primera fila. |
