#!/bin/bash
# Avvio rapido con doppio click su macOS - Wedding Planner Studio
cd "$(dirname "$0")/.." || exit 1

echo "=========================================="
echo "  Wedding Planner Studio - Avvio App..."
echo "=========================================="
./gradlew run
if [ $? -ne 0 ]; then
    echo ""
    echo "Errore durante l'avvio. Verifica che MySQL sia attivo su localhost:3306."
    read -r -p "Premi Invio per chiudere..."
fi
