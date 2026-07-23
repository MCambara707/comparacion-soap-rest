package com.alux.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

// @WebService marca esta interfaz como el "contrato" de nuestro servicio SOAP.
// Cada método anotado con @WebMethod se convierte en una operación del WSDL.
@WebService
public interface ConversorMonedaService {

    @WebMethod
    double convertir(
            @WebParam(name = "monto") double monto,
            @WebParam(name = "monedaOrigen") String monedaOrigen,
            @WebParam(name = "monedaDestino") String monedaDestino
    );

}