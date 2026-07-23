package com.alux.soap;

import jakarta.xml.ws.Endpoint;

public class PublicadorSoap {

    public static void main(String[] args) {
        String url = "http://localhost:8888/ws/conversorMoneda";

        // Endpoint.publish levanta un mini servidor HTTP interno
        // y expone la instancia de ConversorMonedaServiceImpl como servicio SOAP en esa URL.
        Endpoint.publish(url, new ConversorMonedaServiceImpl());

        System.out.println("Servicio SOAP publicado en: " + url);
        System.out.println("WSDL disponible en: " + url + "?wsdl");
    }
}