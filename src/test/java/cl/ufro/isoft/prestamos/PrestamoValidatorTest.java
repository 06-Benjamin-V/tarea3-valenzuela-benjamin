package cl.ufro.isoft.prestamos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import cl.ufro.isoft.prestamos.ValidadorPrestamo.ErrorCampo;
import cl.ufro.isoft.prestamos.ValidadorPrestamo.ResultadoValidacion;

class PrestamoValidatorTest {

    private final ValidadorPrestamo validador = new ValidadorPrestamo();

    @Test
    void aceptaCodigoLibroDelCatalogo() {
        verificarValida("INF-0042,20.345.678-6,funcionario,2026-11-10,2026-11-20");
    }

    @Test
    void rechazaCodigoLibroFueraDelCatalogo() {
        verificarError("INF-9999,20.345.678-6,funcionario,2026-11-10,2026-11-20",
                "codigo_libro", "Código no encontrado en el catálogo");
    }

    @Test
    void aceptaRutConDigitoVerificadorK() {
        verificarValida("INF-0042,10.000.013-K,estudiante,2026-11-10,2026-11-15");
    }

    @Test
    void rechazaRutConDigitoVerificadorIncorrecto() {
        verificarError("INF-0042,20.345.678-5,docente,2026-11-10,2026-11-24",
                "rut_usuario", "Dígito verificador incorrecto");
    }

    @Test
    void aceptaTipoUsuarioDocente() {
        verificarValida("INF-0042,20.345.678-6,docente,2026-11-10,2026-11-24");
    }

    @Test
    void rechazaTipoUsuarioFueraDeLaLista() {
        verificarError("INF-0042,20.345.678-6,alumno,2026-11-10,2026-11-15",
                "tipo_usuario", "Tipo de usuario no válido");
    }

    @Test
    void aceptaFechaPrestamoValida() {
        verificarValida("MAT-0107,20.345.678-6,estudiante,2026-10-01,2026-10-05");
    }

    @Test
    void rechazaFechaPrestamoInexistente() {
        verificarError("INF-0042,20.345.678-6,estudiante,2026-02-30,2026-03-05",
                "fecha_prestamo", "Formato de fecha no válido");
    }

    @Test
    void aceptaDevolucionEnPlazoMaximoEstudiante() {
        verificarValida("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17");
    }

    @Test
    void rechazaDevolucionIgualAlPrestamo() {
        verificarError("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-10",
                "fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo");
    }

    @Test
    void rechazaDevolucionConPlazoExcedido() {
        verificarError("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-18",
                "fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario");
    }

    private void verificarValida(String cadena) {
        ResultadoValidacion resultado = validador.validar(cadena);

        assertTrue(resultado.valido(), "Se esperaba una solicitud válida: " + cadena);
        assertEquals(List.of(), resultado.errores(), "Una solicitud válida no debe tener errores: " + cadena);
    }

    private void verificarError(String cadena, String campo, String mensaje) {
        ResultadoValidacion resultado = validador.validar(cadena);

        assertFalse(resultado.valido(), "Se esperaba una solicitud inválida: " + cadena);
        assertEquals(List.of(new ErrorCampo(campo, mensaje)), resultado.errores(),
                "Campo o mensaje distinto al esperado para: " + cadena);
    }
}
