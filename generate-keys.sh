#!/bin/bash

# Generar par de llaves RSA de 3072 bits
openssl genpkey -algorithm RSA -out PRIVATE.pem -pkeyopt rsa_keygen_bits:3072
openssl rsa -pubout -in PRIVATE.pem -out PUBLIC.pem

echo "Llaves generadas:"
echo "- PRIVATE.pem"
echo "- PUBLIC.pem"
echo ""
echo "Para usar en variables de entorno, codifica en base64:"
echo "export RSA_PRIVATE_KEY=\$(cat PRIVATE.pem | base64)"
echo "export RSA_PUBLIC_KEY=\$(cat PUBLIC.pem | base64)"
