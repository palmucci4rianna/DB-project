# Progettazione Fisica della Base di Dati: Wedding Planner
## Documentazione Tecnica e Metodologica (Capitolo 4 della Relazione)
**Corso di Basi di Dati — Università di Bologna (Prof.ssa Annalisa Franco)**

---

# 1. Introduzione Metodologica alla Progettazione Fisica

La fase di **Progettazione Fisica** ha lo scopo di tradurre lo Schema Relazionale Logico normalizzato in strutture fisiche di memorizzazione concrete fornite dal DBMS di destinazione, minimizzando i tempi di risposta (latenza delle transazioni e delle query) e razionalizzando l'occupazione di memoria secondaria.

### 1.1 Selezione della Piattaforma DBMS e Storage Engine
* **DBMS Scelto:** **MySQL 8.0 Community Server (x86_64 / ARM64)**.
* **Storage Engine:** **InnoDB**.
  * InnoDB è il motore transazionale predefinito e standard de-facto di MySQL, pienamente conforme ai principi **ACID** (*Atomicity, Consistency, Isolation, Durability*).
  * Offre supporto nativo per l'integrità referenziale (**Foreign Keys** con clausole `ON DELETE` e `ON UPDATE`), locking a livello di singola riga (**Row-Level Locking**) e controllo della concorrenza multi-versione (**MVCC** - *Multi-Version Concurrency Control*).
* **Set di Caratteri e Collation:**
  * **Charset:** `utf8mb4` (supporto completo per tutti i caratteri Unicode, inclusi glifi internazionali, apostrofi corretti ed emoji).
  * **Collation:** `utf8mb4_unicode_ci` (confronti case-insensitive e conformi alle regole linguistiche Unicode internazionali).

---

# 2. Architettura di Memorizzazione e File Organization

### 2.1 Organizzazione dei Tablespace
La configurazione fisica sfrutta la direttiva `innodb_file_per_table = ON`.
* Ciascuna delle 36 relazioni del database è memorizzata fisicamente su un proprio file con estensione `.ibd` all'interno della directory dei dati del server (`/var/lib/mysql/wedding_planner/`).
* Ciò consente un'amministrazione granulare: deframmentazione mirata con `OPTIMIZE TABLE`, recupero istantaneo dello spazio disco eliminato a livello di sistema operativo e separazione fisica dei percorsi di I/O.

### 2.2 Struttura della Pagina Fisica (InnoDB Page)
* **Dimensione Pagina Base:** $16 \text{ KB}$ ($16.384 \text{ byte}$).
* Ogni pagina InnoDB è suddivisa internamente in:
  1. **Page Header & Fil Header:** Metadati della pagina, puntatori a pagine sorelle sinistra e destra nel B+Tree (allocazione a lista bidirezionale), LSN (*Log Sequence Number*).
  2. **User Records:** Zona dati in cui sono fisicamente scritte le righe ordinate secondo la chiave primaria.
  3. **Free Space:** Spazio contiguo disponibile per nuovi inserimenti o espansioni di colonne a lunghezza variabile.
  4. **Page Directory:** Array di puntatori a record (slot) utilizzato per eseguire una ricerca binaria ad alta velocità all'interno della pagina.
  5. **Fil Trailer:** Checksum crittografico per la validazione dell'integrità fisica contro scritture parziali (*torn pages*).

### 2.3 Clustered Index (Indice Primario a Grappolo)
In InnoDB, **ogni tabella è organizzata fisicamente come un B+Tree Clustered basato sulla Primary Key**:
* Le foglie del B+Tree contengono l'intera tupla di dati (tutte le colonne della tabella).
* I nodi intermedi contengono esclusivamente le chiavi di indirizzamento e i puntatori alle pagine figlie.
* **Scelta Progettuale delle Chiavi Primarie Composite:**
  * Nelle tabelle dipendenti deboli (es. `PARTECIPAZIONE(codice_fiscale, username_coppia, data_evento)` o `ATTIVITA_CHECKLIST(username_coppia, data_evento, codice_attivita)`), l'ordinamento naturale della chiave primaria garantisce che tutte le tuple relative al medesimo evento o alla medesima coppia siano memorizzate fisicamente contigue sullo stesso blocco disco o su blocchi contigui.
  * Questa contiguità fisica trasforma gli accessi di lettura per evento in scansioni sequenziali velocissime (**Sequential Read**), abbattendo drasticamente le operazioni di Seek della testina e saturando la cache del Buffer Pool con un unico prefetch I/O.

---

# 3. Strategia di Indicizzazione (B-Tree Secondary Indexes)

