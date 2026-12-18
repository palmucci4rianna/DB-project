# Wedding Planner Studio — Progetto Basi di Dati (UniBo)

Sistema informativo gestionale per agenzia di Wedding Planning (**Corso di Basi di Dati — Università di Bologna**, Prof. D. Maio & Prof.ssa A. Franco).

---

## Avvio Rapido Applicazione Desktop (Java 21 + MySQL 8)

- **macOS:** doppio click su `Avvia-WeddingPlanner.command` (oppure `./gradlew run` da terminale)
- **Windows:** doppio click su `Avvia-WeddingPlanner.bat` (oppure `gradlew.bat run`)

Assicurarsi che MySQL 8.0 sia attivo su `localhost:3306` con lo schema `wedding_planner` caricato da `sql/ddl.sql` e `sql/dml.sql`.

---

## Avvio DB-MAIN su macOS (`scripts/DB-Main.command`)

Su macOS Apple Silicon / recenti versioni di macOS, DB-MAIN viene eseguito tramite container Docker (`db-main`) con interfaccia grafica esposta via VNC su porta `3000` (`5901` interna).

### Come funziona `scripts/DB-Main.command`
1. Verifica che **Docker Desktop** sia avviato (in caso contrario lo lancia e attende che il demone sia pronto).
2. Avvia il container `DB-main` e sincronizza automaticamente `er/wedding-planner.lun` dentro `/home/user/Desktop/Exercises/wedding-planner.lun` (volume interno a Docker, evitando i blocchi di permessi TCC di macOS sulla cartella `Desktop`).
3. Apre **Condivisione Schermo** di macOS all'indirizzo `vnc://localhost:3000`.

### Uso futuro con Automator (App macOS nativa)
Per trasformare lo script in una vera applicazione `.app` con icona nel Dock/Applicazioni:
1. Apri **Automator** su macOS → **Nuovo Documento** → scegli **Applicazione**.
2. Aggiungi l'azione **Esegui script shell** (`Run Shell Script`).
3. Inserisci:
   ```bash
   "/percorso/al/repo/DB-project/scripts/DB-Main.command"
   ```
4. Salva come `DB-MAIN.app` in `/Applications` (opzionale: assegna un'icona personalizzata tramite *Ottieni informazioni*).
