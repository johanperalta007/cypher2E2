#!/bin/bash

echo "🛑 Deteniendo servidor..."
pkill -f "gradle.*bootRun"
echo "✅ Servidor detenido"
