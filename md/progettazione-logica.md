# Progettazione Logica della Base di Dati: Wedding Planner
## Documentazione Tecnica e Metodologica (Capitolo 3 della Relazione)
**Corso di Basi di Dati — Università di Bologna (Prof.ssa Annalisa Franco)**

---

# 1. Introduzione Metodologica

La fase di **Progettazione Logica** ha l'obiettivo di tradurre lo Schema Concettuale (Entity-Relationship) arricchito dai vincoli di integrità in uno **Schema Relazionale** efficiente, normalizzato e direttamente implementabile su un Relational DBMS (MySQL 8.0).

Secondo la metodologia didattica del corso di Basi di Dati di UniBo, la progettazione logica si articola nelle seguenti fasi:
1. **Stima dei Volumi dei Dati:** Quantificazione dello spazio di memoria e del carico informativo a regime.
2. **Definizione della Tabella delle Operazioni e Stima delle Frequenze:** Censimento delle transazioni OLTP e delle query analitiche OLAP con frequenza d'accesso stimata.
3. **Schemi di Navigazione e Tabelle degli Accessi:** Valutazione analitica del costo computazionale (Lettura $L=1$, Scrittura $S=2$) per le operazioni critiche.
4. **Analisi Critica delle Ridondanze:** Studio quantitativo di convenienza per gli attributi derivabili.
5. **Raffinamento e Ristrutturazione dello Schema E/R:** Eliminazione delle gerarchie di generalizzazione IS-A, eliminazione degli identificatori esterni e partizione delle chiavi.
6. **Schema Relazionale Finale:** Definizione formale delle relazioni, delle chiavi primarie (PK) e dei vincoli di integrità referenziale (FK).
7. **Traduzione SQL delle Interrogazioni Statistiche:** Scrittura ed ottimizzazione delle 8 query analitiche del dominio.

---

# 2. Stima dei Volumi dei Dati

Si assume uno scenario operativo realistico per un'agenzia di Wedding Planning consolidata, attiva sul mercato da **5 anni**, con un trend costante di circa **40 matrimoni organizzati all'anno** (200 eventi complessivi nello storico).

### Tabella 1: Volume Stimato per le Entità

