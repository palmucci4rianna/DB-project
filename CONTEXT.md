# CONTEXT — Progetto Basi di Dati: Wedding Planner

Contesto per il progetto d'esame di Basi di Dati (UniBo). Riassume i file in
[proposta/](proposta/), i vincoli del corso, cosa fanno bene/male le relazioni di esempio,
**tutto il lavoro fatto da Ari (Arianna Palmucci) fino al 18/12/2026 sera (commit `b1c8554`)** e i problemi ancora aperti.

Il §4 è scritto per chi conosce poco le basi di dati: spiega i concetti usati nel progetto.

---

## 0. Situazione in breve (al 18/12/2026)

- **Quasi tutto il progetto l'ha scritto Ari** (la grande maggioranza dei commit su `md/`, `relazione/`, `sql/`, `app/`, `er/`).
  Daniele ha aggiunto questo file, la prima bozza ER generata e l'avvio con Docker.
- **Rami (riorganizzati da Ari la sera del 18/12):** `wip/domain` è stato cancellato su GitHub. Il ramo più aggiornato
  ora è **`wip/db`** (ultimo commit `b1c8554`, 18/12 19:42: DDL, dati e query riscritti sullo schema di dicembre),
  che contiene tutto `check/domain` (= `check/prog-logica`, `990696c`). Entrambi già uniti in `wip/avvio-docker`.
  `main` ha solo README e launcher (`876af81`), anche questo unito. Gli altri: `check/prog-concettuale` (fermo a `1110b82`, già incluso),
  `check/java-app` (vecchio, aprile), `dbmain-setup-mac` (launcher di DB-Main per macOS, **non** unito: va in conflitto su `README.md`).
  Il ramo locale `wip/domain` è rimasto a novembre (`e943f75`): non usarlo.
  Il ramo `fix/ddl-mysql8` di Daniele è stato cancellato: Ari aveva già risolto l'errore 3823 nel nuovo DDL (vedi §9).
- Ci sono tutte le parti richieste dal corso: requisiti, ER, logico, fisico, app, relazione LaTeX.
- **Schema: quasi tutto allineato a dicembre** (34 entità ER → 36 tabelle) dopo il commit `b1c8554` di Ari:
  ER, capitoli 2-3-4, `md/` logico e fisico, **DDL, dati di esempio e query**.
  **Restano allo schema di novembre: l'app Java e i capitoli 5-6** (più qualche documento, vedi §1).
  Conseguenza: **l'app non funziona più col database attuale** (12 test su 13 falliscono, vedi §5).
