package com.alux.rest;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

// @RestController marca esta clase como un controlador cuyos métodos
// devuelven directamente datos (JSON), no vistas HTML.
// @RequestMapping define el prefijo común de todas las rutas de esta clase.
@RestController
@RequestMapping("/api/conversion")
public class ConversorMonedaController {

    private static final double USD_A_GTQ = 7.75;
    private static final double GTQ_A_USD = 1 / USD_A_GTQ;
    private static final double USD_A_EUR = 0.92;
    private static final double EUR_A_USD = 1 / USD_A_EUR;

    // @GetMapping mapea este método a peticiones HTTP GET.
    // Las llaves {} en la ruta son variables de path que se capturan con @PathVariable.
    // Ejemplo de uso: GET /api/conversion/100/USD/GTQ
    @GetMapping("/{monto}/{monedaOrigen}/{monedaDestino}")
    public ResultadoConversion convertir(
            @PathVariable("monto") double monto,
            @PathVariable("monedaOrigen") String monedaOrigen,
            @PathVariable("monedaDestino") String monedaDestino) {

        String origen = monedaOrigen.toUpperCase();
        String destino = monedaDestino.toUpperCase();

        double resultado;
        if (origen.equals(destino)) {
            resultado = monto;
        } else {
            resultado = monto * obtenerTasa(origen, destino);
        }

        // Spring convierte automáticamente este objeto Java a JSON en la respuesta.
        return new ResultadoConversion(monto, origen, destino, resultado);
    }

    private double obtenerTasa(String origen, String destino) {
        String par = origen + "_" + destino;
        switch (par) {
            case "USD_GTQ": return USD_A_GTQ;
            case "GTQ_USD": return GTQ_A_USD;
            case "USD_EUR": return USD_A_EUR;
            case "EUR_USD": return EUR_A_USD;
            default:
                throw new IllegalArgumentException(
                        "Conversión no soportada: " + origen + " a " + destino);
        }
    }

    // @ExceptionHandler intercepta cualquier IllegalArgumentException que se lance
// DENTRO de este controlador (por ejemplo, en obtenerTasa()), y en vez de dejar
// que Spring devuelva el 500 genérico, nos deja controlar la respuesta nosotros.
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // fuerza el código HTTP 400
    public ErrorResponse manejarMonedaInvalida(IllegalArgumentException ex) {
        return new ErrorResponse("Solicitud inválida", ex.getMessage());
    }
}