| Concetto / Entità | Tipologia Entità | Volume Stimato (Tuple) | Motivazione e Criteri di Stima |
| :--- | :--- | :--- | :--- |
| **`PERSONA`** | Forte (Radice IS-A) | **26.000** | Somma di Coniugi (500), Dipendenti (10), Invitati unici (25.490). |
| **`CONIUGE`** | Specializzazione di Persona | **500** | 250 coppie registrate (2 coniugi neutri per coppia). |
| **`COPPIA`** | Forte | **250** | 200 coppie con evento completato + 50 coppie in fase di pianificazione/trattativa. |
| **`DIPENDENTE`** | Specializzazione di Persona | **10** | Staff aziendale (3 Senior Planner, 4 Assistenti, 2 Coordinatori on-site, 1 Amministrativo). |
| **`RUOLO`** | Forte | **4** | Mansioni aziendali standard codificate. |
| **`RICOPRE`** | Reificazione ($N:M$) | **16** | Media di 1.6 ruoli abilitati per ciascun dipendente. |
| **`MOTIVO_ASSENZA`** | Forte | **8** | Categorie codificate (Ferie, Malattia, Congedo, Maternità, Permesso, Dimissioni, ecc.). |
| **`ASSENZA`** | Debole da Dipendente | **400** | Storico assenze/indisponibilità (circa 8 periodi/anno per dipendente in 5 anni). |
| **`ASSEGNAZIONE`** | Reificazione ($N:M$) | **400** | Storico assegnazioni staff-evento con ruolo ricoperto. |
| **`TIPO_CERIMONIA`** | Forte | **6** | Tipologie di rito (Civile, Religioso, Simbolico, All'aperto, ecc.). |
| **`EVENTO`** | Debole da Coppia | **200** | 200 matrimoni pianificati o completati (40 eventi/anno in 5 anni). |
| **`LOCATION`** | Forte | **25** | Strutture ricettive convenzionate (ville, castelli, chiese, agriturismi). |
| **`SI_SVOLGE`** | Reificazione ($N:M$) | **400** | Media di 2 location utilizzate per ciascun evento (con `ora_inizio`, `ora_fine`, `uso`). |
| **`TAVOLO`** | Debole da Evento | **2.400** | Media di 12 tavoli per evento (capienza media 10-12 persone). |
| **`PACCHETTO`** | Forte | **4** | Pacchetti di servizio offerti dall'agenzia (Full, Partial, Day-Of, Luxury). |
| **`INCLUDE`** | Reificazione ($N:M$) | **20** | Categorie fornitori incluse nei pacchetti. |
| **`INCARICO`** | Debole (1:1 Evento) | **200** | Mandato contrattuale coppia-agenzia per evento. |
| **`PAGAMENTO`** | Debole da Incarico | **500** | Media di 2.5 rate/versamenti (acconto, intermedio, saldo) per incarico. |
| **`BOMBONIERA`** | Forte | **12** | Tipologie di dono codificate nel catalogo di agenzia (testimoni, genitori, ospiti standard). |
| **`CATEGORIA_FORNITORE`** | Forte | **8** | Categorie merceologiche (Catering, Foto/Video, Fiori, Musica, Trasporti, Abiti, Cake, Celebrante). |
| **`FORNITORE`** | Forte | **60** | Fornitori partner convenzionati (circa 7-8 partner per categoria). |
| **`COLLABORAZIONE`** | Debole da Fornitore | **120** | Storico contratti di convenzione (rinnovati ogni 2-3 anni). |
| **`PREVENTIVO`** | Debole (1:N Evento) | **1.200** | Media di 6 preventivi richiesti a fornitori diversi per ogni matrimonio. |
| **`CONTRATTO`** | Debole (1:1 da Prev.) | **600** | Circa il 50% dei preventivi viene accettato (media di 3 contratti fornitore per evento). |
| **`ATTIVITA_TIMELINE`** | Debole da Evento | **2.400** | Media di 12 momenti orari per scaletta nella giornata del matrimonio. |
| **`TEMPLATE_CHECKLIST`** | Forte | **6** | Modelli standard predefiniti associati a `TIPO_CERIMONIA`. |
| **`VOCE_CHECKLIST`** | Debole da Template | **180** | Media di 30 attività standard codificate in ciascun template. |
| **`ATTIVITA_CHECKLIST`** | Debole da Evento | **6.000** | Media di 30 compiti operativi per ciascun matrimonio (derivati da template + personalizzati). |
| **`LISTA_NOZZE`** | Debole (1:1 Evento) | **200** | Esattamente 1 registro doni per evento. |
| **`REGALO`** | Debole da Lista Nozze | **1.600** | Media di 8 articoli o quote desiderate inserite per lista nozze. |
| **`INVITATO`** | Specializzazione di Persona | **25.000** | Anagrafica complessiva degli ospiti (alcuni invitati a più di un matrimonio). |
| **`PARTECIPAZIONE`** | Reificazione ($N:M$) | **25.500** | Media di ~127 invitati per matrimonio; alcuni ospiti ricorrenti partecipano a più nozze. |
| **`QUOTA_REGALO`** | Reificazione ($N:M$) | **10.000** | Circa 50 versamenti/donazioni per matrimonio da parte di invitati (confermati o rifiutati). |
| **`COMUNICAZIONE`** | Debole da Coppia | **3.000** | Media di 12 comunicazioni/messaggi formali archiviati per coppia. |
| **`APPUNTAMENTO`** | Debole da Coppia | **1.250** | Media di 5 incontri di consulenza (di persona o videocall) per coppia. |
| **`RECENSIONE`** | Debole (1:1 Evento) | **180** | Rilasciata da circa il 90% delle coppie con evento completato (180 su 200). |
| **`FOTO`** | Debole da Evento | **1.800** | Media di 10 fotografie ad alta risoluzione selezionate per portfolio per ciascun matrimonio. |

---

# 3. Tabella delle Operazioni e Stima delle Frequenze

Classifichiamo le operazioni in:
- **I = Interattive / OLTP:** Operazioni frequenti di lettura/scrittura a supporto del lavoro giornaliero.
- **B = Batch / OLAP:** Interrogazioni analitiche direzionali aggregate, eseguite periodicamente (settimanalmente, mensilmente o annualmente).

| Codice | Descrizione dell'Operazione | Tipo | Frequenza Stimata ($F$) |
| :--- | :--- | :---: | :--- |
| **OP-01** | Registrazione di una nuova coppia con due coniugi e assegnazione del wedding planner | I | 2 / mese (24 / anno) |
| **OP-02** | Creazione evento con budget e assegnazione location con fasce orarie | I | 2 / mese (24 / anno) |
| **OP-03** | Istanziazione automatica della checklist dell'evento a partire dal template del rito | I | 2 / mese (24 / anno) |
| **OP-04** | Inserimento nuovo fornitore nel catalogo e associazione alla categoria | I | 1 / mese (12 / anno) |
| **OP-05** | Richiesta preventivo a un fornitore per un determinato evento | I | 20 / mese (240 / anno) |
| **OP-06** | Accettazione preventivo con stipula contratto fornitore e registrazione acconto | I | 10 / mese (120 / anno) |
| **OP-07** | Inserimento invitato e registrazione partecipazione (RSVP, allergie, menù) | I | 200 / mese (2.400 / anno) |
| **OP-08** | Aggiornamento stato conferma partecipazione e assegnazione posto al tavolo | I | 100 / mese (1.200 / anno) |
| **OP-09** | Inserimento nuova voce regalo nella lista nozze | I | 30 / mese (360 / anno) |
| **OP-10** | Registrazione donazione/quota regalo da parte di un invitato con messaggio auguri | I | 150 / mese (1.800 / anno) |
| **OP-11** | Chiusura task della checklist con registrazione della data completamento effettiva | I | 100 / mese (1.200 / anno) |
| **OP-12** | Inserimento attività nella timeline di regia oraria con responsabile | I | 40 / mese (480 / anno) |
| **OP-13** | Inserimento recensione della coppia e foto a portfolio ad evento concluso | I | 3 / mese (36 / anno) |
| **STAT-01**| Analisi fornitori maggiormente contrattualizzati per categoria e spesa media nell'ultimo anno | B | 1 / mese (12 / anno) |
| **STAT-02**| Monitoraggio scostamento budget (Variance Analysis) per tutti gli eventi attivi | B | 4 / mese (48 / anno, settimanale) |
| **STAT-03**| Tasso di conversione commerciale (preventivi -> contratti) per ciascun fornitore | B | 1 / mese (12 / anno) |
| **STAT-04**| Produttività wedding planner: numero eventi gestiti con successo e gradimento medio | B | 1 / mese (12 / anno) |
| **STAT-05**| Benchmark di costo medio, invitati effettivi e soddisfazione per tipologia di cerimonia | B | 2 / anno |
| **STAT-06**| Frequenza d'uso, tasso occupazione e spesa media per ciascuna location | B | 4 / anno (trimestrale) |
| **STAT-07**| Monitoraggio criticità e percentuale attività in ritardo per fase e rito della checklist | B | 4 / mese (48 / anno, settimanale) |
| **STAT-08**| Tracciamento ospiti ricorrenti e totale quote complessive donate nelle liste nozze | B | 2 / mese (24 / anno) |

---

# 4. Schemi di Navigazione e Tabelle degli Accessi

Secondo la metrica formale UniBo:
- **Accesso in Lettura ($L$):** costo = **$1$** per ogni tupla esaminata.
- **Accesso in Scrittura ($S$):** costo = **$2$** per ogni tupla inserita, modificata o eliminata.
- **Costo Totale per Operazione:** $\text{Costo Singolo} = \sum (\text{Accessi } L \times 1) + \sum (\text{Accessi } S \times 2)$.
- **Costo Annuo Ponderato:** $\text{Costo Annuo} = \text{Costo Singolo} \times F_{\text{anno}}$.

Di seguito analizziamo dettagliatamente **4 operazioni chiave** altamente rappresentative (2 transazionali ad alta frequenza e 2 query analitiche complesse).

---

### Operazione 1: OP-08 — Conferma Partecipazione e Assegnazione al Tavolo
* **Descrizione:** Dato un invitato (tramite Codice Fiscale) e un evento, si aggiorna la partecipazione impostando lo stato su `'CONFERMATO'`, si verifica la capienza residua del tavolo designato e si assegna l'ospite al tavolo.
* **Frequenza:** $F = 1.200 \text{ volte/anno}$.

#### Schema di Navigazione:
```
[ PARTECIPAZIONE ] (Lettura riga specifica)
        |
        v
    [ TAVOLO ] (Lettura capienza tavolo)
        |
        v
[ PARTECIPAZIONE ] (Conteggio partecipanti già seduti allo stesso tavolo)
        |
        v
[ PARTECIPAZIONE ] (Scrittura aggiornamento: stato='CONFERMATO', tavolo_nome_numero=...)
```

#### Tabella degli Accessi OP-08:

| Entità / Relazione | Tipo Accesso | Accessi per Esecuzione | Costo Unitario | Costo Parziale | Note |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `PARTECIPAZIONE` | L | 1 | 1 | 1 | Lettura tupla dell'ospite per l'evento |
| `TAVOLO` | L | 1 | 1 | 1 | Lettura capienza massima del tavolo prescelto |
| `PARTECIPAZIONE` | L | 10 | 1 | 10 | Lettura ospiti già assegnati a quel tavolo (media 10) |
| `PARTECIPAZIONE` | S | 1 | 2 | 2 | Scrittura aggiornamento (stato confermato + tavolo) |
| **Totale Singolo** | | | | **14** | |
| **Totale Annuo** | | | | **16.800** | $14 \times 1.200 \text{ esecuzioni/anno}$ |

---

### Operazione 2: OP-10 — Registrazione Quota Regalo da Parte di un Invitato
* **Descrizione:** Un ospite versa una donazione/quota per l'evento. Il sistema verifica che sia un invitato dell'evento, registra la transazione monetaria e, se la quota è destinata a un regalo specifico della lista nozze, verifica che non ecceda il prezzo residuo del regalo.
* **Frequenza:** $F = 1.800 \text{ volte/anno}$.

#### Schema di Navigazione:
```
   [ INVITATO ] (Verifica esistenza anagrafica)
        |
        v
[ PARTECIPAZIONE ] (Verifica invito all'evento)
        |
        v
    [ REGALO ] (Opzionale: lettura prezzo se specificato)
        |
        v
[ QUOTA_REGALO ] (Lettura quote già versate per quel regalo)
        |
        v
[ QUOTA_REGALO ] (Scrittura inserimento nuova tupla)
```

#### Tabella degli Accessi OP-10:

| Entità / Relazione | Tipo Accesso | Accessi per Esecuzione | Costo Unitario | Costo Parziale | Note |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `INVITATO` | L | 1 | 1 | 1 | Controllo esistenza dell'ospite |
| `PARTECIPAZIONE` | L | 1 | 1 | 1 | Verifica che l'ospite sia invitato a questo evento |
| `REGALO` | L | 1 | 1 | 1 | Lettura prezzo del bene (se regalo specifico) |
| `QUOTA_REGALO` | L | 6 | 1 | 6 | Lettura quote precedenti su quel regalo (media 6) |
| `QUOTA_REGALO` | S | 1 | 2 | 2 | Inserimento della nuova donazione |
| **Totale Singolo** | | | | **11** | |
| **Totale Annuo** | | | | **19.800** | $11 \times 1.800 \text{ esecuzioni/anno}$ |

---

### Operazione 3: STAT-02 — Monitoraggio Scostamento Budget (Variance Analysis)
* **Descrizione:** Per tutti gli eventi attualmente attivi (in fase di pianificazione, circa 40 contemporaneamente), calcola il budget approvato e somma tutti gli importi definitivi dei contratti fornitore confermati, calcolando la percentuale di scostamento.
* **Frequenza:** Eseguita settimanalmente dai planner e dalla direzione: $F = 48 \text{ volte/anno}$.

#### Schema di Navigazione:
```
[ EVENTO ] (Filtro eventi con stato='in_pianificazione')
    |
    +---(N:M)---> [ SI_SVOLGE ] ---> [ LOCATION ] (Somma prezzo_affitto)
    |
    v (1:N)
[ PREVENTIVO ] (Join preventivi dell'evento)
    |
    v (1:1)
[ CONTRATTO ] (Join contratti stipulati e somma importo_definitivo)
```

#### Tabella degli Accessi STAT-02:

| Entità / Relazione | Tipo Accesso | Accessi per Esecuzione | Costo Unitario | Costo Parziale | Note |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `EVENTO` | L | 40 | 1 | 40 | Scansione 40 eventi attivi in pianificazione |
| `PREVENTIVO` | L | 240 | 1 | 240 | Media di 6 preventivi richiesti per evento ($40 \times 6$) |
| `CONTRATTO` | L | 120 | 1 | 120 | Media di 3 contratti confermati per evento ($40 \times 3$) |
| `SI_SVOLGE` | L | 80 | 1 | 80 | Media di 2 location utilizzate per evento ($40 \times 2$) |
| `LOCATION` | L | 80 | 1 | 80 | Lettura `prezzo_affitto` di ciascuna location |
| **Totale Singolo** | | | | **560** | |
| **Totale Annuo** | | | | **26.880** | $560 \times 48 \text{ esecuzioni/anno}$ |

---

### Operazione 4: STAT-08 — Tracciamento Ospiti Ricorrenti e Generosità Quote
* **Descrizione:** Individua gli invitati che hanno preso parte a più di un matrimonio organizzato dall'agenzia ($\text{COUNT}(\text{DISTINCT Evento}) > 1$), calcolando per ciascuno il numero totale di partecipazioni e la somma complessiva delle quote versate in tutte le liste nozze.
* **Frequenza:** $F = 24 \text{ volte/anno}$ (due volte al mese).

#### Schema di Navigazione:
```
[ INVITATO ] (Scansione invitati con partecipazioni)
    |
    v
[ PARTECIPAZIONE ] (Raggruppamento per codice_fiscale, filtro HAVING COUNT > 1)
    |
    v
[ QUOTA_REGALO ] (Aggregazione quote versate dall'invitato)
```

#### Tabella degli Accessi STAT-08:

| Entità / Relazione | Tipo Accesso | Accessi per Esecuzione | Costo Unitario | Costo Parziale | Note |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `INVITATO` | L | 25.000 | 1 | 25.000 | Scansione anagrafica ospiti (tramite indice su CF) |
| `PARTECIPAZIONE` | L | 25.500 | 1 | 25.500 | Conteggio eventi distinti per ospite |
| `QUOTA_REGALO` | L | 2.500 | 1 | 2.500 | Lettura quote versate dagli ospiti ricorrenti (~500 ospiti $\times$ 5 quote) |
| **Totale Singolo** | | | | **53.000** | |
| **Totale Annuo** | | | | **1.272.000** | $53.000 \times 24 \text{ esecuzioni/anno}$ |

---

# 5. Analisi Critica delle Ridondanze

Uno dei requisiti fondanti della Progettazione Logica secondo la scuola UniBo è la valutazione formale e quantitativa delle ridondanze.

Studiamo il candidato principale di ridondanza: l'attributo **`totale_raccolto`** nell'entità **`LISTA_NOZZE`**.

### Definizione della Ridondanza
- **Dato derivabile:** `LISTA_NOZZE.totale_raccolto` è matematicamente equivalente a:
  $$\\text{TotaleRaccolto} = \\sum_{q \\in \\text{QUOTA\\_REGALO per questo evento}} q.\\text{importo}$$
- **Confronto tra due alternative progettuali:**
  - **Schema $S_1$ (Senza Ridondanza):** L'attributo `totale_raccolto` viene eliminato dalla relazione `LISTA_NOZZE`. Ogni volta che l'informazione è richiesta (apertura pagina evento, dashboard coppia, resoconto planner), si calcola a runtime con una query `SUM`.
  - **Schema $S_2$ (Con Ridondanza):** L'attributo `totale_raccolto` viene mantenuto fisicamente in `LISTA_NOZZE` e aggiornato incrementalmente ad ogni nuovo versamento registrato in `QUOTA_REGALO`.

### Operazioni Impattate
1. **$OP_A$: Registrazione di una nuova quota regalo (`OP-10`).**
   - Frequenza: $F_A = 1.800 \text{ volte/anno}$.
2. **$OP_B$: Visualizzazione del riepilogo lista nozze (Dashboard Sposi / Portale Invitati / Scheda Evento Planner).**
   - Eseguita ogni volta che gli sposi controllano i doni, un invitato visita la lista o il planner verifica lo stato: stimata in $15 \text{ visualizzazioni/giorno} = 5.400 \text{ volte/anno}$.
   - Frequenza: $F_B = 5.400 \text{ volte/anno}$.

---

### Calcolo Comparativo dei Costi

#### 1. Analisi di $OP_A$ (Registrazione Quota)
- **In Schema $S_1$ (Senza Ridondanza):**
  - Si inserisce la tupla in `QUOTA_REGALO`: $1 \text{ scrittura } = 2$.
  - Costo singola esecuzione: $2$.
  - Costo annuo: $2 \times 1.800 = \mathbf{3.600}$.
- **In Schema $S_2$ (Con Ridondanza):**
  - Si inserisce la tupla in `QUOTA_REGALO`: $1 \text{ scrittura } = 2$.
  - Si legge la tupla `LISTA_NOZZE`: $1 \text{ lettura } = 1$.
  - Si aggiorna l'accumulatore `totale_raccolto` in `LISTA_NOZZE`: $1 \text{ scrittura } = 2$.
  - Costo singola esecuzione: $2 + 1 + 2 = 5$.
  - Costo annuo: $5 \times 1.800 = \mathbf{9.000}$.

#### 2. Analisi di $OP_B$ (Visualizzazione Riepilogo Lista Nozze)
Si consideri un evento medio con $50$ donazioni registrate in `QUOTA_REGALO`.
- **In Schema $S_1$ (Senza Ridondanza):**
  - Si deve scansionare e sommare l'importo di tutte le 50 tuple in `QUOTA_REGALO`: $50 \text{ letture } = 50$.
  - Costo singola esecuzione: $50$.
  - Costo annuo: $50 \times 5.400 = \mathbf{270.000}$.
- **In Schema $S_2$ (Con Ridondanza):**
  - Si legge direttamente la singola tupla in `LISTA_NOZZE` accedendo all'attributo pre-calcolato: $1 \text{ lettura } = 1$.
  - Costo singola esecuzione: $1$.
  - Costo annuo: $1 \times 5.400 = \mathbf{5.400}$.

---

### Bilancio Complessivo e Decisione Progettuale

| Schema Considerato | Costo Annuo $OP_A$ (Scrittura) | Costo Annuo $OP_B$ (Lettura) | Costo Annuo Totale |
| :--- | :---: | :---: | :---: |
| **Schema $S_1$ (Senza Ridondanza)** | 3.600 | 270.000 | **273.600** |
| **Schema $S_2$ (Con Ridondanza)** | 9.000 | 5.400 | **14.400** |

$$\\Delta \\text{Costo} = 273.600 - 14.400 = \\mathbf{+259.200 \\text{ accessi risparmiati all'anno}}$$

> **Verdetto Formale:** 
> L'analisi quantitativa dimostra inequivocabilmente che **mantenere la ridondanza `totale_raccolto` in `LISTA_NOZZE` è altamente conveniente**, riducendo il costo computazionale annuo del **94.7%** a fronte di un modesto overhead di scrittura (gestibile tramite Trigger SQL `AFTER INSERT ON QUOTA_REGALO`).

---

### Ridondanza 2: Attributo `n_invitati_confermati` in `EVENTO` (Candidato ACCETTATO)

- **Dato derivabile:** Numero di invitati con conferma di partecipazione per l'evento:
  $$\text{n\_invitati\_confermati} = \text{COUNT}(p \in \text{PARTECIPAZIONE} : p.\text{stato} = \text{'CONFERMATO'})$$
- **Operazioni impattate:**
  - $OP_C$ (Scrittura): Conferma RSVP da parte di un invitato (`OP-08`, $F_C = 1.200 \text{ volte/anno}$).
  - $OP_D$ (Lettura): Consultazione scheda evento, reportistica catering e controllo capienza location ($F_D = 2.400 \text{ volte/anno}$).

#### Calcolo Comparativo dei Costi:
- **Schema Senza Ridondanza ($S_1$):**
  - Scrittura ($OP_C$): aggiornamento in `PARTECIPAZIONE` ($1 \text{ scrittura } = 2$). Costo annuo: $2 \times 1.200 = \mathbf{2.400}$.
  - Lettura ($OP_D$): per un evento medio con 127 invitati, occorre scansionare e filtrare tutte le 127 tuple di `PARTECIPAZIONE`: $127 \text{ letture } = 127$. Costo annuo: $127 \times 2.400 = \mathbf{304.800}$.
  - **Costo Annuo Totale $S_1$:** $2.400 + 304.800 = \mathbf{307.200}$.
- **Schema Con Ridondanza ($S_2$):**
  - Scrittura ($OP_C$): aggiornamento `PARTECIPAZIONE` ($2$) + lettura `EVENTO` ($1$) + aggiornamento contatore `EVENTO` ($2$) = $5$. Costo annuo: $5 \times 1.200 = \mathbf{6.000}$.
  - Lettura ($OP_D$): lettura diretta dell'attributo pre-calcolato in `EVENTO` ($1 \text{ lettura } = 1$). Costo annuo: $1 \times 2.400 = \mathbf{2.400}$.
  - **Costo Annuo Totale $S_2$:** $6.000 + 2.400 = \mathbf{8.400}$.

| Schema | Costo Scrittura ($OP_C$) | Costo Lettura ($OP_D$) | Costo Totale Annuo |
| :--- | :---: | :---: | :---: |
| **Senza Ridondanza ($S_1$)** | 2.400 | 304.800 | **307.200** |
| **Con Ridondanza ($S_2$)** | 6.000 | 2.400 | **8.400** |

$$\Delta \text{Costo} = 307.200 - 8.400 = \mathbf{+298.800 \text{ accessi risparmiati all'anno (-97.3\%)}}$$

> **Decisione Formale: ACCETTATA.**
> L'abbattimento del 97.3\% dei costi di accesso in lettura rende la ridondanza estremamente conveniente; il contatore è mantenuto sincronizzato tramite trigger su `PARTECIPAZIONE`.

---

### Ridondanza 3: Attributo `totale_versato` in `INCARICO` (Candidato SCARTATO)

- **Dato derivabile:** $\text{TotaleVersato} = \sum_{p \in \text{PAGAMENTO}(i)} p.\text{importo}$.
- **Operazioni impattate:**
  - $OP_E$ (Scrittura): Registrazione rata pagamento coppia ($F_E = 500 \text{ volte/anno}$, media 2.5 rate per incarico).
  - $OP_F$ (Lettura): Verifica saldo residuo incarico ($F_F = 400 \text{ volte/anno}$).

#### Calcolo Comparativo dei Costi:
- **Senza Ridondanza ($S_1$):** Scrittura $2 \times 500 = 1.000$; Lettura $3 \times 400 = 1.200$. Totale $S_1 = \mathbf{2.200}$.
- **Con Ridondanza ($S_2$):** Scrittura $(2+1+2) \times 500 = 2.500$; Lettura $1 \times 400 = 400$. Totale $S_2 = \mathbf{2.900}$.

> **Decisione Formale: SCARTATA.**
> Poiché ciascun incarico prevede in media solo 2--3 pagamenti, mantenere la ridondanza risulta svantaggioso persino dal punto di vista puramente aritmetico ($2.900 > 2.200$).

---

### Ridondanza 4: Attributo `posti_occupati` in `TAVOLO` (Candidato SCARTATO)

- **Dato derivabile:** $\text{PostiOccupati} = \text{COUNT}(p \in \text{PARTECIPAZIONE} : p.\text{tavolo\_nome\_numero} = \text{tavolo})$.
- **Operazioni impattate:**
  - $OP_E$ (Scrittura): Assegnazione o spostamento ospite al tavolo (`OP-08`, $F = 1.200 \text{ volte/anno}$).
  - $OP_F$ (Lettura): Visualizzazione mappa tavoli e saturazione nella GUI ($F = 1.200 \text{ volte/anno}$).

#### Calcolo Comparativo dei Costi:
- **Senza Ridondanza ($S_1$):**
  - Scrittura: aggiornamento di `PARTECIPAZIONE` ($2$). Costo annuo: $2 \times 1.200 = 2.400$.
  - Lettura: un tavolo ospita in media $10$ persone. La scansione delle 10 tuple partecipanti via indice primario costa $10 \text{ accessi } L$. Costo annuo: $10 \times 1.200 = 12.000$.
  - Totale $S_1$: $2.400 + 12.000 = \mathbf{14.400}$.
- **Con Ridondanza ($S_2$):**
  - Scrittura: aggiornamento `PARTECIPAZIONE` ($2$) + lettura vecchio tavolo ($1$) + decremento vecchio tavolo ($2$) + lettura nuovo tavolo ($1$) + incremento nuovo tavolo ($2$) = $8$. Costo annuo: $8 \times 1.200 = 9.600$.
  - Lettura: lettura singola riga `TAVOLO` ($1$). Costo annuo: $1 \times 1.200 = 1.200$.
  - Totale $S_2$: $9.600 + 1.200 = \mathbf{10.800}$.

> **Decisione Formale: SCARTATA.**
> Il risparmio annuo ($3.600$ accessi) è marginale e non giustifica l'introduzione di **colli di bottiglia di concorrenza** (row-lock su `TAVOLO`) durante le sessioni intensive di assegnazione posti da parte del Wedding Planner, dove più operatori potrebbero assegnare contemporaneamente ospiti a tavoli diversi.

---

### Ridondanza 4: Flag `completato` in `REGALO` (Candidato ACCETTATO)

- **Dato derivabile:** Flag `CHAR(1)` che vale `'S'` se la somma delle quote versate copre o supera il prezzo del bene ($\sum q.\text{importo} \ge r.\text{prezzo}$), altrimenti `'N'`.
- **Operazioni impattate:**
  - $OP_G$ (Scrittura): Registrazione quota regalo (`OP-10`, $F = 1.800 \text{ volte/anno}$).
  - $OP_H$ (Lettura): Consultazione catalogo regali aperti da parte degli invitati e filtro donazioni disponibili ($F = 5.400 \text{ volte/anno}$).

#### Calcolo Comparativo dei Costi:
- **Senza Ridondanza ($S_1$):**
  - Scrittura: inserimento in `QUOTA_REGALO` ($2$). Costo: $2 \times 1.800 = 3.600$.
  - Lettura: per filtrare i regali completati, occorre eseguire un'aggregazione `LEFT JOIN` e `HAVING` tra `REGALO` (8 articoli) e tutte le `QUOTA_REGALO` (50 quote). Costo per lettura $\approx 58$. Costo annuo: $58 \times 5.400 = 313.200$.
  - Totale $S_1$: $3.600 + 313.200 = \mathbf{316.800}$.
- **Con Ridondanza ($S_2$):**
  - Scrittura: inserimento `QUOTA_REGALO` ($2$) + verifica condizione e aggiornamento flag in `REGALO` solo se saturato (in media 1 volta su 6 quote = 0.17 scritture): $2 + (0.17 \times 2) = 2.34$. Costo annuo: $2.34 \times 1.800 = 4.212$.
  - Lettura: scansione diretta della tabella `REGALO` con condizione `WHERE completato = 'N'` (8 letture indicizzate). Costo annuo: $8 \times 5.400 = 43.200$.
  - Totale $S_2$: $4.212 + 43.200 = \mathbf{47.412}$.

$$\Delta \text{Costo} = 316.800 - 47.412 = \mathbf{+269.388 \text{ accessi risparmiati all'anno (-85.0\%)}}$$

> **Decisione Formale: ACCETTATA.**
> Mantenere il flag `completato` garantisce un abbattimento straordinario del carico di query analitiche durante la navigazione web/mobile della lista nozze da parte degli ospiti, ed è manutenuto in modo del tutto trasparente dal trigger `trg_quota_aggiorna_totale`.

---

# 6. Raffinamento e Ristrutturazione dello Schema E/R

Per consentire la traduzione nel modello relazionale, lo schema E/R concettuale viene ristrutturato affrontando:
1. Eliminazione delle gerarchie di specializzazione (IS-A).
2. Eliminazione degli identificatori esterni (entità deboli).
3. Normalizzazione e scelta delle chiavi primarie.

---

### 6.1 Eliminazione delle Gerarchie di Generalizzazione (IS-A)

Nello schema concettuale è presente la gerarchia totale e sovrapposta $(t, o)$ facente capo all'entità radice **`PERSONA`**, specializzata in **`CONIUGE`**, **`DIPENDENTE`** e **`INVITATO`**:

```
                        +-------------------+
                        |      PERSONA      |
                        +-------------------+
                          ^       ^       ^
                   (IS-A) |       |       | (IS-A)
        +-----------------+       |       +-----------------+
        |                         |                         |
+--------------+          +--------------+          +--------------+
|  DIPENDENTE  |          |   CONIUGE    |          |   INVITATO   |
+--------------+          +--------------+          +--------------+
```

Valutiamo la strategia di ristrutturazione caso per caso in base agli accessi:

1. **Collasso verso l'alto per `CONIUGE`:** `CONIUGE` è privo di attributi propri e partecipa unicamente a `coniuge_1` e `coniuge_2` verso `COPPIA`. Viene quindi collassato in `PERSONA`, e `COPPIA` referenzia direttamente `PERSONA` tramite `cf_coniuge1` e `cf_coniuge2` (con vincolo `cf_coniuge1 < cf_coniuge2`).
2. **Sostituzione con associazione per `DIPENDENTE` e `INVITATO` (Scelta Adottata):**
   - `PERSONA`: anagrafica generale con chiave primaria `codice_fiscale`.
   - `DIPENDENTE`: identificata da `codice_fiscale` (PK e FK verso `PERSONA`), contenente gli attributi esclusivi del personale (`data_assunzione`, `data_fine_rapporto`).
   - `INVITATO`: identificata da `codice_fiscale` (PK e FK verso `PERSONA`), contenente l'attributo proprio `fascia_eta`.
   - *Vantaggi:* Zero campi `NULL`, integrità referenziale nativa, nessuna duplicazione e supporto perfetto ai casi reali in cui un membro dello staff sia invitato come ospite o sia coniuge ad un evento.

---

### 6.2 Eliminazione degli Identificatori Esterni (Entità Deboli)

Nel passaggio al modello relazionale, ogni entità debole assorbe la chiave primaria dell'entità dominante:

1. **`EVENTO`:** Dominata da `COPPIA` $\rightarrow$ $\text{PK} = \{\underline{\text{username\_coppia}, \text{data}}\}$ (con `username` scelto come PK sintetica naturale di `COPPIA` e $(\text{cf\_coniuge1}, \text{cf\_coniuge2})$ chiave alternativa `UNIQUE`).
2. **`INCARICO`, `LISTA_NOZZE`, `RECENSIONE`:** In relazione 1:1 con `EVENTO` $\rightarrow$ Assorbono la chiave identica dell'evento: $\text{PK} = \{\underline{\text{username\_coppia}, \text{data\_evento}}\}$.
3. **`TAVOLO`:** Debole da `EVENTO` $\rightarrow$ $\text{PK} = \{\underline{\text{username\_coppia}, \text{data\_evento}, \text{nome}}\}$.
4. **`ATTIVITA_TIMELINE`:** Debole da `EVENTO` $\rightarrow$ $\text{PK} = \{\underline{\text{username\_coppia}, \text{data\_evento}, \text{orario\_previsto}, \text{titolo}}\}$.
5. **`ATTIVITA_CHECKLIST`:** Debole da `EVENTO` $\rightarrow$ $\text{PK} = \{\underline{\text{username\_coppia}, \text{data\_evento}, \text{titolo}}\}$.
6. **`REGALO`:** Debole da `LISTA_NOZZE` $\rightarrow$ $\text{PK} = \{\underline{\text{username\_coppia}, \text{data\_evento}, \text{nome}}\}$.
7. **`QUOTA_REGALO`:** Debole da `PARTECIPAZIONE` $\rightarrow$ $\text{PK} = \{\underline{\text{codice\_fiscale}, \text{username\_coppia}, \text{data\_evento}, \text{data\_prenotazione}}\}$.
8. **`PREVENTIVO`:** Debole da `FORNITORE` con riferimento a `EVENTO` $\rightarrow$ $\text{PK} = \{\underline{\text{fornitore\_piva}, \text{numero}}\}$ con FK verso `EVENTO`.
9. **`CONTRATTO`:** In relazione 1:1 identificante da `PREVENTIVO` accettato $\rightarrow$ $\text{PK} = \{\underline{\text{fornitore\_piva}, \text{numero\_preventivo}}\}$.
10. **`ASSENZA`:** Debole da `DIPENDENTE` $\rightarrow$ $\text{PK} = \{\underline{\text{dipendente\_cf}, \text{data\_inizio}}\}$.
11. **`PAGAMENTO`:** Debole da `INCARICO` $\rightarrow$ $\text{PK} = \{\underline{\text{username\_coppia}, \text{data\_evento}, \text{data}}\}$.
12. **`FOTO`:** Debole da `EVENTO` $\rightarrow$ $\text{PK} = \{\underline{\text{username\_coppia}, \text{data\_evento}, \text{percorso\_file}}\}$.
13. **`VOCE_CHECKLIST`:** Debole da `TEMPLATE_CHECKLIST` $\rightarrow$ $\text{PK} = \{\underline{\text{nome\_template}, \text{titolo}}\}$.

### 6.3 Eliminazione di Attributi Composti, Multivalore e Scelta delle Chiavi

1. **Attributo composto `LOCATION.indirizzo`:** Appiattito nei campi atomici (`via`, `civico`, `citta`, `cap`) o in un attributo stringa normalizzato `indirizzo`.
2. **Attributi multivalore (`allergie`, `servizi_inclusi`, `allegati`, `tag_stile`):** Normalizzati in 1NF tramite tabelle dedicate o campi strutturati dove non oggetto di ricerca atomica.
3. **Scelta chiave primaria di `COPPIA`:** Nel concettuale `COPPIA` è identificata esternamente da $(\text{coniuge\_1}, \text{coniuge\_2})$ ($2 \times 16 = 32$ caratteri). Per evitare la propagazione di chiavi esterne a 3--4 colonne su tutte le entità deboli (`EVENTO`, `TAVOLO`, `PARTECIPAZIONE`, `QUOTA_REGALO`), si adotta l'identificatore naturale sintetico `username` come **Primary Key** di `COPPIA`, mantenendo $(\text{cf\_coniuge1}, \text{cf\_coniuge2})$ come chiave alternativa `UNIQUE` con `cf_coniuge1 < cf_coniuge2`.

---

# 7. Schema Relazionale Finale

Di seguito viene formalizzato lo schema logico relazionale finale in notazione accademica. 
- La **chiave primaria (PK)** è indicata con sottolineatura continua: $\underline{\text{attributo}}$.
- Le **chiavi esterne (FK)** sono annotate con asterisco o specificate esplicitamente a pedice.

---

### 1. Modulo Anagrafico e Personale
1. $\text{PERSONA}(\underline{\text{codice\_fiscale}}, \text{nome}, \text{cognome}, \text{email}, \text{telefono})$
2. $\text{DIPENDENTE}(\underline{\text{codice\_fiscale}}^*, \text{data\_assunzione}, \text{data\_fine\_rapporto})$  
   *FK: $\text{codice\_fiscale} \rightarrow \text{PERSONA}$*
3. $\text{RUOLO}(\underline{\text{nome}}, \text{descrizione}, \text{max\_eventi\_contemporanei})$
4. $\text{RICOPRE}(\underline{\text{dipendente\_cf}}^*, \underline{\text{nome\_ruolo}}^*)$  
   *FK: $\text{dipendente\_cf} \rightarrow \text{DIPENDENTE}$, $\text{nome\_ruolo} \rightarrow \text{RUOLO}$*
5. $\text{MOTIVO\_ASSENZA}(\underline{\text{categoria}}, \text{descrizione}, \text{remunerata})$
6. $\text{ASSENZA}(\underline{\text{dipendente\_cf}}^*, \underline{\text{data\_inizio}}, \text{data\_fine}, \text{note}, \text{categoria\_assenza}^*)$  
   *FK: $\text{dipendente\_cf} \rightarrow \text{DIPENDENTE}$, $\text{categoria\_assenza} \rightarrow \text{MOTIVO\_ASSENZA}$*

---

### 2. Modulo Committenza e Gestione Incarichi
7. $\text{COPPIA}(\underline{\text{username}}, \text{cf\_coniuge1}^*, \text{cf\_coniuge2}^*, \text{data\_registrazione}, \text{data\_prevista}, \text{budget\_indicativo})$  
   *FK: $\text{cf\_coniuge1} \rightarrow \text{PERSONA}$, $\text{cf\_coniuge2} \rightarrow \text{PERSONA}$; AK: $(\text{cf\_coniuge1}, \text{cf\_coniuge2})$*
8. $\text{ASSEGNAZIONE}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \underline{\text{dipendente\_cf}}^*, \underline{\text{data\_inizio}}, \text{data\_fine}, \text{motivo\_cambio}, \text{nome\_ruolo}^*)$  
   *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$, $\text{dipendente\_cf} \rightarrow \text{DIPENDENTE}$, $\text{nome\_ruolo} \rightarrow \text{RUOLO}$*
9. $\text{PACCHETTO}(\underline{\text{nome}}, \text{descrizione}, \text{prezzo\_base})$
10. $\text{INCLUDE}(\underline{\text{nome\_pacchetto}}^*, \underline{\text{nome\_categoria}}^*)$  
    *FK: $\text{nome\_pacchetto} \rightarrow \text{PACCHETTO}$, $\text{nome\_categoria} \rightarrow \text{CATEGORIA\_FORNITORE}$*
11. $\text{INCARICO}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \text{data\_firma}, \text{compenso\_pattuito}, \text{stato}, \text{nome\_pacchetto}^*)$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$, $\text{nome\_pacchetto} \rightarrow \text{PACCHETTO}$*
12. $\text{PAGAMENTO}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \underline{\text{data}}, \text{importo}, \text{tipo}, \text{metodo})$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{INCARICO}$*

---

### 3. Modulo Evento e Logistica
13. $\text{TIPO\_CERIMONIA}(\underline{\text{nome}}, \text{descrizione})$
14. $\text{EVENTO}(\underline{\text{username\_coppia}}^*, \underline{\text{data}}, \text{tipologia}, \text{budget\_approvato}, \text{n\_invitati\_previsti}, \text{n\_invitati\_confermati}^{\text{RID}}, \text{stato}, \text{tipo\_cerimonia}^*)$  
    *FK: $\text{username\_coppia} \rightarrow \text{COPPIA}$, $\text{tipo\_cerimonia} \rightarrow \text{TIPO\_CERIMONIA}$*
15. $\text{LOCATION}(\underline{\text{nome}}, \text{indirizzo}, \text{capienza\_max}, \text{prezzo\_affitto}, \text{servizi\_inclusi})$
16. $\text{SI\_SVOLGE}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \underline{\text{nome\_location}}^*, \text{ora\_inizio}, \text{ora\_fine}, \text{note})$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$, $\text{nome\_location} \rightarrow \text{LOCATION}$*
17. $\text{TAVOLO}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \underline{\text{nome}}, \text{capienza}, \text{posizione})$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$*
18. $\text{BOMBONIERA}(\underline{\text{tipologia}}, \text{descrizione}, \text{target})$

---

### 4. Modulo Fornitori, Preventivi e Contratti
19. $\text{CATEGORIA\_FORNITORE}(\underline{\text{nome}}, \text{descrizione})$
20. $\text{FORNITORE}(\underline{\text{partita\_iva}}, \text{ragione\_sociale}, \text{email}, \text{telefono}, \text{zona\_operativa}, \text{valutazione\_interna}, \text{nome\_categoria}^*)$  
    *FK: $\text{nome\_categoria} \rightarrow \text{CATEGORIA\_FORNITORE}$*
21. $\text{COLLABORAZIONE}(\underline{\text{fornitore\_piva}}^*, \underline{\text{data\_inizio}}, \text{data\_fine}, \text{stato}, \text{valutazione}, \text{note})$  
    *FK: $\text{fornitore\_piva} \rightarrow \text{FORNITORE}$*
22. $\text{PREVENTIVO}(\underline{\text{fornitore\_piva}}^*, \underline{\text{numero}}, \text{data\_emissione}, \text{importo}, \text{descrizione\_servizi}, \text{stato}, \text{username\_coppia}^*, \text{data\_evento}^*, \text{dipendente\_cf}^*)$  
    *FK: $\text{fornitore\_piva} \rightarrow \text{FORNITORE}$, $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$, $\text{dipendente\_cf} \rightarrow \text{DIPENDENTE}$*
23. $\text{CONTRATTO}(\underline{\text{fornitore\_piva}}^*, \underline{\text{numero\_preventivo}}^*, \text{data\_firma}, \text{importo\_definitivo}, \text{acconto}, \text{saldo}, \text{stato\_pagamento}, \text{penali}, \text{commissione\_agenzia})$  
    *FK: $(\text{fornitore\_piva}, \text{numero\_preventivo}) \rightarrow \text{PREVENTIVO}$*

---

### 5. Modulo Timeline di Regia e Checklist con Template
24. $\text{ATTIVITA\_TIMELINE}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \underline{\text{orario\_previsto}}, \underline{\text{titolo}}, \text{durata\_minuti}, \text{luogo}, \text{stato}, \text{nota\_staff}, \text{nota\_coppia}, \text{dipendente\_cf}^*, \text{fornitore\_piva}^*)$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$, $\text{dipendente\_cf} \rightarrow \text{DIPENDENTE}$, $\text{fornitore\_piva} \rightarrow \text{FORNITORE}$*
25. $\text{TEMPLATE\_CHECKLIST}(\underline{\text{nome}}, \text{descrizione}, \text{tipo\_cerimonia}^*)$  
    *FK: $\text{tipo\_cerimonia} \rightarrow \text{TIPO\_CERIMONIA}$*
26. $\text{VOCE\_CHECKLIST}(\underline{\text{nome\_template}}^*, \underline{\text{titolo}}, \text{descrizione}, \text{fase}, \text{priorita}, \text{giorni\_prima})$  
    *FK: $\text{nome\_template} \rightarrow \text{TEMPLATE\_CHECKLIST}$*
27. $\text{ATTIVITA\_CHECKLIST}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \underline{\text{titolo}}, \text{descrizione}, \text{fase}, \text{priorita}, \text{scadenza}, \text{data\_completamento}, \text{dipendente\_cf}^*, \text{fornitore\_piva}^*, \text{voce\_template\_titolo}^*)$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$, $\text{dipendente\_cf} \rightarrow \text{DIPENDENTE}$, $\text{fornitore\_piva} \rightarrow \text{FORNITORE}$*