- Verifiche fatte il 18/12 sera (MySQL 8 in Docker, DDL di `b1c8554`): DDL e dati si caricano senza errori, le 8 STAT girano,
  le ridondanze sono coerenti con i dati, la relazione compila. Problemi aperti principali (§5): **app da riscrivere** sul nuovo schema,
  **schema ER completo mancante** nel capitolo 2 (c'è un segnaposto), **manca un trigger** per `totale_raccolto`, **STAT-08 può contare doppio**.

---

## 1. Stato del repo

Legenda colonna *Schema*: **dic** = allineato allo schema finale di dicembre; **nov** = schema di novembre; **misto** = un po' e un po'.

| Cosa | Dove | Schema | Note |
|---|---|---|---|
| Proposta inviata (breve) | `proposta/proposta.docx`, `proposta/db-prop forum.docx` | — | Stesso testo; la seconda è la versione per il forum |
| Bozza dettagliata | `proposta/db-wedding-planner dic26.docx` | — | Specifiche estese. Una versione leggermente diversa è nella root (`db-wedding-planner dic26.docx`) |
| Diagramma ER (vecchio) | `proposta/diagram/wedding-planner.md` + `.png` | — | Mermaid con chiavi surrogate `int id`, prima della bozza |
| Linee guida del corso | `proposta/linea.guida.pdf` | — | Vedi §2 |
| Relazioni di esempio | `proposta/Gruppo{1453,1456,1701}_Relazione.pdf` | — | Vedi §3 |
| Esempio proposta | `proposta/utilities/virtuale/esempio proposta da virtuale.docx` | — | Sito piante grasse (gruppo da 2) |
| **Schema ER (DB-Main)** | `er/wedding-planner.lun` | **dic** | 34 entità, 45 associazioni, rifinito a mano da Ari. Si modifica solo in DB-Main |
| Immagini ER per aree | `relazione/img/er_area{1..6}_*.png` | dic | 6 ritagli dello schema DB-Main. **Manca** `er-completo.png` (vista intera): al suo posto il PDF mostra un riquadro "Inserire qui…" |
| Requisiti + concettuale (md) | `md/progettazione-concettuale.md` | **misto** | Introduzione e vincoli = dic; dizionario entità §2.3, §2.5 e tabella associazioni §2.6 = nov |
| Logico (md) | `md/progettazione-logica.md` | dic | Volumi, operazioni, accessi, ridondanze, 36 tabelle, 8 STAT + 13 OP in SQL |
| Vincoli (md) | `md/vincoli-progettazione.md` | nov | 18 vincoli V-01..V-18 con numerazione **diversa** da quella del capitolo 2 |
| Fisico (md) | `md/progettazione-fisica.md` | dic | Indici, trigger, stima spazio su disco, transazioni |
| Diagramma Mermaid | `md/wedding-planner.md` | nov | 33 entità |
| Schema per DB-Main | `schema.sql` (root) | nov | SQL standard per importarlo in DB-Main; non compatibile con `dml.sql` |
| **DDL MySQL** | `sql/ddl.sql` | **dic** | 36 tabelle, 6 indici, 15 trigger. Riscritto da Ari il 18/12 sera (`b1c8554`). È quello che gira davvero |
| Dati di esempio | `sql/dml.sql` | dic | 4 coppie/eventi, ~190 righe |
| Query | `sql/queries.sql` | dic | STAT-01..08 eseguibili + le 13 OP come commenti (prepared statement) |
| App Java (Swing) | `app/` | **nov** | 6 schede, DAO, test JUnit. **Non funziona col DDL attuale.** Vedi §4.9 |
| Relazione LaTeX | `relazione/` | **misto** | Cap. 2-3-4 = dic; cap. 1 = nomi di nov nella tabella ambiguità; cap. 5-6 = nov. Vedi §4.10 |
| PDF della relazione | `relazione/main.pdf` | — | Compilato da Ari il 18/12 18:47 e committato (3 MB). Non si aggiorna da solo: va ricompilato e ricommittato a ogni modifica dei `.tex` |
| README | `README.md` (root) | — | Scritto da Ari: componenti del gruppo, launcher, link a capitoli e `.md` (link tutti validi). Non parla di Docker |
| Avvio con doppio click | `Avvia-WeddingPlanner.command` (macOS), `.bat` (Windows) | — | Lanciano solo `./gradlew run`: MySQL deve essere già acceso |
| Avvio con Docker | `avvia.sh` | — | Vedi §9 |
| Link Drive | `utils.md` | — | Cartella Google Drive del gruppo |
| Zip duplicato | `gradle/progetto-db.zip` | — | Non tracciato: copia identica di 5 file di `proposta/`. Non committare |

---

## 2. Requisiti del corso (linee guida)

- Gruppo da 1 a 3 persone; **la complessità deve essere proporzionata al numero di componenti**.
- La proposta va registrata nell'archivio elaborati. Se il tutor non risponde entro 1 settimana, è approvata.
- La consegna dell'elaborato serve per accedere allo scritto; consegnato una volta, vale per sempre.
- Qualsiasi DBMS **relazionale**, con un'**interfaccia utente adeguata** (anche web).
- **Deve funzionare sui PC del laboratorio**, altrimenti bisogna portare il proprio portatile.

### Struttura obbligatoria della relazione
1. **Analisi dei requisiti**
   - Intervista (testo "grezzo" del committente)
   - Rilevamento delle ambiguità e correzioni proposte (tabella *Riga / Termine / Nuovo termine*)
   - Specifiche in linguaggio naturale ed estrazione dei concetti principali
2. **Progettazione concettuale**
   - Schema scheletro → raffinamenti proposti → schema concettuale finale
3. **Progettazione logica**
   - Stima del volume dei dati
   - Operazioni principali e loro frequenza
   - Schemi di navigazione e tabelle degli accessi
   - Raffinamento dello schema (eliminazione di identificatori esterni, attributi composti, gerarchie; scelta delle chiavi)
   - Analisi delle ridondanze
   - Traduzione di entità e associazioni in relazioni
   - Schema relazionale finale
   - Traduzione delle operazioni in query SQL
4. **Progettazione dell'applicazione**
   - Architettura + **screenshot obbligatori** dell'interfaccia

### Formato della proposta (dall'esempio di Virtuale)
Descrizione generale ma completa del dominio, poi l'elenco sintetico delle operazioni,
di tipo e complessità diversi: inserimenti/eliminazioni, visualizzazioni semplici e
statistiche complesse. L'esempio (gruppo da 2) ha circa **4 operazioni utente + 3
statistiche + 6 di amministrazione**.

---

## 3. Cosa insegnano le relazioni di esempio

| | 1456 – Terreno agricolo | 1453 – MMORPG "Blades & Magic" | 1701 – Palestra |
|---|---|---|---|
| Gruppo | 1 persona | 3 persone | 1 persona |
| Pagine | 35 | 49 | 31 |
| Tabelle | ~17 | ~35 | ~19 |
| Stack | Java + JDBC + **SQL Server** | Java **Swing** + **UCanAccess** (MS Access) | Java **JavaFX** (FXML) + **Hibernate** + **MySQL** |
| Notazione ER | DB-Main (cardinalità `0-N`, `1-1`, `id:`) | ER classico, diviso per "ambiti" | ER classico, diviso per aree |

### Pattern ricorrenti (da copiare)
- **Analisi per viste/utenti** (1456): requisiti separati per Operai/Venditori/Amministratore,
  con operazioni codificate (`O1…`, `V1…`, `A1…`). Per noi: Planner, Amministratore, ed eventualmente Coppia.
- **Tabelle ambiguità** con numero di riga del testo → termine → termine normalizzato.
- **Glossario** dei termini (1453, 1701).
- **Schema diviso per aree** (1453: Account-Character, Item, World, NPC, Game), poi lo schema generale.
- **Vincoli inespressi dichiarati esplicitamente** (1701: "rimane il vincolo inespresso che…"). Da fare sempre.
- **Reificazione per gli storici** (1701: l'acquisto dell'abbonamento diventa un'entità, così un cliente
  può comprare lo stesso tipo più volte). Uguale alla nostra `ASSEGNAZIONE_DIPENDENTE` e `COLLABORAZIONE`.
- **Tavola dei volumi**: `Concetto | Tipo (E/R) | Volume`, con valori coerenti tra loro.
- **Tavola delle operazioni**: `Op | Tipo (I=interattiva, B=batch) | Frequenza`.
- **Tavola degli accessi**: `Concetto | Costrutto | Accessi | Tipo (L/S)`. **Le scritture pesano il doppio**
  (convenzione usata da tutti). Costo totale = frequenza × accessi.
- **Analisi delle ridondanze con calcolo dei costi** con e senza ridondanza, poi la scelta motivata
  (1456: flag `Bio`, mantenuto `Scorte`; 1701: associazione `PossedimentoAttuale`).
- **Eliminazione delle gerarchie motivata** caso per caso (collasso verso l'alto se gli accessi sono
  contestuali, verso il basso se i figli hanno associazioni diverse).
- **Chiave surrogata** quando la chiave composta è troppo lunga e viene importata altrove (1456: `IdDettaglioLavoro`).
- **Notazione relazionale**: `TABELLA(attr, …, attrOpzionale*)` + righe `FK: x REFERENCES Y`, `AK:` per le chiavi alternative.
- **SQL**: `CREATE TABLE` con `CHECK` (domini enumerati, valori ≥ 0), query parametriche con `?`.
- **App**: login semplificato (inserire l'id del dipendente; password solo per l'admin), una schermata per ruolo,
  una classe model + una classe DAO per tabella (1456), oppure un controller per ogni FXML (1701).

### Punti deboli da evitare
- 1453 **salta l'analisi delle ridondanze** ("poco senso") → è una sezione obbligatoria, va fatta.
- 1456 genera gli id con `MAX(id)+1` → usare `AUTO_INCREMENT`/`IDENTITY`.
- 1453 lascia vari vincoli "al gioco" → per noi meglio `CHECK`/trigger o controlli nell'app, documentati.

---

## 4. Il lavoro di Ari, spiegato

### 4.1 Cronologia

| Data | Chi | Cosa |
|---|---|---|
| 25/04 – 05/06/2026 | Ari | Struttura Gradle, cartelle `src/`, `utils.md` |
| 25/10 – 06/11 | Ari | Primi file di dominio, `schema.sql` per DB-Main |
| 07/11 | Daniele | Questo `CONTEXT.md`, prima bozza ER generata in automatico (`.lun`) |
| 07/11 | Ari | ER aggiornato, `md/vincoli-progettazione.md` (18 vincoli) |
| 07–08/11 | Ari | Concettuale e logico completi; **fisico**: `sql/ddl.sql` con trigger, `sql/dml.sql`, `sql/queries.sql`; **app Swing** con DAO e test; **relazione LaTeX** completa (6 capitoli) |
| 09/11 | Daniele | Avvio con Docker, DDL reso compatibile con MySQL 8 |
| 18/12 | Ari | **ER finale in DB-Main** (34 entità, 45 associazioni); capitoli 2 e 3 e i due `.md` riallineati; immagini per aree; poi tabelle degli accessi, schemi di navigazione e SQL delle 13 operazioni nel capitolo 3; launcher `.command`/`.bat` |
| 18/12 19:42 | Ari | Ramo `wip/db` (`b1c8554`): **DDL (36 tabelle), dati, query, capitolo 4 e `md/progettazione-fisica.md` riscritti sullo schema di dicembre**, con il fix MySQL 8 incluso. Su `main`: README e launcher |
| 18/12 sera | Ari | `README.md`; frontespizio con i 3 candidati; capitolo 2: figure per aree ingrandite (3 pagine intere), formule spezzate su più righe, segnaposto al posto di `er-completo.png`; `\sloppy` contro le righe che uscivano dal margine nel cap. 3; tolte le emoji dal cap. 5; `main.pdf` compilato e committato. Rami riorganizzati in `check/*` |

Fino al pomeriggio del 18/12 erano allineati a dicembre solo ER, `md/` concettuale/logico e capitoli 2-3.
Con `b1c8554` (sera) Ari ha portato a dicembre anche DDL, dati, query e capitolo 4. **Restano a novembre l'app e i capitoli 5-6.**

### 4.2 Mini-glossario dei concetti usati

| Termine | Cosa vuol dire, in pratica |
|---|---|
| **Entità** | Una "cosa" che il database ricorda: Coppia, Evento, Fornitore… Diventa (quasi sempre) una tabella |
| **Associazione** | Un legame tra entità: "una coppia *organizza* un evento". Può diventare una colonna (chiave esterna) o una tabella a sé |
| **Cardinalità (min, max)** | Quante volte un'entità partecipa a un legame. `(1,1)` = esattamente una; `(0,N)` = da zero a molte. *1:N* = uno a molti, *N:M* = molti a molti |
| **Identificatore / chiave primaria (PK)** | Gli attributi che distinguono una riga dalle altre (es. il codice fiscale per una persona) |
| **Chiave naturale vs surrogata** | Naturale = un dato reale (CF, partita IVA). Surrogata = un numero inventato (`id` auto-incrementale). Il progetto usa chiavi naturali quasi ovunque |
| **Entità debole / identificatore esterno** | Un'entità che si identifica solo insieme a un'altra: un *tavolo* si identifica con il suo nome **e** l'evento a cui appartiene |
| **Chiave esterna (FK)** | Colonna che punta alla chiave di un'altra tabella (es. `EVENTO.username_coppia` → `COPPIA`). Il DBMS impedisce di puntare a righe inesistenti |
| **Gerarchia IS-A (t, o)** | Generalizzazione: *Dipendente*, *Coniuge* e *Invitato* sono tutti *Persona*. `t` = totale (ogni persona è almeno uno dei tre), `o` = sovrapposta (una persona può essere più cose insieme) |
| **Reificazione** | Trasformare un'associazione in entità, per darle attributi propri o uno storico (es. `PARTECIPAZIONE` tra invitato ed evento, con lo stato RSVP) |
| **Vincolo inespresso** | Una regola che il diagramma ER non riesce a disegnare (es. "solo chi ha confermato può avere un tavolo"). Va scritta a parte e poi realizzata con `CHECK`, trigger o codice |
| **Ridondanza** | Un dato che si potrebbe calcolare (es. il totale raccolto della lista nozze = somma delle quote). Tenerlo salvato velocizza le letture ma costa a ogni scrittura |
| **Tavola dei volumi / operazioni / accessi** | Stime richieste dal corso: quante righe avrà ogni tabella, quanto spesso si fa ogni operazione, quante letture (L, costo 1) e scritture (S, costo 2) costa. Servono a decidere ridondanze e ristrutturazioni |
| **Trigger** | Codice SQL che il DBMS esegue da solo prima o dopo un INSERT/UPDATE/DELETE: qui serve per i vincoli inespressi e per aggiornare le ridondanze |
| **DDL / DML** | DDL = comandi che creano la struttura (`CREATE TABLE`); DML = comandi che inseriscono dati (`INSERT`) |
| **DAO** | Classe Java che contiene le query per un pezzo del database (pattern *Data Access Object*) |
| **STAT / OP** | Codici delle operazioni nel progetto: `STAT-xx` = statistiche complesse, `OP-xx` = operazioni quotidiane (inserimenti, aggiornamenti) |

### 4.3 Il dominio in parole semplici

Un'agenzia di wedding planning segue la coppia dalla prima consulenza fino al dopo-matrimonio. Il database tiene:
- **chi**: persone (con codice fiscale), divise in dipendenti dell'agenzia, coniugi e invitati; le coppie;
- **lo staff**: ruoli (con un massimo di eventi contemporanei), assenze, e chi segue quale evento in quale ruolo;
- **l'evento**: data, budget, tipo di cerimonia, location usate con orari, tavoli;
- **i soldi dell'agenzia** (solo nello schema di dicembre): pacchetti venduti, incarico con la coppia, rate pagate,
  provvigione sui contratti dei fornitori;
- **i fornitori**: categorie, storico delle collaborazioni, preventivi → contratti;
- **la pianificazione**: checklist generata da un modello per tipo di cerimonia (scadenza = data evento − N giorni)
  e la scaletta oraria del giorno (timeline);
- **gli ospiti**: inviti con stato RSVP, allergie, menù, tavolo, bomboniera;
- **la lista nozze**: regali e quote versate dagli invitati (anche quote libere, senza regalo);
- **il rapporto con la coppia**: comunicazioni, appuntamenti, recensione finale e foto per il portfolio.

### 4.4 Schema concettuale finale (dicembre, `er/wedding-planner.lun`)

34 entità in 7 aree (fonte: `relazione/capitolo2_concettuale.tex`). Tra parentesi l'identificatore.

| Area | Entità |
|---|---|
| Persone | `PERSONA` (CF) con sottotipi `DIPENDENTE`, `CONIUGE`, `INVITATO` — gerarchia (t, o) |
| Staff | `RUOLO` (nome), `MOTIVO_ASSENZA` (categoria), `ASSENZA` (dipendente + data inizio), `ASSEGNAZIONE` (dipendente + evento + data inizio, con il **ruolo** svolto) |
| Coppia | `COPPIA` (i due coniugi), `COMUNICAZIONE` (coppia + data/ora), `APPUNTAMENTO` (coppia + data/ora) |
| Evento e soldi agenzia | `TIPO_CERIMONIA`, `EVENTO` (coppia + data), `LOCATION` (nome), `TAVOLO` (evento + nome), `PACCHETTO`, `INCARICO` (1:1 con l'evento), `PAGAMENTO` (incarico + data) |
| Fornitori | `CATEGORIA_FORNITORE`, `FORNITORE` (P.IVA), `COLLABORAZIONE` (fornitore + data inizio), `PREVENTIVO` (fornitore + numero), `CONTRATTO` (1:1 con il preventivo) |
| Pianificazione | `TEMPLATE_CHECKLIST` → `VOCE_CHECKLIST` → `ATTIVITA_CHECKLIST` (evento + titolo); `ATTIVITA_TIMELINE` (evento + orario + titolo) |
| Ospiti e lista nozze | `PARTECIPAZIONE` (invitato + evento), `BOMBONIERA`, `LISTA_NOZZE` (1:1 con l'evento), `REGALO`, `QUOTA_REGALO`, `RECENSIONE` (1:1), `FOTO` |

**Scelte importanti (e perché):**
- **Coniugi neutri** (`coniuge_1`, `coniuge_2`, non sposo/sposa) con regola `CF coniuge 1 < CF coniuge 2`, così la stessa coppia non può comparire due volte invertita.
- **Il planner si assegna all'evento, non alla coppia**, e con un ruolo: più persone possono seguire lo stesso evento (planner, assistente, coordinatore). A novembre era legato alla coppia.
- **Checklist a 3 livelli**: modello per tipo di cerimonia → voci con "giorni prima" → attività concrete dell'evento con scadenza calcolata. La **timeline invece non ha modelli**: gli orari sono specifici di ogni matrimonio.
- **Attività della timeline**: il responsabile è *esattamente uno* tra un dipendente e un fornitore (gruppo `exact-1`).
- **`QUOTA_REGALO`** è collegata alla partecipazione (quindi solo gli invitati possono donare, anche se assenti) e solo *facoltativamente* a un regalo (quote libere, es. viaggio di nozze).
- **Niente flag "fornitore attivo"**: se un fornitore è bloccato lo dice lo stato della sua `COLLABORAZIONE`.
- **Ricavi dell'agenzia**: `PACCHETTO` (catalogo servizi) + `INCARICO` (contratto coppia-agenzia) + `PAGAMENTO` (rate) + `CONTRATTO.commissione_agenzia`.

**I 18 vincoli inespressi del capitolo 2** (numerazione del capitolo 2, diversa da `md/vincoli-progettazione.md` e dai commenti in `sql/ddl.sql`):
V-1 coniugi distinti e ordinati · V-2 solo invitati possono donare · V-3 somma quote ≤ prezzo regalo · V-4 assenze senza sovrapposizioni ·
V-5 assegnazione solo in un ruolo abilitato e se non assente · V-6 massimo eventi contemporanei per ruolo · V-7 una sola assegnazione attiva per evento e ruolo ·
V-8 orari location coerenti e non sovrapposti · V-9 invitati ≤ capienza location · V-10 tavolo solo ai confermati · V-11 capienza tavolo ·
V-12 contratto solo con collaborazione attiva · V-13 contratto: preventivo accettato, firma prima dell'evento, acconto + saldo = importo ·
V-14 pagamenti ≤ compenso dell'incarico · V-15 scadenza = data evento − giorni prima · V-16 timeline `exact-1` ·
V-17 recensione solo a evento completato · V-18 evento chiuso solo senza pagamenti o attività in sospeso.

### 4.5 Progettazione logica (capitolo 3 e `md/progettazione-logica.md`, schema di dicembre)

- **Volumi**: agenzia attiva da 5 anni, 40 matrimoni l'anno → 200 eventi, ~25.000 invitati, ~25.500 partecipazioni, 10.000 quote, 6.000 attività di checklist.
- **Operazioni**: 13 operazioni quotidiane (OP-01..OP-13: registrare coppia, creare evento, generare checklist, fornitore, preventivo, contratto, invitato, RSVP+tavolo, regalo, quota, chiusura attività, timeline, recensione+foto) e 8 statistiche (STAT-01..08), con frequenza annua.
- **Tabelle degli accessi** (con schema di navigazione) per OP-08, OP-10, STAT-02, STAT-08.
- **Ridondanze** (4 analizzate con i costi):
  - `LISTA_NOZZE.totale_raccolto` → **tenuta** (−94,7% di accessi);
  - `EVENTO.n_invitati_confermati` → **tenuta** (−97,3%);
  - `INCARICO.totale_versato` → scartata (poche rate, non conviene);
  - `TAVOLO.posti_occupati` → scartata (risparmio piccolo, rischio di conflitti in scrittura).
  *Attenzione:* la vecchia analisi (novembre) teneva invece `REGALO.completato` e scartava `costo_totale_impegnato`: il DDL di novembre seguiva quella; il DDL attuale (`b1c8554`) segue quella nuova.
- **Ristrutturazione**:
  - `CONIUGE` → collassato in `PERSONA` (non ha attributi propri);
  - `DIPENDENTE` e `INVITATO` → tabelle separate che puntano a `PERSONA`;
  - `COPPIA` → chiave primaria **`username`** (invece dei due CF, che sarebbero finiti in 3-4 colonne di chiave esterna in tutte le tabelle figlie); i due CF restano come chiave alternativa (`UNIQUE`);
  - entità deboli → ereditano la chiave del "padre" (es. `TAVOLO` = coppia + data evento + nome);
  - le associazioni N:M diventano tabelle: `RICOPRE` (dipendente-ruolo), `INCLUDE` (pacchetto-categoria), `SI_SVOLGE` (evento-location con orari).
- **Schema relazionale finale: 36 tabelle.**
- **SQL**: le 8 STAT e le 13 OP scritte per lo schema di dicembre (non eseguibili sul DDL attuale, che è di novembre).

### 4.6 Cosa cambia tra schema di novembre (app) e di dicembre (tutto il resto)

Questa tabella è anche la lista di cosa va cambiato nei DAO e nell'interfaccia dell'app (§4.9).

| Concetto | Novembre (app, vecchio DDL) | Dicembre (ER, cap. 2-4, DDL attuale) |
|---|---|---|
| Assenze dello staff | `DISPONIBILITA` (id numerico) | `ASSENZA` (dipendente + data inizio) |
| Ruoli del dipendente | `RUOLO_DIPENDENTE` | `RICOPRE` |
| Chi segue il matrimonio | `ASSEGNAZIONE_DIPENDENTE` sulla **coppia**, flag `attiva` | `ASSEGNAZIONE` sull'**evento**, con il ruolo |
| Location dell'evento | `SVOLGIMENTO_EVENTO` (fascia oraria come testo) | `SI_SVOLGE` (`ora_inizio`, `ora_fine`) |
| Timeline | `TIMELINE` + `ATTIVITA_TIMELINE`, responsabile solo dipendente | solo `ATTIVITA_TIMELINE`, dipendente **o** fornitore |
| Checklist | `TEMPLATE_CHECKLIST` (id) + `VOCE_TEMPLATE` + `CHECKLIST` + `ATTIVITA_CHECKLIST` | `TEMPLATE_CHECKLIST` (nome) → `VOCE_CHECKLIST` → `ATTIVITA_CHECKLIST` |
| Tipo di cerimonia | testo dentro `EVENTO` | tabella `TIPO_CERIMONIA` |
| Ricavi agenzia | non ci sono | `PACCHETTO`, `INCLUDE`, `INCARICO`, `PAGAMENTO`, `commissione_agenzia` |
| Fornitore bloccato | `FORNITORE.attivo` | solo `COLLABORAZIONE.stato` |
| `EVENTO` | `budget_effettivo`, `tema_stile` | `budget_approvato`, `tipologia`, `n_invitati_confermati` (ridondanza) |
| `INVITATO` | parentela, nucleo familiare, bomboniera | `fascia_eta`; relazione e bomboniera stanno in `PARTECIPAZIONE` |
| `REGALO` / `QUOTA_REGALO` | chiave `descrizione`, `tipo_frazionamento`, `completato`; quota con `data_ora`, `importo`, metodo | chiave `nome`, `tipologia`, `stato`; quota con `data_prenotazione`, `quota` |
| `LISTA_NOZZE` | IBAN, banca, intestatario | `totale_desiderato`, note |
| `RECENSIONE` | 4 voti diversi | un voto, tag di stile, stagione |
| `COMUNICAZIONE`, `FOTO` | id numerico | chiavi naturali (coppia + data/ora; evento + percorso file) |

### 4.7 Database fisico (`sql/`, schema di dicembre da `b1c8554`)

- **MySQL 8 con InnoDB.** `ddl.sql` cancella e ricrea il database `wedding_planner`: **36 tabelle** con `CHECK`
  (stati ammessi, importi ≥ 0, voti 1-5, `cf_coniuge1 < cf_coniuge2`, esattamente un responsabile per attività di timeline…),
  chiavi esterne con regole di cancellazione/aggiornamento e **6 indici secondari**.
- **Errore MySQL 8 (3823) già gestito da Ari**: 8 chiavi esterne con `ON UPDATE RESTRICT` (verificato su `information_schema`):
  7 servono per i `CHECK` (`COPPIA` ×2, `ATTIVITA_TIMELINE` ×2, `ATTIVITA_CHECKLIST`, `INCARICO`, `PARTECIPAZIONE`→`TAVOLO`),
  1 (`PARTECIPAZIONE`→`EVENTO`) è una scelta di coerenza. Vedi §9.
- **15 trigger** con messaggi `[V-xx]`: assenze (2), assegnazione staff (1), orari location (1), partecipazione: tavolo/capienza (2)
  e aggiornamento di `n_invitati_confermati` (3), contratto (1), pagamenti dell'incarico (1),
  quota regalo: plafond (1) e aggiornamento di `totale_raccolto`/stato regalo (2, **manca quello per l'UPDATE**, §5), recensione (1).
- **Dati di esempio** (`dml.sql`, ~190 righe): 4 coppie con un evento ciascuna (1 completato, 1 confermato, 2 in pianificazione),
  6 fornitori, 5 location, 10 partecipazioni, 4 incarichi con 5 pagamenti; preventivi: 7 accettati, 1 rifiutato, 1 in attesa.
  Le ridondanze (`totale_raccolto`, `n_invitati_confermati`) risultano coerenti con i dati.
- **Query** (`queries.sql`), tutte eseguite con successo il 18/12 sera:
  STAT-01 fornitori più usati per categoria · STAT-02 budget vs spesa per evento (**corretta**: ora con sottoquery separate) ·
  STAT-03 % preventivi diventati contratti (ora 50-100%) · STAT-04 carico dei planner · STAT-05 confronto per tipo di cerimonia ·
  STAT-06 uso delle location · STAT-07 % attività di checklist in ritardo (**corretta**: usa `CURRENT_DATE`) ·
  STAT-08 ospiti presenti a più matrimoni e quanto hanno donato. Le 13 OP sono scritte come commenti (OP-03 ora ha la chiave completa del template).

### 4.8 Progettazione fisica (`md/progettazione-fisica.md`, cap. 4)

Scelta di InnoDB (transazioni, chiavi esterne, lock per riga), tipi di dato (`DECIMAL(10,2)` per i soldi, `CHAR(1)` S/N per i flag),
tabella degli indici, elenco dei trigger, stima dello spazio su disco, livello di isolamento e transazioni nell'app.
Aggiornati allo schema di dicembre in `b1c8554`; il capitolo 4 spiega anche la scelta `ON UPDATE RESTRICT` (errore 3823).

### 4.9 Applicazione Java (`app/`)

- **Java 21 + Swing** (non JavaFX, come diceva la vecchia decisione), JDBC puro con `mysql-connector-j 8.3.0`. Avvio: `./gradlew run`.
- `App.java` si collega a `wedding_planner` su `localhost:3306` provando in ordine `root`/"", `ariannapalmucci`/`12345678`, `root`/`root` (`DAOUtils`).
- `ui/MainWindow.java` (~890 righe), **6 schede**:
  1. Statistiche STAT-01..08 (scegli dal menu, esegui, vedi SQL e tempo di esecuzione);
  2. Panoramica eventi;
  3. Tavoli e RSVP, con **assegnazione del tavolo** (scrittura);
  4. Fornitori e contratti, filtro per categoria;
  5. Lista nozze, con **inserimento di una nuova quota** (scrittura);
  6. Console SQL per `SELECT` libere, con 5 pulsanti di query pronte.
- DAO: `StatisticheDAO` (stesse query di `queries.sql`), `EventoDAO`, `TavoliDAO`, `FornitoreDAO`, `ListaNozzeDAO`. Usano `PreparedStatement`.
- **Le uniche scritture sono assegnare un tavolo e inserire una quota.** Le altre OP (registrare coppia, creare evento, preventivo → contratto, generare la checklist…) non hanno un'interfaccia.
- **Dopo `b1c8554` l'app è rotta**: i DAO e le query di `StatisticheDAO` usano ancora tabelle e colonne di novembre
  (`SVOLGIMENTO_EVENTO`, `ASSEGNAZIONE_DIPENDENTE`, `CHECKLIST`, `FORNITORE.attivo`, `TAVOLO.nome_numero`, `LISTA_NOZZE.iban`…).
- Test: `WeddingPlannerTest` col DDL attuale **1/13 passa** (solo la connessione); col vecchio DDL passavano tutti e 13. `AppTest` **fallisce**: è il test del laboratorio di partenza
  (prodotti/tag), usa `root` senza password e un altro database.
- Restano classi del laboratorio di partenza non usate: `data/Product`, `ProductPreview`, `Material`, `Tag`, `Printer`, `Queries`, `model/*`, `View`, `Controller`.

### 4.10 Relazione LaTeX (`relazione/`)

| Capitolo | Contenuto | Stato |
|---|---|---|
| 1 Requisiti | Intervista con righe numerate, tabella ambiguità, glossario, elenco STAT | Nomi delle tabelle di novembre nella tabella ambiguità; elenco STAT-04..07 diverso da quello delle query |
| 2 Concettuale | 7 aree, raffinamenti, figure ER, dizionario 34 entità e 45 associazioni, 18 vincoli in logica formale | Dicembre. La figura dello schema completo è un **segnaposto** (manca `img/er-completo.png`); le 6 aree sono in 3 figure a pagina intera |
| 3 Logico | Volumi, 13 OP + 8 STAT, accessi con navigazione, 4 ridondanze, ristrutturazione, 36 tabelle, SQL di STAT e OP | Dicembre. La tabella delle operazioni dice STAT-04 = tavoli, ma l'SQL dello stesso capitolo dice STAT-04 = planner |
| 4 Fisico | InnoDB, tipi, errore 3823 e `ON UPDATE RESTRICT`, indici, 2 trigger d'esempio | Dicembre (da `b1c8554`), allineato a `ddl.sql`. L'elenco delle FK con `RESTRICT` dimentica `PARTECIPAZIONE`→`EVENTO` |
| 5 Applicazione | Architettura, package, le 6 schede, test | **Nessuno screenshot** (obbligatori per il corso). Dice 17 test superati: sono 14, di cui 1 fallisce |
| 6 Conclusioni | Riepilogo, prestazioni, sviluppi futuri | Dice 33 entità e 42 associazioni (sono 34 e 45); tempi "4-18 ms" non verificati |

Frontespizio (aggiornato il 18/12 sera): **Arianna Palmucci, Daniele Zappalà, Favour Osaretin Emuwahen**, con matricole ed email istituzionali.
La matricola di Ari prima era sbagliata (`0001072609`), ora è `0001160730`.

---

## 5. Problemi aperti (verificati il 18/12/2026 sera, dopo `b1c8554`)

In ordine di importanza.

1. **L'app Java è ancora sullo schema di novembre e col database attuale non funziona** (12 test su 13 falliscono:
   tabelle e colonne che non esistono più). Vanno riscritti i DAO, le query di `StatisticheDAO` (basta copiarle da `sql/queries.sql`)
   e le schede dell'interfaccia. La tabella del §4.6 è la lista delle differenze. È il lavoro più grosso rimasto.
   Conviene farlo insieme al punto 6 (aggiungere le operazioni di scrittura).
2. **Manca l'immagine dello schema ER completo** (`relazione/img/er-completo.png`). Ari ha reso la figura opzionale
   (`\IfFileExists`): la relazione compila, ma nel capitolo 2 c'è un riquadro "Inserire qui l'immagine…". Anche
   `md/progettazione-concettuale.md` riga 206 punta a quel file.
   **Non** recuperare la vecchia versione dalla storia git (`1079fa0`): è un collage di screenshot venuto male
   (pezzi di schema duplicati e sovrapposti, una finestra "File Manager" e il cursore del mouse dentro). Ari l'ha tolta apposta.
   Va **esportata di nuovo da DB-Main** aprendo `er/wedding-planner.lun` (vista intera, poi stampa su PDF o screenshot ad alta risoluzione)
   e salvata come `relazione/img/er-completo.png` (o `.pdf`, cambiando l'estensione in `capitolo2_concettuale.tex`). Poi si ricompila e si ricommitta `main.pdf`.
3. **Manca il trigger `AFTER UPDATE` su `QUOTA_REGALO`** (c'era nel DDL di novembre). Se una quota passa da `confermato` ad `annullato`
   (o cambia importo), `LISTA_NOZZE.totale_raccolto` e `REGALO.stato` non si aggiornano. Provato: annullando una quota da 600 € di `luca_chiara`
   la ridondanza resta 1.000 € invece di 400 €. È proprio la ridondanza che il capitolo 3 dice di mantenere coi trigger.
   Anche il controllo del plafond (V-03) c'è solo in `INSERT`, non in `UPDATE`.
   Soluzione: trigger `trg_quota_regalo_after_update` che toglie `OLD.quota` se era confermata e aggiunge `NEW.quota` se è confermata,
   e ricalcola lo stato del regalo (anche nell'`AFTER DELETE`, che oggi aggiorna solo il totale).
4. **STAT-08 può contare doppio**: unisce le partecipazioni con le quote, quindi un invitato con 2 quote nello stesso matrimonio
   risulta "presente" 2 volte. Provato: con una quota in più Serena De Luca risulta invitata a 2 matrimoni ma presente a 3.
   Con i dati attuali non si vede perché nessuno ha 2 quote nello stesso evento. Soluzione: sommare le quote in una sottoquery
   per (invitato, evento), come Ari ha già fatto per la STAT-02.
5. **Mancano gli screenshot dell'app** nel capitolo 5 (obbligatori per le linee guida). Da fare dopo il punto 1.
6. **App con poche operazioni**: solo 2 scritture. Le linee guida chiedono un'interfaccia adeguata per le operazioni previste: almeno le OP principali
   (registrare coppia ed evento, preventivo → contratto, generare la checklist) andrebbero implementate. L'SQL è già pronto in `queries.sql`.
7. **Data dell'evento non modificabile**: per via di `ON UPDATE RESTRICT` (§9) un matrimonio rinviato non si può spostare con un `UPDATE`
   se ha già checklist, incarico o invitati; lo stesso vale per lo username della coppia. Non è un errore, ma va scritto come limite nel capitolo 4
   (oggi dice solo che si usa `RESTRICT`). Nello stesso punto il capitolo 4 elenca le FK con `RESTRICT` ma dimentica `PARTECIPAZIONE`→`EVENTO`.
8. **STAT-04..07 con due significati**: il capitolo 1 e la tabella delle operazioni del capitolo 3 dicono "tavoli, checklist, lista nozze, allergie";
   l'SQL (capitolo 3, `queries.sql`, `md/progettazione-logica.md`) fa "planner, tipo di cerimonia, location, ritardi checklist". Scegliere un elenco.
9. **OP-03 e schema logico**: in `ddl.sql` e `queries.sql` ora è giusto (`voce_template_nome` + `voce_template_titolo`), ma il capitolo 3
   (schema logico e SQL di OP-03, riga ~540) e `md/progettazione-logica.md` (riga ~747) hanno ancora solo `voce_template_titolo`.
10. **Dati di esempio pochi**: 4 eventi, 10 partecipazioni. Le statistiche girano ma danno numeri poco credibili
    (es. STAT-05 "media invitati confermati" 1-3 per matrimoni da 95-160 invitati previsti). Servirebbero più eventi e invitati.
11. **Numerazione dei vincoli** diversa tra capitolo 2 e `md/vincoli-progettazione.md` (es. V-10 = "tavolo solo ai confermati" nel capitolo 2,
    "capienza tavolo" nel vecchio DDL). Da ricontrollare anche coi messaggi `[V-xx]` dei trigger del DDL nuovo.
12. **`md/progettazione-concettuale.md` incoerente al suo interno**: il dizionario entità (§2.3), §2.5 e la tabella associazioni (§2.6) descrivono ancora lo schema di novembre
    (`TIMELINE`, `CHECKLIST`, `PRENOTAZIONE`, `DISPONIBILITA`, `FORNITORE.Attivo`); alle righe 592-595 ci sono formule rotte (`$\rightarrow$` diventato `$` + a capo + `ightarrow`).
13. **Capitolo 1**: la tabella ambiguità usa nomi di novembre (`ASSEGNAZIONE_DIPENDENTE` con flag `attiva`, `SVOLGIMENTO_EVENTO`, `VOCE_TEMPLATE`).
14. **Capitoli 5-6**: descrivono l'app e i numeri di novembre (17 test → in realtà 14; 33 entità/42 associazioni → 34/45). Da riscrivere dopo il punto 1.
15. **Pulizia**: classi e `AppTest` del laboratorio di partenza; file vuoto tracciato `app/\\.\pipe\MySQL`; password personale di Ari in `DAOUtils`.
16. **`main.pdf` nel repo**: è comodo da consultare ma invecchia a ogni modifica dei `.tex` e crea conflitti tra rami (è un file binario).
    Regola da concordare: o lo ricompila sempre chi modifica la relazione, o lo si toglie dal repo e lo si genera solo per la consegna.
17. **Documenti ancora di novembre**: `md/vincoli-progettazione.md`, `md/wedding-planner.md` (Mermaid, 33 entità), `schema.sql` (root).
    Aggiornarli o toglierli, perché il README li linka come documentazione.

**Risolti il 18/12** (da Ari, salvo dove indicato):
due schemi diversi per DDL/dati/query/cap. 4 (`b1c8554`) · STAT-02 che contava doppio · STAT-07 con data fissa · STAT-03 sempre al 100% (ora ci sono preventivi rifiutati) ·
ridondanza `n_invitati_confermati` assente dal DDL · trigger e indici del capitolo 4 diversi dal DDL · errore MySQL 8 3823 (Daniele su novembre, Ari su dicembre) ·
frontespizio con solo Arianna · "corso 72609" (era la vecchia matricola sbagliata di Ari).

---

## 6. Storico delle decisioni

Decisioni prese a novembre (vecchio §6-§7 di questo file), con lo stato aggiornato.

| # | Tema | Decisione | Stato al 18/12 |
|---|---|---|---|
| 1 | Gruppo | 3 persone → scope ampio | **Confermata**: Arianna, Daniele, Favour (frontespizio e README) |
| 2 | DBMS | MySQL 8.0, InnoDB | Valida |
| 3 | Consegna | Metà dicembre 2026, esame a gennaio 2027 | Da ricontrollare |
| 4 | App | Java 21 + JavaFX/FXML | **Superata**: l'app è in **Swing** |
| 5 | Schema ER | DB-Main | Valida: `er/wedding-planner.lun` (dicembre) |
| 6 | Chiavi | Naturali/composte; surrogate solo se necessario | Valida (`COPPIA` usa `username`) |
| 7 | Preventivo–Evento | 1:N, ogni preventivo è per un solo evento | Valida |
| 8 | Assegnazione planner | Legata alla **coppia**, con storico e flag `attiva` | **Cambiata a dicembre**: legata all'**evento**, con ruolo |
| 9 | Ruoli dipendente | N:M | Valida (`RICOPRE`) |
| 10 | Una sola agenzia | Nessuna entità AGENZIA | Valida |
| 11 | Lista nozze | `QUOTA_REGALO` indipendente dal regalo, solo invitati | Valida |
| 12 | Persone | `PERSONA` con sottotipi | Valida, con `CONIUGE` in più (dicembre) |
| 13 | Checklist | Template a 3 livelli | Valida, nomi cambiati (`VOCE_CHECKLIST`) |
| 14 | Timeline | Gestita per evento, senza template; responsabile solo dipendente | Template: valida. Responsabile: **cambiato** (dipendente **o** fornitore) |
| 15 | Fatturato agenzia | Semplificazione: valore dei contratti + affitti | **Cambiata a dicembre**: ci sono `PACCHETTO`, `INCARICO`, `PAGAMENTO` |
| 16 | Ridondanze | `totale_raccolto` + `REGALO.completato` | **Cambiate a dicembre**: `totale_raccolto` + `n_invitati_confermati`, ora anche nel DDL con i trigger |

La vecchia sezione "Problemi risolti" diceva che tutto era risolto: valeva per lo schema di novembre ed è superata dal §5.

---

## 7. Note di modellazione (novembre)

> Ragionamenti fatti prima dello schema finale. Esito a dicembre: `CONIUGE` collassato in `PERSONA` (come previsto),
> ma `INVITATO` è rimasto una tabella separata (motivato nel capitolo 3); la chiave di `COPPIA` è `username`, non i due CF.


### PERSONA e COPPIA
- `PERSONA(CF, nome, cognome, email, telefono, …)` con sottotipi **DIPENDENTE**, **CONIUGE**, **INVITATO**.
  Gerarchia **totale e sovrapposta (t, o)**: la stessa persona può essere invitata a più matrimoni (ospiti ricorrenti),
  un coniuge può essere stato invitato in passato, un dipendente può essere invitato.
- **COPPIA** è un'entità (ha molte associazioni: eventi, comunicazioni, appuntamenti) con **due associazioni distinte**
  verso CONIUGE: `coniuge1 (1,1)` e `coniuge2 (1,1)`. Identificatore esterno = `(CF_coniuge1, CF_coniuge2)`.
  Nomi neutri (coniuge1/2, non sposo/sposa).
  - Vincoli inespressi: `CF_coniuge1 ≠ CF_coniuge2`; per evitare il doppione (A,B)/(B,A) imporre `CF_coniuge1 < CF_coniuge2`.
  - Alternativa scartata: un'unica associazione "composta da" con cardinalità (2,2) lato coppia. È elegante in ER,
    ma nel relazionale "esattamente 2" non è esprimibile e la coppia resta senza chiave naturale.
- Eliminazione della gerarchia (da motivare con gli accessi nella fase logica), ipotesi:
  - CONIUGE e INVITATO hanno pochi attributi propri → **collasso verso l'alto** in PERSONA (le partecipazioni e i dati
    per evento stanno già in PARTECIPAZIONE).
  - DIPENDENTE ha molti attributi e associazioni proprie → **sostituzione con associazione** (tabella DIPENDENTE con PK = CF che referenzia PERSONA).
  - Il collasso verso il basso è sconsigliato perché la gerarchia è sovrapposta (duplicherebbe i dati anagrafici).
- Con le chiavi naturali, PK di PERSONA = **CF** → serve il CF anche degli invitati (accettabile nel dominio, va scritto tra le assunzioni).

---

## 8. Prima bozza ER in DB-Main (06/11/2026) — SUPERATA

> **Storico.** Questa sezione descrive la prima bozza generata automaticamente (35 entità, 47 associazioni).
> Lo schema finale è quello in `er/wedding-planner.lun` rifinito da Ari (34 entità, 45 associazioni: niente
> template di timeline, `prenotazione` diventata `QUOTA_REGALO`), documentato in `relazione/capitolo2_concettuale.tex`
> (e solo in parte in `md/progettazione-concettuale.md`, vedi §5). Il generatore usato per la bozza è stato rimosso perché
> rilanciarlo avrebbe sovrascritto lo schema finale.

### Aree (impaginazione)
- **In alto a sinistra:** personale (DIPENDENTE, RUOLO, ASSENZA, MOTIVO_ASSENZA, ASSEGNAZIONE).
- **In alto al centro:** PERSONA con i sottotipi, COPPIA, COMUNICAZIONE, APPUNTAMENTO.
- **Al centro:** EVENTO, LOCATION, PREVENTIVO.
- **A destra:** invitati (PARTECIPAZIONE, TAVOLO, BOMBONIERA) e lista nozze (LISTA_NOZZE, REGALO).
- **In basso a sinistra:** fornitori (CATEGORIA_FORNITORE, FORNITORE, COLLABORAZIONE, CONTRATTO).
- **In basso al centro:** template di checklist e timeline, con TIPO_CERIMONIA.
- **In basso a destra:** portfolio (RECENSIONE, FOTO).

### Scelte fatte nella bozza (da confermare)
- **Niente entità CHECKLIST e TIMELINE** (avevano solo delle note): le attività sono legate direttamente a EVENTO.
- **Pattern a template su tre livelli:** TEMPLATE → VOCE → ATTIVITA, sia per la checklist sia per la timeline (**la timeline è una proposta**).
  I template sono legati a **TIPO_CERIMONIA**, che ora è un'entità (prima era una stringa).
- **ASSEGNAZIONE** collega DIPENDENTE ed EVENTO e indica **con quale RUOLO**, così più figure possono seguire lo stesso evento.
  Identificatore: (dipendente, evento, data_inizio).
- **DISPONIBILITA rinominata ASSENZA**: registra i periodi in cui il dipendente non è disponibile.
- **Blocco del fornitore** = una COLLABORAZIONE con stato `sospesa`. Il flag `FORNITORE.attivo` è stato tolto.
- **prenotazione** è un'associazione N:M tra INVITATO e REGALO con attributi (quota, messaggio, data, stato).
  Vincolo inespresso: l'invitato deve avere una PARTECIPAZIONE all'evento della lista.
- **ATTIVITA_TIMELINE:** il responsabile è *esattamente uno* tra dipendente e fornitore (gruppo `RESP` con vincolo di esclusione + almeno-uno).
- **Materiale per la progettazione logica già presente:**
  - attributo composto: `LOCATION.indirizzo`;
  - attributi multivalore: `servizi_inclusi`, `allergie`, `allegati`, `tag_stile`;
  - gerarchia PERSONA (t, o);
  - ridondanze: `n_invitati_confermati`, `totale_raccolto`, `valutazione_interna`, `saldo`, `stagione`.
- **Ricavi dell'agenzia (proposta):** l'agenzia guadagna in due modi.
  1. **Compenso dalla coppia.** PACCHETTO è il catalogo dei servizi dell'agenzia (organizzazione completa, parziale,
     coordinamento del giorno), con un prezzo base e le categorie di fornitori che coordina (`include`).
     INCARICO è il contratto agenzia–coppia per un evento (1:1), con il pacchetto scelto e il `compenso_pattuito`.
     PAGAMENTO contiene i versamenti della coppia (acconto, rate, saldo).
  2. **Provvigione dai fornitori:** `CONTRATTO.commissione_agenzia` [0-1].
  - Riepilogo finanziario annuo: fatturato = SUM(PAGAMENTO.importo) dell'anno + SUM(commissione_agenzia) dei contratti firmati
    nell'anno; poi numero di eventi e compenso medio. Un "margine" vero richiederebbe i costi (es. stipendi), che non sono modellati:
    proposta di riformulare l'operazione come "ricavi per anno, divisi tra compensi e provvigioni".
  - Ridondanza candidata: un `totale_versato` su INCARICO (derivabile da PAGAMENTO).
- **Orari:** DB-Main non ha un tipo "time", quindi orari e date-ora usano il tipo data.
- **Attenzione alle chiavi naturali a cascata:** la chiave di EVENTO è (CF_coniuge1, CF_coniuge2, data) e si propaga a
  PARTECIPAZIONE, TAVOLO, REGALO, ATTIVITA_*, … Nel logico vanno valutati i costi (chiavi esterne di 3-4 colonne).

---

## 9. Avvio dell'app e del database

Il DBMS di riferimento del corso è **MySQL 8** (dispense: transazioni, livello fisico, driver JDBC
`com.mysql.cj.jdbc.Driver`). Le dispense non parlano di Docker: **Docker è facoltativo**, è solo un modo
comodo per avere MySQL senza installarlo. Codice Java e file SQL non dipendono da come MySQL è installato.
Basta che risponda su `localhost:3306` con un utente noto a `DAOUtils` e che lo schema sia caricato.

Su macOS/Windows si può anche fare doppio click su `Avvia-WeddingPlanner.command` / `.bat`: lanciano solo
`./gradlew run`, quindi MySQL deve essere già acceso con lo schema caricato.

### Opzione A: MySQL installato sul PC (senza Docker)
1. Installare MySQL 8 (Windows/macOS: installer ufficiale da dev.mysql.com; Arch/CachyOS: `mariadb`, compatibile).
2. Usare un utente già previsto in `DAOUtils` (es. `root`/`root`), oppure aggiungere la propria coppia
   utente/password agli array in `getWeddingPlannerConnection()`, **senza** committarla se è una password personale.
3. Caricare schema e dati dalla root del repo:
   ```bash
   mysql -uroot -p < sql/ddl.sql                    # crea il database wedding_planner
   mysql -uroot -p wedding_planner < sql/dml.sql    # dati di esempio
   ```
   (con MariaDB il comando è `mariadb` al posto di `mysql`; su Arch, dopo l'installazione:
   `sudo mariadb-install-db --user=mysql --basedir=/usr --datadir=/var/lib/mysql`,
   `sudo systemctl enable --now mariadb`, poi impostare la password di root:
   `sudo mariadb -e "ALTER USER 'root'@'localhost' IDENTIFIED VIA mysql_native_password USING PASSWORD('root') OR unix_socket;"`)
4. Avviare l'app con `./gradlew run`.

In alternativa a riga di comando si può usare MySQL Workbench: *File → Open SQL Script* su `sql/ddl.sql`,
esegui, poi lo stesso con `sql/dml.sql`.

`sql/ddl.sql`, `sql/dml.sql` e `sql/queries.sql` sono stati verificati senza errori su MySQL 8 e su MariaDB 11.

### Opzione B: MySQL in Docker (script `avvia.sh`)
```bash
./avvia.sh            # avvia il DB (la prima volta lo crea e lo popola) + l'app
./avvia.sh --reset    # cancella e ricarica schema e dati (sql/ddl.sql + sql/dml.sql), poi avvia l'app
./avvia.sh --solo-db  # solo il database
./avvia.sh --stop     # spegne il database
```
Serve solo Docker attivo (non bisogna installare MySQL). L'app si avvia anche da sola con `./gradlew run`,
ma il DB deve essere già acceso. Non usare insieme le opzioni A e B: entrambe occupano la porta 3306.

### Come funziona (Docker)
- MySQL 8 gira in un container Docker chiamato `wedding-mysql` (immagine `mysql:8`), esposto su `localhost:3306`.
- Credenziali: utente `root`, password `root`, database `wedding_planner`. Sono una delle coppie che
  `DAOUtils.getWeddingPlannerConnection()` prova in ordine (`root`/"", `ariannapalmucci`/`12345678`, `root`/`root`),
  quindi il codice non va toccato. **Non mettere nel codice password personali**: il file è nel repo.
- Lo schema di riferimento per MySQL è `sql/ddl.sql`, i dati di esempio sono in `sql/dml.sql`.
  `schema.sql` (nella root) è la versione per DB-MAIN in SQL standard e **non** è compatibile con `dml.sql`.
- I dati restano nel container anche dopo `docker stop` o un riavvio del PC; si perdono solo con `docker rm`.
  Dopo un riavvio basta rilanciare `./avvia.sh`.
- Se sul sistema è installato anche MySQL/MariaDB, va in conflitto sulla porta 3306: ne deve girare uno alla volta.

### Comandi Docker utili
| Comando | Cosa fa |
|---|---|
| `docker ps -a` | lista dei container (accesi e spenti) |
| `docker start wedding-mysql` / `docker stop wedding-mysql` | accende / spegne il DB |
| `docker rm -f wedding-mysql` | cancella il container, **dati compresi** |
| `docker logs wedding-mysql` | log di MySQL, utile in caso di errori |
| `docker exec -it wedding-mysql mysql -uroot -proot wedding_planner` | console MySQL interattiva |
| `docker exec -i wedding-mysql mysql -uroot -proot wedding_planner < file.sql` | esegue un file `.sql` |

### Regola MySQL 8 da ricordare (errore 3823)
MySQL 8 non permette che una colonna usata in un vincolo `CHECK` faccia parte di una foreign key con
`ON UPDATE CASCADE` (o `ON DELETE SET NULL` / `SET DEFAULT`). `ON DELETE CASCADE` e `RESTRICT` vanno bene.
Il problema non dipende da Docker: lo stesso schema fallisce anche su MySQL installato e su MariaDB
(lì con l'errore 1901, stesso motivo).
Nel DDL attuale (dicembre, `b1c8554`) Ari usa `ON UPDATE RESTRICT` su 8 FK: `fk_coppia_coniuge1/2`, `fk_at_dip`, `fk_at_forn`,
`fk_ac_evento`, `fk_inc_evento`, `fk_part_tavolo` (tutte legate a un `CHECK`) e `fk_part_evento`. Spiegato nel capitolo 4, §4.2.
(Nel vecchio DDL di novembre erano 5, corrette da Daniele in `f62acb6`.)

**Conseguenza da sapere** (provata): non si può cambiare un codice fiscale usato in una coppia, né **la data di un evento**
o lo **username di una coppia** se l'evento ha già checklist, incarico o invitati (errore 1451). Quindi un matrimonio **rinviato**
non si può spostare con un `UPDATE`: va ricreato l'evento. Va scritto come limite nel capitolo 4 (vedi §5).

**Non usare trigger al posto dei `CHECK`** (la "opzione B" proposta da Gemini ad Ari): in MySQL/InnoDB le modifiche
fatte in cascata da una foreign key **non attivano i trigger** della tabella figlia. Provato su MySQL 8.4: con
`ON UPDATE CASCADE` + trigger `BEFORE UPDATE` che controlla `a < b`, cambiando la chiave nel padre il figlio finisce
con `a > b` senza nessun errore. Quindi il controllo avrebbe un buco.

Se si aggiunge un `CHECK` nuovo su una colonna di chiave esterna, la regola vale ancora: caricare il DDL e correggere le FK che danno 3823.

Il ramo `fix/ddl-mysql8` (Daniele, `35662c0`, fix per il DDL di novembre + sottosezione nel capitolo 4) è stato **cancellato**:
il DDL nuovo di Ari aveva già la correzione. Il commit resta nella storia di `wip/avvio-docker`, ma i file ora sono quelli di Ari.

### Gradle
- In `gradle.properties` non va messo `org.gradle.java.home`: è un percorso specifico di una macchina
  e rompe la build sulle altre. Java 21 viene scelto dalla toolchain in `app/build.gradle.kts`.
