package cl.ufro.isoft.prestamos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public class ValidadorPrestamo {

    private static final int CANTIDAD_CAMPOS = 5;
    private static final String RUTA_CATALOGO = "libros.csv";

    private static final Pattern FORMATO_CODIGO = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    private static final Pattern FORMATO_RUT = Pattern.compile("^\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]$");
    private static final Pattern FORMATO_FECHA = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final DateTimeFormatter FORMATO_ISO =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private static final Map<String, Integer> PLAZO_MAXIMO_POR_TIPO =
            Map.of("estudiante", 7, "funcionario", 10, "docente", 14);

    private final Set<String> codigosCatalogo;

    public ValidadorPrestamo() {
        this.codigosCatalogo = cargarCatalogo();
    }

    public ResultadoValidacion validar(String cadena) {
        String[] campos = cadena == null ? new String[0] : cadena.split(",", -1);
        if (campos.length != CANTIDAD_CAMPOS) {
            return new ResultadoValidacion(false,
                    List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos")));
        }

        List<ErrorCampo> errores = new ArrayList<>();
        agregarError(errores, "codigo_libro", validarCodigoLibro(campos[0]));
        agregarError(errores, "rut_usuario", validarRut(campos[1]));

        Integer plazoMaximo = PLAZO_MAXIMO_POR_TIPO.get(campos[2]);
        if (plazoMaximo == null) {
            agregarError(errores, "tipo_usuario", "Tipo de usuario no válido");
        }

        LocalDate fechaPrestamo = leerFecha(campos[3]);
        String errorPrestamo = validarFechaPrestamo(fechaPrestamo);
        agregarError(errores, "fecha_prestamo", errorPrestamo);

        LocalDate fechaDevolucion = leerFecha(campos[4]);
        boolean validarRelaciones = plazoMaximo != null && errorPrestamo == null;
        agregarError(errores, "fecha_devolucion",
                validarFechaDevolucion(fechaPrestamo, fechaDevolucion, plazoMaximo, validarRelaciones));

        return new ResultadoValidacion(errores.isEmpty(), List.copyOf(errores));
    }

    private String validarCodigoLibro(String codigo) {
        if (!FORMATO_CODIGO.matcher(codigo).matches()) {
            return "Formato de código no válido";
        }
        if (!codigosCatalogo.contains(codigo)) {
            return "Código no encontrado en el catálogo";
        }
        return null;
    }

    private static String validarRut(String rut) {
        if (!FORMATO_RUT.matcher(rut).matches()) {
            return "Formato de RUT no válido";
        }
        String cuerpo = rut.substring(0, rut.indexOf('-')).replace(".", "");
        char digitoIngresado = rut.charAt(rut.length() - 1);
        if (calcularDigitoVerificador(cuerpo) != digitoIngresado) {
            return "Dígito verificador incorrecto";
        }
        return null;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }

    private static String validarFechaPrestamo(LocalDate fechaPrestamo) {
        if (fechaPrestamo == null) {
            return "Formato de fecha no válido";
        }
        if (fechaPrestamo.isAfter(LocalDate.now())) {
            return "La fecha de préstamo no puede ser posterior a la fecha actual";
        }
        return null;
    }

    private static String validarFechaDevolucion(LocalDate fechaPrestamo, LocalDate fechaDevolucion,
            Integer plazoMaximo, boolean validarRelaciones) {
        if (fechaDevolucion == null) {
            return "Formato de fecha no válido";
        }
        if (!validarRelaciones) {
            return null;
        }
        if (!fechaDevolucion.isAfter(fechaPrestamo)) {
            return "La fecha de devolución debe ser posterior a la fecha de préstamo";
        }
        if (ChronoUnit.DAYS.between(fechaPrestamo, fechaDevolucion) > plazoMaximo) {
            return "El plazo excede el máximo permitido para el tipo de usuario";
        }
        return null;
    }

    private static LocalDate leerFecha(String texto) {
        if (!FORMATO_FECHA.matcher(texto).matches()) {
            return null;
        }
        try {
            return LocalDate.parse(texto, FORMATO_ISO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static void agregarError(List<ErrorCampo> errores, String campo, String mensaje) {
        if (mensaje != null) {
            errores.add(new ErrorCampo(campo, mensaje));
        }
    }

    private static Set<String> cargarCatalogo() {
        InputStream recurso = ValidadorPrestamo.class.getClassLoader().getResourceAsStream(RUTA_CATALOGO);
        if (recurso == null) {
            throw new IllegalStateException("No se encontró el recurso " + RUTA_CATALOGO);
        }
        Set<String> codigos = new HashSet<>();
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(recurso, StandardCharsets.UTF_8))) {
            lector.readLine();
            String linea;
            while ((linea = lector.readLine()) != null) {
                String codigo = linea.split(",", -1)[0].trim();
                if (!codigo.isEmpty()) {
                    codigos.add(codigo);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el recurso " + RUTA_CATALOGO, e);
        }
        return Set.copyOf(codigos);
    }

    public record ResultadoValidacion(boolean valido, List<ErrorCampo> errores) {
    }

    public record ErrorCampo(String campo, String mensaje) {
    }
}
