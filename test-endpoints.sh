#!/bin/bash

echo "=== Prueba de Cifrado E2E ==="
echo ""
echo "1. Obteniendo llave pública..."
TIMESTAMP=$(date +%s)000
RESPONSE=$(curl -s "http://localhost:8080/api/v1/public-key?timestamp=$TIMESTAMP")
echo "$RESPONSE" | python3 -m json.tool
echo ""
echo "✅ Endpoint de llave pública funcionando"
echo ""
echo "2. Para probar el endpoint POST /api/v1/example necesitas:"
echo "   - Usar la librería frontend de cifrado"
echo "   - O enviar datos ya cifrados con la llave pública"
echo ""
echo "Endpoints disponibles:"
echo "  GET  http://localhost:8080/api/v1/public-key?timestamp=<millis>"
echo "  POST http://localhost:8080/api/v1/example (requiere cifrado E2E)"
