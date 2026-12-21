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
