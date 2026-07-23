package com.alux.soap;

import jakarta.jws.WebService;

// endpointInterface indica qué interfaz está implementando este servicio.
// serviceName es el nombre que va a aparecer en el WSDL como <service>.
@WebService(endpointInterface = "com.alux.soap.ConversorMonedaService",
        serviceName = "ConversorMonedaService")
public class ConversorMonedaServiceImpl implements ConversorMonedaService {

    // Tasas de cambio fijas, solo para el ejemplo (no consultamos ninguna API externa).
    // La clave es "ORIGEN_DESTINO" y el valor cuánto vale 1 unidad de origen en destino.
    private static final double USD_A_GTQ = 7.75;
    private static final double GTQ_A_USD = 1 / USD_A_GTQ;
    private static final double USD_A_EUR = 0.92;
    private static final double EUR_A_USD = 1 / USD_A_EUR;

    @Override
    public double convertir(double monto, String monedaOrigen, String monedaDestino) {
        String origen = monedaOrigen.toUpperCase();
        String destino = monedaDestino.toUpperCase();

        if (origen.equals(destino)) {
            return monto;
        }

        double tasa = obtenerTasa(origen, destino);
        return monto * tasa;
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
}