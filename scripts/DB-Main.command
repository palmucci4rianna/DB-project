#!/bin/bash
# Avvio rapido di DB-MAIN in Docker su macOS (con Screen Sharing VNC)
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
CONTAINER_NAME="DB-main"

echo "=========================================="
echo "  DB-MAIN Launcher (macOS + Docker VNC)"
echo "=========================================="

# 1. Verifica che Docker Desktop sia in esecuzione
if ! docker info >/dev/null 2>&1; then
    echo "Avvio Docker Desktop..."
    open -a Docker
    while ! docker info >/dev/null 2>&1; do
        sleep 2
    done
fi

# 2. Avvia il container DB-main se esiste, oppure avvisa se manca l'immagine
if docker ps -a --format '{{.Names}}' | grep -qx "$CONTAINER_NAME"; then
    docker start "$CONTAINER_NAME" >/dev/null
    # Copia il .lun aggiornato del repo nella cartella interna Exercises per evitare blocchi TCC macOS
    if [ -f "$REPO_ROOT/er/wedding-planner.lun" ]; then
        docker cp "$REPO_ROOT/er/wedding-planner.lun" "$CONTAINER_NAME:/home/user/Desktop/Exercises/wedding-planner.lun" 2>/dev/null || true
        docker exec -u 0 "$CONTAINER_NAME" chown 1000:1000 /home/user/Desktop/Exercises/wedding-planner.lun 2>/dev/null || true
    fi
else
    echo "Container '$CONTAINER_NAME' non trovato."
    echo "Costruisci prima l'immagine db-main (da db-main-for-macOS) oppure esegui:"
    echo "  docker run -d --name $CONTAINER_NAME -p 3000:5901 -v \"$REPO_ROOT/er:/home/user/Desktop/Exercises\" db-main"
    read -r -p "Premi Invio per chiudere..."
    exit 1
fi

# 3. Avvia il server VNC e apre Condivisione Schermo su localhost:3000
echo "Connessione VNC su vnc://localhost:3000 ..."
sleep 2
open "vnc://localhost:3000"