---

### 6. Modulo Ospiti, Partecipazioni, Lista Nozze e Quote
28. $\text{INVITATO}(\underline{\text{codice\_fiscale}}^*, \text{fascia\_eta})$  
    *FK: $\text{codice\_fiscale} \rightarrow \text{PERSONA}$*
29. $\text{PARTECIPAZIONE}(\underline{\text{codice\_fiscale}}^*, \underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \text{stato}, \text{relazione\_sposi}, \text{allergie}, \text{preferenza\_menu}, \text{trasporto}, \text{presente}, \text{note}, \text{tavolo\_nome}^*, \text{bomboniera\_tipologia}^*)$  
    *FK: $\text{codice\_fiscale} \rightarrow \text{INVITATO}$, $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$, $(\text{username\_coppia}, \text{data\_evento}, \text{tavolo\_nome}) \rightarrow \text{TAVOLO}$, $\text{bomboniera\_tipologia} \rightarrow \text{BOMBONIERA}$*
30. $\text{LISTA\_NOZZE}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \text{totale\_desiderato}, \text{totale\_raccolto}^{\text{RID}}, \text{note})$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$*
31. $\text{REGALO}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \underline{\text{nome}}, \text{descrizione}, \text{prezzo}, \text{tipologia}, \text{link}, \text{negozio}, \text{stato})$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{LISTA\_NOZZE}$*
32. $\text{QUOTA\_REGALO}(\underline{\text{codice\_fiscale}}^*, \underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \underline{\text{data\_prenotazione}}, \text{quota}, \text{messaggio\_auguri}, \text{stato}, \text{nome\_regalo}^*)$  
    *FK: $(\text{codice\_fiscale}, \text{username\_coppia}, \text{data\_evento}) \rightarrow \text{PARTECIPAZIONE}$, $(\text{username\_coppia}, \text{data\_evento}, \text{nome\_regalo}) \rightarrow \text{REGALO}$*

