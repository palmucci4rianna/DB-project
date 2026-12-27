# Wedding Planner Studio — Progetto Basi di Dati (UniBo)

Progetto d'esame per il corso di **Basi di Dati** (Alma Mater Studiorum — Università di Bologna, Prof.ssa Annalisa Franco).  
Sistema informativo relazionale (MySQL 8.0) e applicazione desktop Java per la gestione completa di un'agenzia di Wedding Planning: coppie, staff, fornitori, preventivi/contratti, checklist, timeline, invitati, tavoli e lista nozze.

### Candidati
- **Arianna Palmucci** (`0001160730`) — `arianna.palmucci@studio.unibo.it`
- **Daniele Zappalà** (`0001177660`) — `daniele.zappala3@studio.unibo.it`
- **Favour Osaretin Emuwahen** (`0001177425`) — `favour.emuwahen@studio.unibo.it`

---

## Avvio

Servono **Java 21** e **MySQL 8** attivo su `localhost:3306`.

### 1. Caricare il database (solo la prima volta)

Dalla cartella del progetto:

```bash
mysql -u root -p < sql/ddl.sql
mysql -u root -p wedding_planner < sql/dml.sql
```

`ddl.sql` cancella e ricrea il database `wedding_planner`, quindi va rilanciato anche quando lo schema cambia.
In alternativa si possono aprire ed eseguire i due file, nello stesso ordine, da MySQL Workbench.

**Con Docker (Linux e macOS):** `./avvia.sh` fa tutto da solo, cioè crea il database, lo popola e avvia l'app. `./avvia.sh --reset` ricarica schema e dati da zero.

### 2. Avviare l'applicazione

- **macOS:** [Scarica / Apri `Avvia-WeddingPlanner.command`](Avvia-WeddingPlanner.command) *(oppure `./gradlew run`)*
- **Windows:** [Scarica / Apri `Avvia-WeddingPlanner.bat`](Avvia-WeddingPlanner.bat) *(oppure `gradlew.bat run`)*

L'app si collega con l'utente `root`, senza password o con password `root`. Se il proprio MySQL usa altre credenziali, impostarle prima dell'avvio:

```bash
export WEDDING_DB_USER=nome_utente        # Windows: set WEDDING_DB_USER=nome_utente
export WEDDING_DB_PASSWORD=password       # Windows: set WEDDING_DB_PASSWORD=password
```

### 3. Test

`./gradlew test` esegue i test JUnit (il database deve essere attivo e caricato).

---

## Documentazione e Relazione

- **Relazione LaTeX Completa:** [`relazione/main.tex`](relazione/main.tex)
  - [Capitolo 1 — Analisi dei Requisiti](relazione/capitolo1_requisiti.tex)
  - [Capitolo 2 — Progettazione Concettuale](relazione/capitolo2_concettuale.tex)
  - [Capitolo 3 — Progettazione Logica](relazione/capitolo3_logico.tex)
  - [Capitolo 4 — Progettazione Fisica](relazione/capitolo4_fisico.tex)
  - [Capitolo 5 — Applicazione Software](relazione/capitolo5_applicazione.tex)
  - [Capitolo 6 — Conclusioni](relazione/capitolo6_conclusioni.tex)
- **Documenti Tecnici Markdown:**
  - [Progettazione Concettuale e Analisi Requisiti](docs/md/progettazione-concettuale.md) *(bozza di lavoro: la versione definitiva è nei capitoli 1 e 2)*
  - [Progettazione Logica (Volumi, Accessi, Ridondanze, SQL)](docs/md/progettazione-logica.md)
  - [Progettazione Fisica](docs/md/progettazione-fisica.md)
  - [Vincoli di Integrità e Regole Aziendali](docs/md/vincoli-progettazione.md)
- **Schema E/R (DB-Main):** [`er/wedding-planner.lun`](er/wedding-planner.lun), [immagine completa](relazione/img/er-completo.png)
