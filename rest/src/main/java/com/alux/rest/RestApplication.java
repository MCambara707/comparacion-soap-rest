package com.alux.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication hace 3 cosas a la vez:
// 1. Marca esta clase como punto de arranque de la app.
// 2. Habilita el auto-configurado de Spring (detecta que tenés spring-boot-starter-web
//    y te levanta un servidor Tomcat embebido automáticamente).
// 3. Escanea este paquete (y subpaquetes) buscando controladores, servicios, etc.
@SpringBootApplication
public class RestApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestApplication.class, args);
    }

}