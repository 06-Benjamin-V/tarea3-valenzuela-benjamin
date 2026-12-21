package cl.ufro.isoft.prestamos;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.ufro.isoft.prestamos.ValidadorPrestamo.ErrorCampo;
import cl.ufro.isoft.prestamos.ValidadorPrestamo.ResultadoValidacion;

@RestController
@RequestMapping("/api/prestamos")
public class ControladorPrestamo {

    private static final String CAMPO_CADENA = "cadena";
    private static final String MENSAJE_VALIDO = "Préstamo validado correctamente";

    private final ValidadorPrestamo validador;

    public ControladorPrestamo(ValidadorPrestamo validador) {
        this.validador = validador;
    }

    @PostMapping("/validar")
    public ResponseEntity<Object> validar(@RequestBody SolicitudPrestamo solicitud) {
        ResultadoValidacion resultado = validador.validar(solicitud.cadena());
        String timestamp = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();

        if (resultado.valido()) {
            return ResponseEntity.ok(new RespuestaValida(true, MENSAJE_VALIDO, timestamp));
        }

        RespuestaInvalida respuesta = new RespuestaInvalida(false, resultado.errores(), timestamp);
        HttpStatus estado = esErrorDeCadena(resultado.errores()) ? HttpStatus.BAD_REQUEST : HttpStatus.OK;
        return ResponseEntity.status(estado).body(respuesta);
    }

    private static boolean esErrorDeCadena(List<ErrorCampo> errores) {
        return errores.size() == 1 && CAMPO_CADENA.equals(errores.get(0).campo());
    }

    public record SolicitudPrestamo(String cadena) {
    }

    public record RespuestaValida(boolean valido, String mensaje, String timestamp) {
    }

    public record RespuestaInvalida(boolean valido, List<ErrorCampo> errores, String timestamp) {
    }
}
