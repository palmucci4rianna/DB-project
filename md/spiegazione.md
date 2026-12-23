# Guida di Studio per l'Orale — Wedding Planner Studio

> Documento di supporto per la discussione orale del progetto **Wedding Planner Studio** (Università di Bologna — Corso di Basi di Dati, Prof.ssa A. Franco).

---

## 1. Numeri Chiave del Progetto
- **Schema Concettuale E/R:** 34 entità, 45 associazioni, 18 vincoli inespressi.
- **Schema Logico Relazionale:** 36 tabelle (`34 - 1 (CONIUGE collassato in PERSONA) + 3 (N:M RICOPRE, INCLUDE, SI_SVOLGE)`), 50 chiavi esterne.
- **Progettazione Fisica (`sql/ddl.sql`):** 18 trigger (12 di controllo vincoli + 6 di manutenzione ridondanze), 6 indici secondari dedicati.
- **Carico & Query:** 13 operazioni transazionali (`OP-01..13`), 8 interrogazioni statistiche (`STAT-01..08`), 6 consultazioni semplici (`SEL-01..06`), supporto query personalizzate (`CUST-XX`).
- **Applicazione Desktop:** Java 21 + Swing + JDBC (`MainWindow.java`) a 8 schede (6 per il profilo `Operatore / Wedding Planner`, che nasconde Console SQL e Gestione Dati).

---

## 2. Scelte Progettuali e Risposte Rapide per l'Orale

- **Perché `username` come chiave di `COPPIA` e non i due CF?**
  La chiave di `COPPIA` si propaga in quasi tutte le tabelle (`EVENTO`, `TAVOLO`, `PARTECIPAZIONE`, `QUOTA_REGALO`, ...). Usare due codici fiscali allungherebbe ogni chiave esterna di 3–4 colonne. I due CF restano comunque `UNIQUE` con `CHECK (cf_coniuge1 < cf_coniuge2)` per evitare doppioni invertiti `(A,B)` / `(B,A)`.
- **Perché `LOCATION` ha chiave `(nome, indirizzo)`?**
  Per evitare collisioni tra strutture omonime situate in città o indirizzi diversi (es. due *"Castello X"* in province differenti).
- **Perché tenere `totale_raccolto` e `n_invitati_confermati` (ridondanze accettate) e scartare `totale_versato` e `posti_occupati`?**
  - `totale_raccolto` (`LISTA_NOZZE`): $-94{,}7\%$ accessi annui (`273.600 -> 14.400`).
  - `n_invitati_confermati` (`EVENTO`): $-92{,}8\%$ accessi annui (`312.800 -> 22.400`).
  - `totale_versato` (`INCARICO`): risparmio trascurabile (`1.400 -> 900`, solo 2,5 rate medie).
  - `posti_occupati` (`TAVOLO`): risparmio modesto (`48.000 -> 36.000`) e introdurrebbe contesa/lock concorrenti su due righe di `TAVOLO` ad ogni spostamento.
- **Altri attributi derivabili:** `CONTRATTO.saldo` (`CHECK`), `REGALO.stato` (trigger su `QUOTA_REGALO`), `RECENSIONE.stagione` (`CHECK` su `MONTH(data_evento)`).
- **Perché `ON UPDATE RESTRICT` su alcune FK?**
  MySQL 8 non consente `ON UPDATE CASCADE` su colonne coinvolte in un vincolo `CHECK` (errore `3823`). Conseguenza: la data di un evento già collegato a checklist/incarico/inviti non si modifica con un semplice `UPDATE`.
- **Come garantite `(1,N)` tra `EVENTO` e `LOCATION`?**
  Una FK impone *"esiste"*, non *"almeno uno"*. Lo garantisce l'operazione transazionale `OP-02`, che inserisce evento, assegnazione e location nella stessa transazione.
- **Si può cancellare un evento o un invitato con donazioni?**
  Se ci sono contratti o donazioni, il DBMS rifiuta (`ON DELETE RESTRICT`). Per gli eventi si usa `stato = 'annullato'`. Per gli invitati/partecipazioni, `RESTRICT` evita anche che una cancellazione a cascata in InnoDB salti i trigger delle ridondanze.
- **Concorrenza su `V-11` (capienza tavolo):**
  Senza lock, due operatori contemporanei potrebbero entrambi leggere `3/4` e inserire il quinto ospite. I trigger su `PARTECIPAZIONE` usano `SELECT capienza ... FROM TAVOLO ... FOR UPDATE` e `SELECT COUNT(*) ... LOCK IN SHARE MODE`, serializzando gli accessi sullo stesso tavolo.

---

## 3. Punti di Attenzione & Note Tecniche

- **Canone della location senza storico (`LOCATION.prezzo_affitto`):**
  `LOCATION.prezzo_affitto` rappresenta il canone attuale della struttura; se venisse modificato nel listino, `STAT-02` ricalcolerebbe il costo anche sugli eventi passati. È una semplificazione nota: per storicizzarlo basterebbe salvare `canone_concordato` direttamente su `SI_SVOLGE` (analogamente a quanto già fatto per `INCARICO.compenso_pattuito` rispetto a `PACCHETTO.prezzo_base`).
- **Vincoli non imposti dal DBMS (`V-9`, `V-18`):**
  - `V-9` (invitati ≤ capienza location): lasciato all'operatore per consentire casi leciti come riti civili in sale più piccole rispetto al ricevimento.
  - `V-18` (chiusura evento senza sospesi): lasciato a valutazione gestionale dell'agenzia.
- **Orari oltre la mezzanotte (`chk_ss_orari`):**
  `ora_fine > ora_inizio` non ammette fasce a cavallo della mezzanotte; per eventi serali si registra `23:59:00`.
- **Login applicativo:**
  Autenticazione dimostrativa per separare i profili (`Amministratore` vs `Operatore / Wedding Planner`), nascondendo Console SQL e Gestione Dati agli operatori.