---

### 7. Modulo Comunicazioni, Appuntamenti e Portfolio
33. $\text{COMUNICAZIONE}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_ora}}, \text{direzione}, \text{oggetto}, \text{contenuto}, \text{argomento}, \text{allegati}, \text{dipendente\_cf}^*)$  
    *FK: $\text{username\_coppia} \rightarrow \text{COPPIA}$, $\text{dipendente\_cf} \rightarrow \text{DIPENDENTE}$*
34. $\text{APPUNTAMENTO}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_ora}}, \text{modalita}, \text{luogo}, \text{durata\_minuti}, \text{resoconto}, \text{dipendente\_cf}^*)$  
    *FK: $\text{username\_coppia} \rightarrow \text{COPPIA}$, $\text{dipendente\_cf} \rightarrow \text{DIPENDENTE}$*
35. $\text{RECENSIONE}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \text{voto}, \text{testo}, \text{data}, \text{tag\_stile}, \text{stagione})$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$*
36. $\text{FOTO}(\underline{\text{username\_coppia}}^*, \underline{\text{data\_evento}}^*, \underline{\text{percorso\_file}}, \text{didascalia}, \text{autore}, \text{data\_scatto})$  
    *FK: $(\text{username\_coppia}, \text{data\_evento}) \rightarrow \text{EVENTO}$*

