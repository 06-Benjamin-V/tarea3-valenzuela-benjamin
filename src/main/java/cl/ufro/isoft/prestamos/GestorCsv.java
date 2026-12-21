package cl.ufro.isoft.prestamos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

final class GestorCsv {

    private final Set<String> codigos;

    GestorCsv(String recurso) {
        this.codigos = cargarCodigos(recurso);
    }

    boolean contieneCodigo(String codigo) {
        return codigos.contains(codigo);
    }

    private static Set<String> cargarCodigos(String recurso) {
        InputStream entrada = GestorCsv.class.getClassLoader().getResourceAsStream(recurso);
        if (entrada == null) {
            throw new IllegalStateException("No se encontró el recurso " + recurso);
        }
        Set<String> codigos = new HashSet<>();
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            boolean primeraLinea = true;
            String linea;
            while ((linea = lector.readLine()) != null) {
                String codigo = linea.split(",", -1)[0].trim();
                if (!primeraLinea && !codigo.isEmpty()) {
                    codigos.add(codigo);
                }
                primeraLinea = false;
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el recurso " + recurso, e);
        }
        return Set.copyOf(codigos);
    }
}
