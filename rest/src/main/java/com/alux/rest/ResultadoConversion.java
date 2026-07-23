package com.alux.rest;

// Un "record" de Java: una forma corta de crear una clase inmutable
// que solo guarda datos. Genera automáticamente el constructor, los getters,
// equals, hashCode y toString.
// Spring lo convierte directo a JSON usando el nombre de cada campo como clave.
public record ResultadoConversion(
        double monto,
        String monedaOrigen,
        String monedaDestino,
        double resultado
) {}