---

# 8. Traduzione delle 8 Query Statistiche in SQL Standard

Le seguenti query traducono formalmente le interrogazioni analitiche concordate nel dominio, ottimizzate secondo lo schema relazionale finale:

### STAT-01: Analisi Fornitori per Categoria e Spesa
*Individua i fornitori maggiormente contrattualizzati nell'ultimo anno per ciascuna categoria, indicando il numero totale di contratti, il fatturato complessivo generato e l'importo medio.*
```sql
SELECT
    f.nome_categoria AS Categoria,
    f.partita_iva AS PartitaIVA,
    f.ragione_sociale AS Fornitore,
    COUNT(c.numero_preventivo) AS NumeroContrattiStipulati,
    COALESCE(SUM(c.importo_definitivo), 0.00) AS TotaleFatturato,
    ROUND(COALESCE(AVG(c.importo_definitivo), 0.00), 2) AS SpesaMediaPerContratto,
    DENSE_RANK() OVER (
        PARTITION BY f.nome_categoria
        ORDER BY COUNT(c.numero_preventivo) DESC, COALESCE(SUM(c.importo_definitivo), 0.00) DESC
    ) AS PosizioneClassifica
FROM FORNITORE f
LEFT JOIN PREVENTIVO p ON f.partita_iva = p.fornitore_piva
LEFT JOIN CONTRATTO c ON p.fornitore_piva = c.fornitore_piva AND p.numero = c.numero_preventivo
GROUP BY f.nome_categoria, f.partita_iva, f.ragione_sociale
ORDER BY f.nome_categoria, PosizioneClassifica;
```