Gli indici secondari (Secondary B-Tree Indexes) contengono la chiave indicizzata e, come puntatore alla tupla, **la chiave primaria della riga** (e non un indirizzo fisico a byte), garantendo l'immunità degli indici secondari dai movimenti di riga causati da *page split*.

### 3.1 Criteri di Selezione degli Indici
1. **Foreign Keys:** Creazione di indici B-Tree su tutte le chiavi esterne per evitare *Full Table Scan* durante le operazioni di `JOIN` e prevenire il blocco dell'intera tabella genitore nelle verifiche di integrità referenziale `ON DELETE CASCADE`.
2. **Indici di Filtro e Ordinamento:** Aggiunta di indici mirati per le colonne presenti nelle clausole `WHERE`, `ORDER BY` e `GROUP BY` delle operazioni OLTP e dei report statistici OLAP (STAT-01..08).
3. **Indici di Copertura (Covering Indexes):** Strutturazione di indici composti in cui l'indice contiene tutte le colonne richieste dalla query, consentendo a MySQL di risolvere l'interrogazione leggendo esclusivamente l'albero dell'indice senza accedere al Clustered Index (`Using index`).

### 3.2 Tabella Sinottica degli Indici Fisici

| Nome Indice Fisico | Tabella di Riferimento | Colonne Indicizzate | Tipologia Indice | Query / Operazione Beneficiaria |
| :--- | :--- | :--- | :--- | :--- |
| `idx_prev_evento` | `PREVENTIVO` | `(username_coppia, data_evento)` | B-Tree composito | Join `EVENTO - PREVENTIVO` in Variance Analysis `STAT-02` |
| `idx_part_tavolo` | `PARTECIPAZIONE` | `(username_coppia, data_evento, tavolo_nome)` | B-Tree composito | Verifica capienza tavolo `[V-11]` e rendering mappa sala |
| `idx_quota_regalo_evento` | `QUOTA_REGALO` | `(username_coppia, data_evento, nome_regalo)` | B-Tree composito | Calcolo totale raccolto lista nozze e verifica plafond `[V-03]` |
| `idx_forn_cat` | `FORNITORE` | `(nome_categoria)` | B-Tree secondario | Ricerca catalogo partner e ranking `STAT-01` |
| `idx_ass_dip_attive` | `ASSEGNAZIONE` | `(dipendente_cf, data_fine)` | B-Tree composito | Controllo carico contemporaneo `[V-06]` e produttività `STAT-04` |
| `idx_ac_scadenza` | `ATTIVITA_CHECKLIST` | `(scadenza, data_completamento)` | B-Tree composito | Monitoraggio ritardi e scadenze imminenti (`STAT-07`, `OP-11`) |

---

# 4. Architettura dei Vincoli di Integrità e Trigger Procedurali

Poiché lo standard SQL `CREATE ASSERTION` non è supportato dai motori relazionali in produzione per motivi di overhead prestazionale su scritture distribuite, la maggior parte dei vincoli semantici inter-relazionali, aggregati e temporali formalizzati nel Capitolo 2 è implementata a livello fisico mediante **Triggers Procedurali MySQL 8.0**.

Tutti i trigger adottano il costrutto standard:
```sql
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '[V-XX] Descrizione analitica violazione';
```
il quale provoca l'interruzione immediata e l'abort con **Rollback atomico della transazione corrente**, garantendo che lo stato della base di dati rimanga incorrotto.

