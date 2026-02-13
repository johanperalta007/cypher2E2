package com.example.cypherE2E.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

    @GetMapping("/")
    @ResponseBody
    public String home() {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <title>Cifrado E2E - Demo</title>
                <style>
                    body { font-family: Arial; max-width: 800px; margin: 50px auto; padding: 20px; }
                    h1 { color: #333; }
                    .endpoint { background: #f4f4f4; padding: 15px; margin: 10px 0; border-radius: 5px; }
                    .method { color: white; padding: 5px 10px; border-radius: 3px; font-weight: bold; }
                    .get { background: #61affe; }
                    .post { background: #49cc90; }
                    code { background: #f4f4f4; padding: 2px 5px; border-radius: 3px; }
                    a { color: #61affe; text-decoration: none; }
                    a:hover { text-decoration: underline; }
                </style>
            </head>
            <body>
                <h1>🔐 Cifrado E2E - Demostración</h1>
                
                <h2>Endpoints Disponibles:</h2>
                
                <div class="endpoint">
                    <span class="method get">GET</span>
                    <strong>/api/v1/public-key</strong>
                    <p>Obtiene la llave pública para cifrado</p>
                    <p>Parámetro: <code>timestamp</code> (milisegundos)</p>
                    <p><a href="/api/v1/public-key?timestamp=1234567890000" target="_blank">👉 Probar ahora</a></p>
                </div>
                
                <div class="endpoint">
                    <span class="method post">POST</span>
                    <strong>/api/v1/example</strong>
                    <p>Endpoint con cifrado E2E (descifra request, cifra response)</p>
                    <p>Body: <code>{"message": "tu mensaje"}</code> (debe estar cifrado)</p>
                    <p>⚠️ Requiere librería frontend de cifrado</p>
                </div>
                
                <div class="endpoint">
                    <span class="method get">GET</span>
                    <strong>/api/v1/health</strong>
                    <p>Health check sin cifrado</p>
                    <p><a href="/api/v1/health" target="_blank">👉 Probar ahora</a></p>
                </div>
                
                <div class="endpoint">
                    <span class="method post">POST</span>
                    <strong>/api/v1/test-plain</strong>
                    <p>🔓 Endpoint SIN cifrado (para pruebas)</p>
                    <p>Body: <code>{"name": "tu nombre"}</code></p>
                    <p>✅ Puedes probarlo directamente desde Postman</p>
                </div>
                
                <div class="endpoint">
                    <span class="method post">POST</span>
                    <strong>/api/v1/test-encrypted</strong>
                    <p>🔐 Endpoint CON cifrado E2E</p>
                    <p>Body: <code>{"name": "tu nombre"}</code> (debe estar cifrado)</p>
                    <p>⚠️ Requiere cifrar el payload con la llave pública</p>
                </div>
                    
                <p><strong>Estado:</strong> ✅ Servidor funcionando correctamente</p>
            </body>
            </html>
            """;
    }
}