---

### STAT-02: Monitoraggio dello Scostamento di Budget (Variance Analysis)
*Calcola, per ogni evento attivo in fase di pianificazione, la spesa contrattualizzata effettiva e lo scostamento percentuale rispetto al budget approvato, evidenziando gli sforamenti.*
```sql
SELECT
    e.username_coppia AS Coppia,
    e.data AS DataEvento,
    e.stato AS StatoEvento,
    e.budget_approvato AS BudgetAllocato,
    COALESCE(loc.CostoLocation, 0.00) AS CostoTotaleLocation,
    COALESCE(ctr.CostoFornitori, 0.00) AS CostoTotaleFornitori,
    (COALESCE(loc.CostoLocation, 0.00)
     + COALESCE(ctr.CostoFornitori, 0.00)) AS CostoTotaleImpegnato,
    (e.budget_approvato - (COALESCE(loc.CostoLocation, 0.00)
     + COALESCE(ctr.CostoFornitori, 0.00))) AS ResiduoMargine,
    ROUND(((COALESCE(loc.CostoLocation, 0.00) + COALESCE(ctr.CostoFornitori, 0.00))
          / e.budget_approvato) * 100, 2) AS PercentualeBudgetConsumato
FROM EVENTO e
LEFT JOIN (
    SELECT ss.username_coppia, ss.data_evento, SUM(l.prezzo_affitto) AS CostoLocation
    FROM SI_SVOLGE ss
    JOIN LOCATION l ON ss.nome_location = l.nome
    GROUP BY ss.username_coppia, ss.data_evento
) loc ON e.username_coppia = loc.username_coppia AND e.data = loc.data_evento
LEFT JOIN (
    SELECT p.username_coppia, p.data_evento, SUM(c.importo_definitivo) AS CostoFornitori
    FROM PREVENTIVO p
    JOIN CONTRATTO c ON p.fornitore_piva = c.fornitore_piva AND p.numero = c.numero_preventivo
    GROUP BY p.username_coppia, p.data_evento
) ctr ON e.username_coppia = ctr.username_coppia AND e.data = ctr.data_evento
WHERE e.stato IN ('in_pianificazione', 'confermato', 'completato')
ORDER BY e.data ASC;
```