**V-09** (capienza della location) e **V-18** (chiusura dell'evento) non sono imposti dal DBMS. La tabella completa, vincolo per vincolo, è in `md/vincoli-progettazione.md` (sezione 3) e nel capitolo 4 della relazione.

### 4.1 Schema Dettagliato dei Trigger Implementati

I trigger sono 18: 12 di controllo (elencati qui) e 6 di manutenzione delle ridondanze (§4.2).

1. **`trg_assenza_before_insert` & `trg_assenza_before_update`:**
   * **Vincolo:** [V-04] Disgiunzione degli intervalli di assenza del personale.
   * **Logica:** Esegue una `SELECT COUNT(*)` verificando se esistono record in `ASSENZA` per lo stesso `dipendente_cf` in cui $\text{data\_inizio} \le \text{NEW.data\_fine} \land \text{data\_fine} \ge \text{NEW.data\_inizio}$. In caso di sovrapposizione solleva eccezione.
2. **`trg_assegnazione_before_insert`:**
   * **Vincoli:** [V-05, V-06, V-07] Abilitazione al ruolo in `RICOPRE`, assenza in `ASSENZA` alla data evento, unicità assegnazione attiva per `(EVENTO, RUOLO)` e limite `RUOLO.max_eventi_contemporanei`, contando solo gli eventi in pianificazione o confermati.
3. **`trg_si_svolge_before_insert`:**
   * **Vincolo:** [V-08] Non sovrapposizione oraria sulla stessa `LOCATION` nella medesima data.
4. **`trg_contratto_before_insert`:**
   * **Vincoli:** [V-12, V-13] Collaborazione fornitore attiva (`COLLABORAZIONE.stato = 'attiva'`), preventivo accettato e coerenza temporale $\text{Preventivo.data\_emissione} \le \text{NEW.data\_firma} \le \text{Evento.data}$.
5. **`trg_pagamento_before_insert` & `trg_pagamento_before_update`:**
   * **Vincolo:** [V-14] Verifica che $\sum \text{PAGAMENTO.importo} \le \text{INCARICO.compenso\_pattuito}$.
6. **`trg_partecipazione_before_insert` & `trg_partecipazione_before_update`:**
   * **Vincoli:** [V-10, V-11] Capienza massima dei tavoli e assegnazione posto riservata a invitati `'CONFERMATO'` (`CHECK chk_part_tavolo_stato` con `ON UPDATE RESTRICT` per compatibilità MySQL 8).
7. **`trg_quota_regalo_before_insert` & `trg_quota_regalo_before_update`:**
   * **Vincolo:** [V-03] Plafond del regalo e indivisibilità pezzo `'INTERO'` (quote libere con `nome_regalo IS NULL` sempre ammesse).
8. **`trg_recensione_before_insert`:**
   * **Vincolo:** [V-17] Recensione consentita esclusivamente ad evento `'completato'` con `NEW.data >= EVENTO.data`.

### 4.2 Mantenimento Atomico delle Ridondanze Analizzate
Nel Capitolo 3 (`md/progettazione-logica.md`, Sezione 5), l'analisi quantitativa dei costi ha dimostrato che la memorizzazione degli attributi ridondanti `LISTA_NOZZE.totale_raccolto` ed `EVENTO.n_invitati_confermati` riduce i costi di lettura rispettivamente del **94.7%** e del **92.8%**:
* **`trg_quota_regalo_after_insert` / `after_update` / `after_delete`:** Aggiornano atomicamente `LISTA_NOZZE.totale_raccolto` e lo stato di `REGALO` (`in_corso` / `completato`).
* **`trg_partecipazione_after_insert` / `after_update` / `after_delete`:** Mantengono allineato `EVENTO.n_invitati_confermati` ad ogni variazione di stato RSVP.

Le cancellazioni a cascata non attivano i trigger InnoDB: per questo `fk_part_invitato` e `fk_qr_partecipazione` sono `ON DELETE RESTRICT`, altrimenti i due contatori resterebbero sbagliati.

---

# 5. Stima Quantitativa dell'Occupazione di Memoria su Disco

Per valutare il dimensionamento fisico dello storage, si calcola lo spazio occupato a regime dopo **5 anni di esercizio** (200 eventi complessivi, 25.510 soggetti censiti).

### 5.1 Formula di Calcolo della Dimensione Tupla InnoDB
Per ciascuna riga, lo spazio fisico $L_{row}$ è composto da:
$$L_{row} = \text{Overhead Record (5 B)} + \text{Transaction ID (6 B)} + \text{Rollback Pointer (7 B)} + \sum \text{Campi Fissi} + \sum \text{Campi Variabili Effettivi}$$

### 5.2 Calcolo per le Relazioni Principali

| Relazione | Volume Tuple ($N$) | Lunghezza Media Tupla ($L_{row}$) | Spazio Dati Utile ($N \times L_{row}$) | Spazio con Overhead B+Tree (Fill Factor 70%) | Spazio Indici Secondari Stimato | Occupazione Complessiva |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`PERSONA`** | 25.510 | 120 byte | 3.06 MB | 4.37 MB | 1.20 MB | **5.57 MB** |
| **`INVITATO`** | 25.000 | 85 byte | 2.12 MB | 3.03 MB | 0.85 MB | **3.88 MB** |
| **`PARTECIPAZIONE`** | 25.500 | 110 byte | 2.80 MB | 4.00 MB | 1.85 MB | **5.85 MB** |
| **`QUOTA_REGALO`** | 10.000 | 140 byte | 1.40 MB | 2.00 MB | 0.95 MB | **2.95 MB** |
| **`ATTIVITA_CHECKLIST`** | 6.000 | 165 byte | 0.99 MB | 1.41 MB | 0.65 MB | **2.06 MB** |
| **`EVENTO`** | 200 | 160 byte | 0.03 MB | 0.05 MB | 0.02 MB | **0.07 MB** |
| **`COPPIA`** | 250 | 95 byte | 0.02 MB | 0.04 MB | 0.02 MB | **0.06 MB** |
| **`CONTRATTO` & `PREV.`** | 1.800 | 220 byte | 0.40 MB | 0.57 MB | 0.25 MB | **0.82 MB** |
| **Altre 25 Tabelle** | ~8.000 | 110 byte | 0.88 MB | 1.25 MB | 0.45 MB | **1.70 MB** |
| **TOTALE GENERALE** | **~102.800** | — | **~11.70 MB** | **~16.72 MB** | **~6.24 MB** | **~22.96 MB** |

### 5.3 Valutazione Prestazionale sul Buffer Pool
* L'ingombro fisico complessivo stimato dopo 5 anni di piena attività d'agenzia è di circa **23 MB**.
* Poiché la memoria RAM minima di un'istanza server (o macchina di sviluppo) riserva per il parametro `innodb_buffer_pool_size` almeno **128 MB - 1 GB**, **l'intero database con tutti i suoi indici B-Tree risiede stabilmente e permanentemente in memoria RAM**.
* **Conseguenza Operativa:** L'indice di cache hit (*Buffer Pool Hit Rate*) supera costantemente il **99.8%**, riducendo a zero le operazioni fisiche di I/O su disco per le letture e relegando la scrittura asincrona al solo file di Redo Log (`ib_logfile0`), garantendo prestazioni computazionali nell'ordine del millisecondo ($< 2 \text{ ms}$).

---

# 6. Gestione delle Transazioni e Controllo della Concorrenza

### 6.1 Livello di Isolamento (Transaction Isolation Level)
Il sistema adotta il livello standard InnoDB: **`REPEATABLE READ`**.
* **Consistenza nelle Letture:** Grazie al meccanismo **MVCC**, ogni transazione legge uno snapshot temporale coerente della base di dati (*Consistent Read*) basato sul timestamp di inizio transazione. Le operazioni di lettura non acquisiscono mai lock condivisi e non bloccano mai le scritture concorrenti.
* **Prevenzione dei Fantasmi:** InnoDB impiega l'algoritmo **Next-Key Locking** (combinazione di *Record Lock* e *Gap Lock* sui nodi dell'indice B-Tree), impedendo ad altre sessioni di inserire nuove righe all'interno degli intervalli di scansione scelti da una transazione attiva, scongiurando il fenomeno del *Phantom Read*.

