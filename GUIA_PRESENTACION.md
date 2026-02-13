# 🎯 GUÍA DE PRESENTACIÓN - Cifrado E2E

## 📋 Resumen Ejecutivo
Implementación de cifrado end-to-end usando la librería `adl-commons-lib-java-e2e-cypher` en Spring Boot.

---

## 🚀 PASOS PARA LA DEMO

### 1️⃣ Mostrar el Dashboard (2 min)
```
Abrir en navegador: http://localhost:8080
```
- Explica que es la página principal con todos los endpoints disponibles
- Muestra que el servidor está funcionando

### 2️⃣ Demostrar Endpoint de Llave Pública (3 min)
```
Hacer clic en: http://localhost:8080/api/v1/public-key?timestamp=1234567890000
```

**Qué mostrar:**
- La llave pública se expone automáticamente por la librería
- El frontend usa esta llave para cifrar los datos
- El timestamp es para validación de tiempo

**Respuesta esperada:**
```json
{
  "publicKey": "...",
  "timestamp": {
    "server": 1770668633487,
    "client": 1770668633000,
    "hash": "..."
  }
}
```

### 3️⃣ Demostrar Health Check (1 min)
```
Hacer clic en: http://localhost:8080/api/v1/health
```
- Muestra un endpoint SIN cifrado (usando @NoRestCipher)
- Responde: "OK - Server is running"

### 4️⃣ Demostrar Cifrado E2E con Frontend (5 min)

**Configurar tu frontend:**
1. Apuntar a: `http://localhost:8080`
2. El frontend debe:
   - Obtener la llave pública de `/api/v1/public-key?timestamp=<ahora>`
   - Cifrar el mensaje con RSA+AES
   - Enviar POST a `/api/v1/example`

**Endpoint cifrado:**
```
POST http://localhost:8080/api/v1/example
Content-Type: application/json

{
  "message": "Hola desde el frontend"
}
```

**Flujo que ocurre:**
1. Frontend cifra el JSON con la llave pública
2. Backend recibe datos cifrados
3. `@RestCipher` descifra automáticamente el request
4. Tu código procesa el mensaje normal
5. `@RestCipher` cifra automáticamente el response
6. Frontend recibe y descifra la respuesta

---

## 🔧 QUÉ HICE (Explicación Técnica)

### 1. Configuré el proyecto Spring Boot
**Archivo:** `build.gradle`
```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'com.avaldigitallabs.lib:adl-commons-lib-java-e2e-cypher:1.1.0'
}
```

### 2. Generé llaves RSA de 3072 bits
**Comando:**
```bash
./generate-keys.sh
```
Crea: `PRIVATE.pem` y `PUBLIC.pem`

### 3. Configuré variables de entorno
**Archivo:** `.env`
```bash
export RSA_PRIVATE_KEY="<llave_privada_en_base64>"
export RSA_PUBLIC_KEY="<llave_publica_en_base64>"
```

### 4. Configuré la aplicación
**Archivo:** `src/main/resources/application.yml`
```yaml
adl:
  rest-cipher:
    enabled: true
    publicKeyPath: /api/v1/public-key
    timeout: PT40S
    serverTimeout: PT30M
    rsaPrivateKey: ${RSA_PRIVATE_KEY}
    rsaPublicKey: ${RSA_PUBLIC_KEY}
```

### 5. Agregué el ComponentScan
**Archivo:** `Application.java`
```java
@ComponentScan(basePackages = {
    "com.example.cypherE2E",
    "com.avaldigitallabs.lib"  // ← Importante para que funcione
})
```

### 6. Creé controladores con cifrado
**Archivo:** `ExampleController.java`
```java
@RestController
@RequestMapping("/api/v1")
public class ExampleController {
    
    @PostMapping("/example")
    @RestCipher  // ← Descifra request, cifra response
    public ResponseEntity<ExampleResponse> create(@RequestBody ExampleRequest request) {
        return ResponseEntity.ok(new ExampleResponse("Received: " + request.message()));
    }
    
    @GetMapping("/health")
    @NoRestCipher  // ← Sin cifrado
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
```

---

## 🎤 PUNTOS CLAVE PARA LA PRESENTACIÓN

### ✅ Ventajas
- **Seguridad:** Datos cifrados en tránsito con RSA 3072 bits + AES
- **Transparente:** Solo agregar `@RestCipher` al controlador
- **Automático:** La librería maneja todo el cifrado/descifrado
- **Flexible:** Puedes excluir endpoints con `@NoRestCipher`

### 🔑 Conceptos Importantes
- **E2E (End-to-End):** Los datos se cifran en el frontend y solo se descifran en el backend
- **RSA:** Para intercambio seguro de llaves
- **AES:** Para cifrado rápido de datos
- **Timestamp:** Previene ataques de replay

### ⚠️ Consideraciones
- Las llaves RSA deben ser de 3072 bits mínimo
- Nunca subir las llaves al repositorio
- Usar Parameter Store en producción
- El frontend debe usar la librería compatible

---

## 🧪 COMANDOS ÚTILES

### Iniciar servidor
```bash
cd /Users/johan.peralta/Documents/Yo\ soy/dev/cypherE2E
source .env
./gradlew bootRun
```

### Detener servidor
```bash
pkill -f "gradle.*bootRun"
```

### Probar endpoint público
```bash
curl "http://localhost:8080/api/v1/public-key?timestamp=$(date +%s)000"
```

### Ver logs
```bash
tail -f /tmp/boot2.log
```

---

## 📁 ESTRUCTURA DEL PROYECTO

```
cypherE2E/
├── src/main/java/com/example/cypherE2E/
│   ├── Application.java              # Clase principal con @ComponentScan
│   └── controller/
│       ├── HomeController.java       # Dashboard de demo
│       └── ExampleController.java    # Endpoints con cifrado
├── src/main/resources/
│   └── application.yml               # Configuración de cifrado
├── build.gradle                      # Dependencias
├── .env                              # Variables de entorno (NO SUBIR)
├── PRIVATE.pem                       # Llave privada (NO SUBIR)
├── PUBLIC.pem                        # Llave pública (NO SUBIR)
└── generate-keys.sh                  # Script para generar llaves
```

---

## 🎬 ORDEN SUGERIDO DE LA DEMO

1. **Introducción (1 min):** Explica qué es cifrado E2E
2. **Dashboard (2 min):** Muestra http://localhost:8080
3. **Llave Pública (3 min):** Demuestra el endpoint GET
4. **Health Check (1 min):** Muestra endpoint sin cifrado
5. **Frontend (5 min):** Integración completa con cifrado
6. **Código (3 min):** Muestra lo simple que es con `@RestCipher`
7. **Preguntas (5 min)**

**Total: ~20 minutos**

---

## 🔗 URLs para la Demo

- Dashboard: http://localhost:8080
- Llave Pública: http://localhost:8080/api/v1/public-key?timestamp=1234567890000
- Health: http://localhost:8080/api/v1/health
- Endpoint Cifrado: POST http://localhost:8080/api/v1/example

---

¡Éxito en tu presentación! 🚀
