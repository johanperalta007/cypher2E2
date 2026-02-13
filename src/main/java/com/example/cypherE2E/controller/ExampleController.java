package com.example.cypherE2E.controller;

import com.avaldigitallabs.lib.advicer.NoRestCipher;
import com.avaldigitallabs.lib.advicer.RestCipher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ExampleController {

    private static final Logger log = LoggerFactory.getLogger(ExampleController.class);
    private final List<String> receivedMessages = new ArrayList<>();

    @org.springframework.beans.factory.annotation.Value("${adl.rest-cipher.rsaPublicKey}")
    private String rsaPublicKey;

    @org.springframework.beans.factory.annotation.Value("${adl.rest-cipher.rsaPrivateKey}")
    private String rsaPrivateKey;

    @org.springframework.beans.factory.annotation.Value("${adl.rest-cipher.signature-algorithm:HmacSHA1}")
    private String signatureAlgorithm;

    private final ObjectMapper objectMapper = new ObjectMapper();


    // ========== ENDPOINT PARA OBTENER PUBLIC KEY Y HASH ==========
    @GetMapping("/api-key")
    @NoRestCipher
    public ResponseEntity<ApiResponse> handshake(@RequestParam("timestamp") Long clientTimestamp) {
        long serverTimestamp = System.currentTimeMillis();

        String hash = generateHmacHash(serverTimestamp, clientTimestamp);

        HandshakeData handshakeData = new HandshakeData(
            new String(java.util.Base64.getDecoder().decode(rsaPublicKey), java.nio.charset.StandardCharsets.UTF_8),
            new TimestampInfo(serverTimestamp, clientTimestamp, hash)
        );

        try {
            String dataJson = objectMapper.writeValueAsString(handshakeData);
            ApiResponse response = new ApiResponse(200, "Success", dataJson);

            log.info("🔑 Handshake generado - Server: {}, Client: {}, Hash: {}",
                     serverTimestamp, clientTimestamp, hash);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error serializando respuesta: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(new ApiResponse(500, "Error generating response", null));
        }
    }

    // ========== ENDPOINT SIN CIFRADO (para pruebas) ==========
    @PostMapping("/test-plain")
    @NoRestCipher
    public ResponseEntity<TestResponse> testPlain(@RequestBody TestRequest request) {
        log.info("🔓 [SIN CIFRADO] Recibido: {}", request.name());

        return ResponseEntity.ok(new TestResponse(
            "Hola " + request.name() + "! Este mensaje NO está cifrado",
            "plain"
        ));
    }

    // ========== ENDPOINT CON CIFRADO E2E ==========
    @PostMapping("/test-encrypted")
    @RestCipher
    public ResponseEntity<TestResponse> testEncrypted(@RequestBody TestRequest request) {
        log.info("🔐 [CIFRADO E2E] Mensaje descifrado: {}", request.name());

        // Guardar mensaje recibido
        receivedMessages.add(request.name());

        return ResponseEntity.ok(new TestResponse(
            "Hola " + request.name() + "! Este mensaje SERÁ CIFRADO automáticamente",
            "encrypted"
        ));
    }

    // ========== ENDPOINT POST CON CIFRADO E2E (descifra entrada, cifra salida) ==========
    @PostMapping("/process")
    @RestCipher
    public ResponseEntity<ProcessResponse> process(@RequestBody ProcessRequest request) {
        log.info("🔐 [E2E] Mensaje descifrado recibido: {}", request.message());
        Date fecha = new Date();
        // Aquí va tu lógica de negocio con el mensaje ya descifrado
        String processedMessage = "Procesado: " + request.message() + " " + fecha.toString();

        // La librería cifra automáticamente la respuesta
        return ResponseEntity.ok(new ProcessResponse(200, "Success", processedMessage));
    }

    // ========== VER MENSAJES RECIBIDOS ==========
    @GetMapping("/messages")
    @NoRestCipher
    public ResponseEntity<MessagesResponse> getMessages() {
        return ResponseEntity.ok(new MessagesResponse(
            receivedMessages.size(),
            receivedMessages
        ));
    }

    /**
     * Genera un hash HMAC basado en los timestamps del servidor y cliente
     * Equivalente a la lógica JavaScript:
     * hmac.update(`${serverTimestamp} ${clientTimestamp}`)
     */
    private String generateHmacHash(long serverTimestamp, long clientTimestamp) {
        try {
            // Mensaje a firmar: "serverTimestamp clientTimestamp"
            String message = serverTimestamp + " " + clientTimestamp;

            // Decodificar la llave privada desde Base64
            byte[] keyBytes = java.util.Base64.getDecoder().decode(rsaPrivateKey);

            // Crear la clave secreta para HMAC
            javax.crypto.spec.SecretKeySpec secretKey = new javax.crypto.spec.SecretKeySpec(
                keyBytes,
                signatureAlgorithm
            );

            // Inicializar HMAC
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance(signatureAlgorithm);
            mac.init(secretKey);

            // Generar el hash
            byte[] hmacBytes = mac.doFinal(message.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            // Codificar en Base64
            return java.util.Base64.getEncoder().encodeToString(hmacBytes);

        } catch (Exception e) {
            log.error("Error generando HMAC hash: {}", e.getMessage(), e);
            return "";
        }
    }
}

record ExampleRequest(String message) {}
record ExampleResponse(String result) {}
record TestRequest(String name) {}
record TestResponse(String message, String type) {}
record MessagesResponse(int total, List<String> messages) {}
record ApiResponse(int code, String message, String data) {}
record HandshakeData(String publicKey, TimestampInfo timestamp) {}
record TimestampInfo(long server, long client, String hash) {}
record ProcessRequest(String message) {}
record ProcessResponse(int code, String message, String data) {}
