# Comparación SOAP vs REST — Conversor de Moneda

Proyecto académico que implementa una misma funcionalidad (**conversión de moneda**) utilizando dos estilos de servicios web distintos: **SOAP** (Code First, con JAX-WS) y **REST** (con Spring Boot).

## 📋 Requisitos del proyecto

- **Lenguaje:** Java 21
- **Gestor de dependencias:** Maven (proyecto multi-módulo)
- **Módulos:**
  - `soap/` → servicio SOAP implementado con JAX-WS (Jakarta), enfoque *Code First*.
  - `rest/` → servicio REST implementado con Spring Boot 3.3.4.
- **IDE utilizado:** IntelliJ IDEA
- **Cliente de pruebas:** Postman

## 📁 Estructura del proyecto

```
comparacion-soap-rest/
│
├── README.md
├── .gitignore
├── pom.xml                  # POM padre (multi-módulo)
├── soap/
│   ├── pom.xml
│   └── src/main/java/com/alux/soap/
│       ├── ConversorMonedaService.java        # Interfaz / contrato
│       ├── ConversorMonedaServiceImpl.java    # Implementación
│       └── PublicadorSoap.java                # Publica el servicio (main)
├── rest/
│   ├── pom.xml
│   └── src/main/java/com/alux/rest/
│       ├── RestApplication.java               # Clase principal Spring Boot
│       ├── ConversorMonedaController.java     # Controlador REST
│       └── ResultadoConversion.java           # Record de respuesta (DTO)
└── wsdl/
    └── servicio.wsdl        # Copia del WSDL generado por el servicio SOAP
```

## ⚙️ Instrucciones para ejecutar el proyecto

### Requisitos previos
- Tener instalado **JDK 21**.
- Tener instalado **Maven** (o usar el wrapper de Maven de IntelliJ).

### Clonar el repositorio

```bash
git clone <URL-del-repositorio>
cd comparacion-soap-rest
```

### Ejecutar el servicio SOAP

Desde la raíz del proyecto:

```bash
cd soap
mvn compile exec:java -Dexec.mainClass="com.alux.soap.PublicadorSoap"
```

O directamente desde IntelliJ: abrir `PublicadorSoap.java` y ejecutar el método `main()`.

El servicio queda publicado en:
```
http://localhost:8888/ws/conversorMoneda
```

El WSDL generado automáticamente se puede consultar en:
```
http://localhost:8888/ws/conversorMoneda?wsdl
```

### Ejecutar el servicio REST

Desde la raíz del proyecto:

```bash
cd rest
mvn spring-boot:run
```

O directamente desde IntelliJ: abrir `RestApplication.java` y ejecutar el método `main()`.

El servicio queda disponible en:
```
http://localhost:8080
```

> **Nota:** ambos servicios pueden correr al mismo tiempo, ya que usan puertos distintos (`8888` para SOAP y `8080` para REST).

## 🧼 Cómo consumir el servicio SOAP

**Endpoint:** `POST http://localhost:8888/ws/conversorMoneda`
**Header:** `Content-Type: text/xml; charset=UTF-8`

**Body (XML - SOAP Envelope):**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
               xmlns:con="http://soap.alux.com/">
  <soap:Header/>
  <soap:Body>
    <con:convertir>
      <monto>100</monto>
      <monedaOrigen>USD</monedaOrigen>
      <monedaDestino>GTQ</monedaDestino>
    </con:convertir>
  </soap:Body>
</soap:Envelope>
```

**Respuesta esperada:**

```xml
<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/">
  <S:Body>
    <ns2:convertirResponse xmlns:ns2="http://soap.alux.com/">
      <return>775.0</return>
    </ns2:convertirResponse>
  </S:Body>
</S:Envelope>
```

Monedas soportadas en este ejemplo: `USD`, `GTQ`, `EUR`.

## 🌐 Cómo consumir el servicio REST

**Endpoint:** `GET http://localhost:8080/api/conversion/{monto}/{monedaOrigen}/{monedaDestino}`

**Ejemplo con curl:**

```bash
curl http://localhost:8080/api/conversion/100/USD/GTQ
```

**Respuesta esperada (JSON):**

```json
{
  "monto": 100.0,
  "monedaOrigen": "USD",
  "monedaDestino": "GTQ",
  "resultado": 775.0
}
```

## 🧪 Pruebas realizadas

Ambos servicios fueron probados con **Postman**, incluyendo tanto el caso exitoso como el caso de error (moneda no soportada), para poder comparar cómo maneja cada estilo las fallas.

### Caso exitoso

- **SOAP:** petición `POST` con el XML del `Envelope` en el body (`USD` → `GTQ`), verificando la respuesta `200 OK` con el resultado de la conversión dentro de `<return>`.

  ![Prueba servicio SOAP en Postman](img/API%20SOAP.png)

- **REST:** petición `GET` pasando los parámetros directamente en la URL (`USD` → `GTQ`), verificando la respuesta `200 OK` con el JSON de resultado.

  ![Prueba servicio REST en Postman](img/API%20REST.png)

### Caso de error (moneda no soportada, ej. `JPY`)

- **SOAP:** devuelve un `500 Internal Server Error` genérico con un `<soap:Fault>`, sin distinguir si la falla es por un dato inválido del cliente o un error real del servidor.

  ![Error servicio SOAP en Postman](img/API%20SOAP%20ERROR.png)

- **REST:** gracias a un `@ExceptionHandler` personalizado, devuelve un `400 Bad Request` con un JSON descriptivo (`error` y `detalle`), indicando claramente que la falla es responsabilidad del cliente.

  ![Error servicio REST en Postman](img/API%20REST%20ERROR.png)

## 🔍 Comparación entre SOAP y REST

Al implementar la misma operación con ambos enfoques, la diferencia más notoria fue la cantidad de configuración necesaria: en SOAP tuvimos que declarar explícitamente una interfaz con anotaciones (`@WebService`, `@WebMethod`, `@WebParam`), una clase de implementación y una clase adicional para publicar el servicio manualmente con `Endpoint.publish()`, mientras que en REST con Spring Boot bastó con una anotación (`@SpringBootApplication`) y un controlador (`@RestController`) para levantar todo un servidor con sus rutas. REST resultó más sencillo y rápido de implementar, además de que las respuestas en JSON son más livianas y legibles que el XML con `Envelope` de SOAP. También notamos una diferencia clara en el manejo de errores: en SOAP, una moneda no soportada termina en un `500 Internal Server Error` genérico con un `<Fault>`, sin distinguir la causa; en REST pudimos personalizar la respuesta con un `@ExceptionHandler` para devolver un `400 Bad Request` con un mensaje claro, lo que demuestra el mayor control granular que da REST sobre los códigos de estado HTTP. Consideraríamos usar SOAP en contextos donde se necesite un contrato formal y estricto entre sistemas (por ejemplo, integraciones bancarias o empresariales que exigen validación estricta de tipos y transacciones seguras vía WS-Security), y usaríamos REST para aplicaciones web y móviles modernas, APIs públicas, y cualquier escenario donde se priorice la simplicidad, velocidad de desarrollo y bajo consumo de ancho de banda.

## 🤖 Uso de Inteligencia Artificial

Se utilizó Claude (Anthropic) como apoyo para comprender las diferencias entre SOAP y REST, resolver errores de configuración de dependencias en Maven/IntelliJ, y para la generación de esta documentación. Todo el código fue escrito y comprendido paso a paso durante el desarrollo.