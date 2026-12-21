package cl.ufro.isoft.prestamos;

import java.util.List;

public class ValidadorPrestamo {

    public ResultadoValidacion validar(String cadena) {
        return new ResultadoValidacion(false, List.of());
    }

    public record ResultadoValidacion(boolean valido, List<ErrorCampo> errores) {
    }

    public record ErrorCampo(String campo, String mensaje) {
    }
}