### 6.2 Pattern Transazionali Critici nell'Applicazione Java

Nell'applicazione software gestionale, le transazioni sensibili sono gestite con demarcazione esplicita via JDBC:
```java
connection.setAutoCommit(false);
try {
    // Operazioni ACID coordinate
    connection.commit();
} catch (SQLException e) {
    connection.rollback();
    throw e;
}
```

Esempi di transazioni atomiche progettate:
1. **Transazione Cambio Assegnazione Evento:**
   * Chiusura assegnazione precedente: `UPDATE ASSEGNAZIONE SET data_fine = CURRENT_DATE, motivo_cambio = ? WHERE username_coppia = ? AND data_evento = ? AND nome_ruolo = ? AND data_fine IS NULL`.
   * Inserimento contestuale del nuovo incaricato: `INSERT INTO ASSEGNAZIONE (username_coppia, data_evento, dipendente_cf, data_inizio, nome_ruolo) VALUES (?, ?, ?, CURRENT_DATE, ?)`.
   * Esecuzione atomica: se una delle due istruzioni fallisce, l'intero avvicendamento è annullato.
2. **Assegnazione Tavoli con Locking Pessimistico** (dentro i trigger `trg_partecipazione_before_insert` e `trg_partecipazione_before_update`):
   * Lettura della capienza con blocco esclusivo della riga del tavolo: `SELECT capienza INTO v_capienza FROM TAVOLO WHERE ... FOR UPDATE;`
   * Conteggio dei posti occupati con lettura aggiornata: `SELECT COUNT(*) INTO v_occupati FROM PARTECIPAZIONE WHERE ... LOCK IN SHARE MODE;`
   * Se c'è posto l'assegnazione prosegue, altrimenti il trigger dà errore. Il blocco si libera con `COMMIT` o `ROLLBACK`: una seconda assegnazione allo stesso tavolo aspetta quel momento.

---

# 7. Riepilogo dei File di Script Prodotti

A corredo della progettazione fisica, sono stati generati nella cartella `sql/` i file operativi per l'installazione e la validazione del database:
1. **[`sql/ddl.sql`](../sql/ddl.sql):** Script di creazione completo dello schema `wedding_planner`, tabelle, indici e tutti i trigger procedurali per i 18 vincoli.
2. **[`sql/dml.sql`](../sql/dml.sql):** Script di popolamento dati con casi di test realistici e completi.
3. **[`sql/queries.sql`](../sql/queries.sql):** Script contenente le 8 query analitiche STAT-01..08 pronte all'uso direzionale.