---

### STAT-03: Indice di Conversione Commerciale per Fornitore
*Calcola il conversion rate da preventivo a contratto per ciascun fornitore, evidenziando i partner con tasso critico.*
```sql
SELECT
    f.partita_iva AS PartitaIVA,
    f.ragione_sociale AS Fornitore,
    f.nome_categoria AS Categoria,
    COUNT(p.numero) AS PreventiviEmessi,
    COUNT(c.numero_preventivo) AS ContrattiFinalizzati,
    ROUND(
        CASE WHEN COUNT(p.numero) > 0
             THEN (COUNT(c.numero_preventivo) * 100.0) / COUNT(p.numero)
             ELSE 0.00
        END, 2
    ) AS TassoConversionePercentuale
FROM FORNITORE f
JOIN PREVENTIVO p ON f.partita_iva = p.fornitore_piva
LEFT JOIN CONTRATTO c ON p.fornitore_piva = c.fornitore_piva AND p.numero = c.numero_preventivo
GROUP BY f.partita_iva, f.ragione_sociale, f.nome_categoria
ORDER BY TassoConversionePercentuale DESC, ContrattiFinalizzati DESC;
```

---

### STAT-04: Carico di Lavoro e Produttività dei Wedding Planner
*Individua il wedding planner con il maggior numero di eventi gestiti con successo nell'ultimo anno, ponderato con la media delle valutazioni qualitative ricevute dalle coppie a portfolio.*
```sql
SELECT
    d.codice_fiscale AS CodiceFiscale,
    CONCAT(p.nome, ' ', p.cognome) AS Dipendente,
    COUNT(DISTINCT CONCAT(e.username_coppia, e.data)) AS EventiSeguiti,
    COUNT(DISTINCT CASE WHEN e.stato = 'completato'
                        THEN CONCAT(e.username_coppia, e.data) END) AS EventiCompletati,
    ROUND(AVG(r.voto), 2) AS ValutazioneMediaPortfolio
FROM DIPENDENTE d
JOIN PERSONA p ON d.codice_fiscale = p.codice_fiscale
JOIN ASSEGNAZIONE a ON d.codice_fiscale = a.dipendente_cf
JOIN EVENTO e ON a.username_coppia = e.username_coppia AND a.data_evento = e.data
LEFT JOIN RECENSIONE r ON e.username_coppia = r.username_coppia AND e.data = r.data_evento
GROUP BY d.codice_fiscale, p.nome, p.cognome
ORDER BY EventiCompletati DESC, EventiSeguiti DESC;
```

---

