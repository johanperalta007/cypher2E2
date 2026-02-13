# cypherE2E - Implementación de Cifrado E2E

Proyecto Spring Boot con la librería `adl-commons-lib-java-e2e-cypher` para cifrado end-to-end.

## Requisitos

- Java 17+
- Gradle
- Credenciales JFROG configuradas

## Configuración Inicial

### 1. Generar llaves RSA

```bash
./generate-keys.sh
```

### 2. Configurar variables de entorno

```bash
cp .env.example .env
# Edita .env con tus llaves en base64
source .env
```

### 3. Configurar credenciales JFROG

Crea `~/.gradle/gradle.properties`:

```properties
jfrogUser=tu_usuario
jfrogPassword=tu_password
```

## Ejecutar

```bash
./gradlew bootRun
```

## Endpoints

- `GET /api/v1/public-key?timestamp=<millis>` - Obtener llave pública
- `POST /api/v1/example` - Endpoint de ejemplo con cifrado E2E

## Uso

Todos los controladores con `@RestCipher` automáticamente:
- Descifran el request entrante
- Cifran el response saliente

Para excluir métodos específicos, usa `@NoRestCipher`.
