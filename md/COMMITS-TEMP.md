# Riepilogo Temporaneo Modifiche per Commit (da eliminare prima della consegna)

Elenco delle modifiche effettuate su `wip/db` dopo il merge di `fixes` (`449d90a`):

1. **`102e7f2`** — `er-completo.png` su pagina orizzontale (`landscape`)
   - `relazione/main.tex`: aggiunto `\usepackage{pdflscape}`.
   - `relazione/capitolo2_concettuale.tex`: avvolta `fig:er_completo` in `\begin{landscape}...\end{landscape}`.
   - `relazione/main.pdf`: ricompilato.

2. **`6ecdef1`** — `CHECK` su `RECENSIONE.stagione` + compatibilità MariaDB/MySQL
   - `sql/ddl.sql`: aggiunto `chk_rec_stagione_coerente` su `MONTH(data_evento)`, impostata `fk_rec_evento` a `ON UPDATE RESTRICT` (errore 3823), sostituito `FOR SHARE` con `LOCK IN SHARE MODE` nei trigger `V-11`.

3. **`4d2898f`** — Chiave primaria `LOCATION (nome, indirizzo)`
   - `sql/ddl.sql`: `LOCATION` PK `(nome, indirizzo)`, `SI_SVOLGE` con `indirizzo_location` in PK e FK, trigger `V-08` aggiornato.
   - `sql/dml.sql`: aggiunti indirizzi negli `INSERT INTO SI_SVOLGE`.
   - `sql/queries.sql`: aggiornate `STAT-02`, `STAT-06` e commento `OP-02`.
   - `app/src/main/java/db_lab/dao/StatisticheDAO.java`: aggiornate `STAT-02` e `STAT-06`.
   - `app/src/main/java/db_lab/dao/OperazioniDAO.java`: aggiunto parametro `indirizzo_location` in `OP-02`.
   - `relazione/capitolo2_concettuale.tex` e `relazione/capitolo3_logico.tex`: aggiornati dizionario, schema relazionale finale (`3.6`), `STAT-02`, `STAT-06`, `OP-02`.

4. **`da03eb9`** — Salvataggio query personalizzate `CUST-XX`
   - `app/src/main/java/db_lab/dao/CustomQueryDAO.java`: nuovo DAO per salvare/leggere/eseguire query `SELECT` in `sql/custom-queries.properties`.
   - `app/src/main/java/db_lab/ui/MainWindow.java`: pulsante `💾 Salva in Query & Operazioni (CUST-XX)` in Scheda 6 e caricamento/esecuzione `CUST-*` in Scheda 1.
   - `app/src/test/java/db_lab/WeddingPlannerTest.java`: aggiunto test `testCustomQueryPersistence` (23 verifiche totali).

5. **`01415b3`** — Allineamento capitoli 3–6 e ricompilazione PDF
   - `relazione/capitolo3_logico.tex`: nota su `CONTRATTO.saldo`, `REGALO.stato`, `RECENSIONE.stagione`.
   - `relazione/capitolo4_fisico.tex`: nota su `chk_rec_stagione_coerente` e `ON UPDATE RESTRICT`.
   - `relazione/capitolo5_applicazione.tex`: documentato `CustomQueryDAO` e `CUST-XX` in Scheda 1 e Scheda 6.
   - `relazione/capitolo6_conclusioni.tex`: aggiornato conteggio test a 23.
   - `relazione/main.pdf`: ricompilato.

6. **`e3203bf`** — Documentazione orale in `md/`
   - `md/fixed.md`: sintesi tecnica di tutti i fix applicati.
   - `md/spiegazione.md`: guida di studio per l'orale (inclusa nota su `LOCATION.prezzo_affitto` senza storico).
   - `md/progettazione-concettuale.md`: aggiornata nota di allineamento e rimosso `Prof. D. Maio`.

7. **Commit successivi (`docs(...)`)**:
   - `relazione/capitolo2_concettuale.tex` + `relazione/main.pdf`: margini `0.5cm` su tutti i lati per `er-completo.png` in orizzontale (`\newgeometry{margin=0.5cm}`).
   - `md/COMMITS-TEMP.md`: creazione di questo riepilogo temporaneo.
