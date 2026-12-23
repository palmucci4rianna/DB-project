# Riepilogo dei Fix Applicati (Ramo `fixes` → `wip/db`)

## 1. Database (`sql/ddl.sql`, `sql/dml.sql`, `sql/queries.sql`)
- **Integrità cancellazioni (`ON DELETE RESTRICT`)**: `fk_part_invitato` e `fk_qr_partecipazione` passano da `CASCADE` a `RESTRICT` perché in InnoDB le cancellazioni a cascata non attivano i trigger di aggiornamento di `LISTA_NOZZE.totale_raccolto` e `EVENTO.n_invitati_confermati`.
- **Vincolo `V-06`**: il trigger conta solo assegnazioni su eventi aperti (`stato IN ('in_pianificazione', 'confermato')`).
- **Vincoli `V-03` e `V-14` in modifica**: aggiunti `trg_quota_regalo_before_update` e `trg_pagamento_before_update`.
- **Concorrenza su `V-11`**: aggiunti `SELECT ... FOR UPDATE` su `TAVOLO` e `LOCK IN SHARE MODE` su `PARTECIPAZIONE` (compatibile sia con MySQL 8 sia con MariaDB).
- **Coerenza `RECENSIONE.stagione`**: aggiunto `CHECK` su `MONTH(data_evento)` (Primavera 3–5, Estate 6–8, Autunno 9–11, Inverno 12,1,2) e `fk_rec_evento` con `ON UPDATE RESTRICT` (errore 3823).
- **Chiave primaria `LOCATION` `(nome, indirizzo)`**: aggiornate `LOCATION`, `SI_SVOLGE` (`indirizzo_location`), trigger `V-08`, `dml.sql`, `STAT-02`, `STAT-06` e `OP-02`.
- **`SEL-01` e `STAT-04`**: `SEL-01` filtra `a.nome_ruolo = 'Lead Planner'` nell'`ON` del `LEFT JOIN`; `STAT-04` usa `COUNT(DISTINCT CASE ...)` per non contare due volte eventi con più ruoli dello stesso dipendente.

## 2. Applicazione Java (`app/`)
- **`OP-01` (`OperazioniDAO.java`)**: usa `INSERT ... ON DUPLICATE KEY UPDATE nome = nome` su `PERSONA`, così un coniuge già censito (es. come invitato) non blocca la registrazione della coppia.
- **Query personalizzate `CUST-XX` (`CustomQueryDAO.java`, `MainWindow.java`)**: dalla Console SQL (Scheda 6, solo Amministratore) è possibile salvare query `SELECT` in `sql/custom-queries.properties` con titolo e descrizione e rieseguirle dalla Scheda 1 (`Query & Operazioni`).
- **Credenziali (`DAOUtils.java`)**: rimossa la password personale; supporta `WEDDING_DB_USER` / `WEDDING_DB_PASSWORD` o fallback `root`/`""` e `root`/`root`.
- **Scheda 8 (`DesignPreviewPanel.java`)**: allineate tabelle di vincoli e ridondanze alla relazione, aggiunta vista schema E/R completo, colonne ridimensionate.
- **Test (`WeddingPlannerTest.java`)**: 23 verifiche JUnit 5 automatiche (connessione, `STAT-01..08`, `SEL-01..06`, DAO, `OP-01..13`, `LoginDialog`, `CustomQueryDAO`).

## 3. Schema E/R e Relazione (`er/`, `relazione/`)
- **`er/wedding-planner.lun`**: aggiunti `username` su `COPPIA`, corretto id `QUOTA_REGALO`, impostato `COPPIA organizza EVENTO` a `(0,N)`, esportate nuove viste `er-completo.png` e `er_area1..6.png`. *(Da aggiornare in DB-MAIN l'id di `LOCATION` a `(nome, indirizzo)` con relativa riesportazione delle 2 immagini).*
- **Relazione LaTeX (`main.pdf`)**:
  - Cap. 1: aggiunte risposte 9 e 10 nell'intervista + ambiguità.
  - Cap. 2: aggiunti schema scheletro e 2 raffinamenti in TikZ; `er-completo.png` impostato su pagina orizzontale (`landscape`) a pag. 16.
  - Cap. 3: allineate `STAT-01..08` a `sql/queries.sql`, frequenze coerenti coi volumi, costi completi `OP-08` (17) e `OP-10` (15), nota su attributi derivabili (`CONTRATTO.saldo`, `REGALO.stato`, `RECENSIONE.stagione`), chiave `LOCATION(nome, indirizzo)`.
  - Cap. 4: aggiunta Tabella 4.1 (controllo dei 18 vincoli e limiti dichiarati).
  - Cap. 5–6: allineati alle 8 schede, `SEL-01..06`, `CUST-XX`, nuovi screenshot `app_login.png` e `app_v8_*.png`, rimozione `Considerazioni Prestazionali`.
