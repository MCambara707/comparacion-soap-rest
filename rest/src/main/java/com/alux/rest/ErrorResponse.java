package com.alux.rest;

// Otro record simple, esta vez para representar el JSON de error
// que le devolvemos al cliente cuando algo sale mal.
public record ErrorResponse(String error, String detalle) {}