### STAT-05: Benchmark per Tipologia di Cerimonia
*Calcola per ciascun rito (civile, religioso, simbolico, all'aperto) il budget medio speso, la media degli invitati effettivi e il punteggio medio di soddisfazione.*
```sql
SELECT
    e.tipo_cerimonia AS TipoCerimonia,
    COUNT(e.data) AS NumeroEventi,
    ROUND(AVG(e.budget_approvato), 2) AS BudgetMedio,
    ROUND(AVG(e.n_invitati_confermati), 1) AS MediaInvitatiConfermati,
    ROUND(AVG(r.voto), 2) AS ValutazioneMedia
FROM EVENTO e
LEFT JOIN RECENSIONE r ON e.username_coppia = r.username_coppia AND e.data = r.data_evento
GROUP BY e.tipo_cerimonia
ORDER BY NumeroEventi DESC;
```

---

### STAT-06: Frequenza d'Uso e Capienza Media delle Location
*Classifica le location più richieste per tipologia di matrimonio con dettaglio sugli eventi ospitati, capienza media effettiva e spesa media di canone.*
```sql
SELECT
    l.nome AS Location,
    l.capienza_max AS CapienzaMassima,
    l.prezzo_affitto AS CanoneAffitto,
    COUNT(DISTINCT CONCAT(ss.username_coppia, ss.data_evento)) AS EventiOspitati,
    ROUND(COALESCE(AVG(e.n_invitati_confermati), 0), 1) AS MediaInvitatiConfermati
FROM LOCATION l
LEFT JOIN SI_SVOLGE ss ON l.nome = ss.nome_location
LEFT JOIN EVENTO e ON ss.username_coppia = e.username_coppia AND ss.data_evento = e.data
GROUP BY l.nome, l.capienza_max, l.prezzo_affitto
ORDER BY EventiOspitati DESC, l.prezzo_affitto DESC;
```

---

### STAT-07: Monitoraggio Criticità e Ritardi Checklist
*Calcola la percentuale di attività non ancora completate oltre la data di scadenza (o chiuse in ritardo), aggregate per fase organizzativa e tipologia di cerimonia.*
```sql
SELECT
    e.tipo_cerimonia AS TipoCerimonia,
    ac.fase AS FaseOrganizzativa,
    COUNT(ac.titolo) AS TotaleAttivita,
    SUM(CASE
        WHEN (ac.data_completamento IS NOT NULL AND ac.data_completamento > ac.scadenza)
          OR (ac.data_completamento IS NULL AND CURRENT_DATE > ac.scadenza) THEN 1
        ELSE 0
    END) AS AttivitaInRitardo,
    ROUND((SUM(CASE
        WHEN (ac.data_completamento IS NOT NULL AND ac.data_completamento > ac.scadenza)
          OR (ac.data_completamento IS NULL AND CURRENT_DATE > ac.scadenza) THEN 1
        ELSE 0
    END) * 100.0) / COUNT(ac.titolo), 2) AS PercentualeRitardi
FROM EVENTO e
JOIN ATTIVITA_CHECKLIST ac ON e.username_coppia = ac.username_coppia AND e.data = ac.data_evento
GROUP BY e.tipo_cerimonia, ac.fase
ORDER BY PercentualeRitardi DESC, TotaleAttivita DESC;
```

---

### STAT-08: Tracciamento Ospiti Ricorrenti e Generosità Quote
*Traccia gli invitati che hanno partecipato a più di un matrimonio gestito dall'agenzia, con aggregazione del numero di partecipazioni e del totale complessivo delle quote donate nelle liste nozze.*
```sql
SELECT
    p.codice_fiscale AS CodiceFiscale,
    CONCAT(p.nome, ' ', p.cognome) AS Invitato,
    p.email AS Email,
    COUNT(DISTINCT CONCAT(part.username_coppia, part.data_evento)) AS MatrimoniCuiRisultaInvitato,
    SUM(CASE WHEN part.stato = 'CONFERMATO' THEN 1 ELSE 0 END) AS MatrimoniConPresenzaConfermata,
    COALESCE(SUM(qr.NumeroDonazioni), 0) AS NumeroDonazioniEffettuate,
    COALESCE(SUM(qr.TotaleQuote), 0.00) AS TotaleQuoteRegaloVersate
FROM PERSONA p
JOIN INVITATO i ON p.codice_fiscale = i.codice_fiscale
JOIN PARTECIPAZIONE part ON i.codice_fiscale = part.codice_fiscale
LEFT JOIN (
    SELECT
        codice_fiscale,
        username_coppia,
        data_evento,
        COUNT(*) AS NumeroDonazioni,
        SUM(quota) AS TotaleQuote
    FROM QUOTA_REGALO
    WHERE stato = 'confermato'
    GROUP BY codice_fiscale, username_coppia, data_evento
) qr ON part.codice_fiscale = qr.codice_fiscale
    AND part.username_coppia = qr.username_coppia
    AND part.data_evento = qr.data_evento
GROUP BY p.codice_fiscale, p.nome, p.cognome, p.email
HAVING COUNT(DISTINCT CONCAT(part.username_coppia, part.data_evento)) > 1
ORDER BY TotaleQuoteRegaloVersate DESC, MatrimoniCuiRisultaInvitato DESC;
```


---

# 9. Traduzione delle Operazioni Interattive Semplici in SQL Parametrico (`OP-01` .. `OP-13`)

Oltre alle 8 interrogazioni analitiche aggregate (`STAT-01`..`STAT-08`), il sistema esegue quotidianamente le seguenti **13 operazioni transazionali semplici e parametriche** (`?` per `PreparedStatement`):

```sql
-- OP-01: Registrazione nuova coppia con due coniugi e apertura incarico
INSERT INTO PERSONA (codice_fiscale, nome, cognome, email, telefono) VALUES (?, ?, ?, ?, ?);
INSERT INTO COPPIA (username, cf_coniuge1, cf_coniuge2, data_registrazione, data_prevista, budget_indicativo)
VALUES (?, ?, ?, CURRENT_DATE, ?, ?);

-- OP-02: Creazione evento, assegnazione staff con ruolo e prenotazione location
INSERT INTO EVENTO (username_coppia, data, tipologia, budget_approvato, n_invitati_previsti, n_invitati_confermati, stato, tipo_cerimonia)
VALUES (?, ?, ?, ?, ?, 0, 'in_pianificazione', ?);
INSERT INTO ASSEGNAZIONE (username_coppia, data_evento, dipendente_cf, data_inizio, nome_ruolo)
VALUES (?, ?, ?, CURRENT_DATE, ?);
INSERT INTO SI_SVOLGE (username_coppia, data_evento, nome_location, ora_inizio, ora_fine, note)
VALUES (?, ?, ?, ?, ?, ?);

-- OP-03: Istanziazione automatica attività checklist da template del tipo cerimonia
INSERT INTO ATTIVITA_CHECKLIST (username_coppia, data_evento, titolo, descrizione, fase, priorita, scadenza, dipendente_cf, voce_template_nome, voce_template_titolo)
SELECT ?, ?, v.titolo, v.descrizione, v.fase, v.priorita, DATE_SUB(?, INTERVAL v.giorni_prima DAY), ?, v.nome_template, v.titolo
FROM VOCE_CHECKLIST v
JOIN TEMPLATE_CHECKLIST t ON v.nome_template = t.nome
WHERE t.tipo_cerimonia = ?;

-- OP-04: Inserimento nuovo fornitore con categoria e prima collaborazione
INSERT INTO FORNITORE (partita_iva, ragione_sociale, email, telefono, zona_operativa, nome_categoria)
VALUES (?, ?, ?, ?, ?, ?);
INSERT INTO COLLABORAZIONE (fornitore_piva, data_inizio, stato, valutazione, note)
VALUES (?, CURRENT_DATE, 'attiva', ?, ?);

-- OP-05: Richiesta preventivo a un fornitore per un evento
INSERT INTO PREVENTIVO (fornitore_piva, numero, data_emissione, importo, descrizione_servizi, stato, username_coppia, data_evento, dipendente_cf)
VALUES (?, ?, CURRENT_DATE, ?, ?, 'in_attesa', ?, ?, ?);

-- OP-06: Accettazione preventivo, stipula contratto fornitore e aggiornamento stato
UPDATE PREVENTIVO SET stato = 'accettato' WHERE fornitore_piva = ? AND numero = ?;
INSERT INTO CONTRATTO (fornitore_piva, numero_preventivo, data_firma, importo_definitivo, acconto, saldo, stato_pagamento, commissione_agenzia)
VALUES (?, ?, CURRENT_DATE, ?, ?, ?, 'acconto', ?);

-- OP-07: Censimento invitato e inserimento partecipazione (RSVP, allergie, menù)
INSERT INTO PERSONA (codice_fiscale, nome, cognome, email, telefono) VALUES (?, ?, ?, ?, ?);
INSERT INTO INVITATO (codice_fiscale, fascia_eta) VALUES (?, ?);
INSERT INTO PARTECIPAZIONE (codice_fiscale, username_coppia, data_evento, stato, relazione_sposi, allergie, preferenza_menu, trasporto)
VALUES (?, ?, ?, 'IN_ATTESA', ?, ?, ?, ?);

-- OP-08: Conferma RSVP e assegnazione posto al tavolo (con verifica capienza)
UPDATE PARTECIPAZIONE
SET stato = 'CONFERMATO', tavolo_nome = ?
WHERE codice_fiscale = ? AND username_coppia = ? AND data_evento = ?;

-- OP-09: Inserimento voce regalo nella lista nozze
INSERT INTO REGALO (username_coppia, data_evento, nome, descrizione, prezzo, tipologia, link, negozio, stato)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'disponibile');

-- OP-10: Registrazione quota regalo da parte di un invitato (su regalo o quota libera)
INSERT INTO QUOTA_REGALO (codice_fiscale, username_coppia, data_evento, data_prenotazione, quota, messaggio_auguri, stato, nome_regalo)
VALUES (?, ?, ?, NOW(), ?, ?, 'confermato', ?);

-- OP-11: Chiusura attività checklist con registrazione data completamento effettiva
UPDATE ATTIVITA_CHECKLIST
SET data_completamento = CURRENT_DATE
WHERE username_coppia = ? AND data_evento = ? AND titolo = ?;

-- OP-12: Inserimento attività nella timeline di regia oraria con responsabile esclusivo
INSERT INTO ATTIVITA_TIMELINE (username_coppia, data_evento, orario_previsto, titolo, durata_minuti, luogo, stato, dipendente_cf, fornitore_piva)
VALUES (?, ?, ?, ?, ?, ?, 'pianificata', ?, ?);

-- OP-13: Registrazione recensione e caricamento foto a portfolio post-evento
INSERT INTO RECENSIONE (username_coppia, data_evento, voto, testo, data, tag_stile, stagione)
VALUES (?, ?, ?, ?, CURRENT_DATE, ?, ?);
INSERT INTO FOTO (username_coppia, data_evento, percorso_file, didascalia, autore, data_scatto)
VALUES (?, ?, ?, ?, ?, ?);
```
