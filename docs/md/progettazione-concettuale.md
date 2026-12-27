# Progetto di Basi di Dati: Wedding Planner
## Documentazione di Analisi dei Requisiti e Progettazione Concettuale

> **Documento allineato:** Questa specifica rispecchia la versione definitiva dello schema concettuale E/R (`er/wedding-planner.lun`, 34 entità, 45 associazioni, 18 vincoli inespressi) documentata nei Capitoli 1 e 2 di [relazione/main.pdf](../../relazione/main.pdf).

**Corso di Basi di Dati — Università di Bologna (Prof.ssa A. Franco)**

---

# PARTE 1: ANALISI DEI REQUISITI

## 1.1 Descrizione Generale del Dominio
L'obiettivo del progetto è la realizzazione di una base di dati a supporto della gestione operativa e strategica di un'agenzia professionale di organizzazione matrimoni (*Wedding Planner*). Il sistema copre l'intero ciclo di vita dell'evento:
1. **Fase di Avvio e Consulenza:** Registrazione della coppia (composta da due persone fisiche censite con dati anagrafici e codice fiscale), assegnazione di un wedding planner dello staff con gestione del limite di eventi contemporanei per ruolo e storico delle riassegnazioni.
2. **Definizione dell'Evento:** Pianificazione del budget concordato, scelta delle location (con fasce orarie e capienze), data e tipologia di cerimonia (civile, religiosa, simbolica, all'aperto).
3. **Gestione Fornitori e Contrattualistica:** Catalogo fornitori per categoria merceologica, storico delle collaborazioni e valutazioni di agenzia, emissione e confronto di preventivi (ciascuno relativo a uno specifico evento, cardinalità 1:N), stipula dei contratti formali con tracciamento di acconti, saldi e penali, blocco cautelativo di fornitori inadempienti.
4. **Logistica e Allestimenti:** Disposizione degli invitati ai tavoli, assegnazione delle tipologie di bomboniere, programmazione della timeline della giornata dell'evento con orari e responsabili.
5. **Checklist Operativa:** Generazione della checklist dell'evento a partire da template riutilizzabili parametrici per tipologia di cerimonia (con calcolo automatico delle scadenze tramite giorni di anticipo) e monitoraggio dei ritardi di completamento mediante data effettiva.
6. **Lista Nozze e Quote:** Catalogo regali (sia singoli interi non frazionabili, sia frazionabili a quote libere o fisse), tracciamento delle quote versate dagli invitati legati alla loro partecipazione con messaggi di auguri, calcolo del raccolto rispetto al totale desiderato.
7. **Relazione con la Coppia e Portfolio:** Tracciamento delle comunicazioni formali (con allegati) e degli appuntamenti, raccolta della recensione post-evento e galleria fotografica per il portfolio di agenzia.
8. **Analisi e Statistiche Direzionali:** Interrogazioni statistiche aggregate su produttività del personale, scostamenti di budget, gradimento per rito, conversion rate dei preventivi, frequenza d'uso delle location, ritardi checklist e generosità degli ospiti ricorrenti.

---

## 1.2 Rilevamento delle Ambiguità e Soluzioni Proposte

Come prescritto dalla metodologia accademica di Basi di Dati, i requisiti espressi in linguaggio naturale contengono ambiguità lessicali e concettuali che vengono esplicitate e risolte prima della modellazione.

| Termine Ambiguo | Descrizione dell'Ambiguità | Risoluzione e Standard Adottato |
| :--- | :--- | :--- |
| **Persona vs Dipendente vs Sposo vs Invitato** | Nel testo compaiono figure umane con compiti diversi ma dati anagrafici comuni (CF, nome, cognome, email, telefono). | Introduzione dell'entità generalizzata **`PERSONA`** come radice comune. `DIPENDENTE` e `INVITATO` sono specializzazioni gerarchiche (IS-A) di `PERSONA`. I due membri della `COPPIA` sono istanze di `PERSONA` collegate tramite l'associazione di composizione `CONIUGI`. |
| **Cliente vs Coppia** | Il testo si riferisce a volte ai singoli sposi, a volte alla "coppia", a volte al "cliente". | L'unità contrattuale e committente per l'agenzia è la **`COPPIA`**, identificata dal proprio `Username` e composta da esattamente due persone (`PERSONA`, coniuge 1 e coniuge 2). |
| **Wedding Planner vs Dipendente vs Ruolo** | Il wedding planner viene inteso come figura professionale, ma lo staff copre anche ruoli diversi e un dipendente può avere più mansioni. | `DIPENDENTE` è l'anagrafica del collaboratore aziendale; `RUOLO` definisce le mansioni (Planner Senior, Assistente, On-Site Coordinator, Amministrativo). L'associazione è molti-a-molti ($N:M$) reificata in `RUOLO_DIPENDENTE`, consentendo a un dipendente di ricoprire più ruoli. |
| **Matrimonio vs Evento** | Nel testo si parla indifferentemente di matrimonio o evento. | L'entità centrale è **`EVENTO`**, debole rispetto alla `COPPIA` e identificata da `{COPPIA, Data}`. L'evento specifica la tipologia di cerimonia, il budget approvato e aggrega location, tavoli, timeline, checklist e lista nozze. |
| **Invitato vs Partecipazione** | L'invitato possiede dati anagrafici propri ma anche informazioni specifiche relative all'evento (stato RSVP, menù, allergie, tavolo). | Separazione netta: `INVITATO` modella il soggetto (specializzazione di `PERSONA`); `PARTECIPAZIONE` è l'entità reificata molti-a-molti che lega l'invitato a un determinato `EVENTO`. |
| **Regalo vs Quota vs Prenotazione** | Nel testo si parla di regalo prenotabile da uno o più invitati tramite quota. | `REGALO` è la voce desiderata nella lista nozze (singolo intero o frazionabile a quote); `PRENOTAZIONE` è la quota/versamento effettuato da un ospite mediante la sua `PARTECIPAZIONE` all'evento. |
| **Preventivo vs Contratto** | Il fornitore invia preventivi, alcuni dei quali si trasformano in contratti. | Il `PREVENTIVO` è la proposta economica formulata per uno specifico evento (relazione 1:N da Evento); il `CONTRATTO` è l'accordo formale vincolante generato 1:1 dall'accettazione del preventivo. |
| **Template vs Checklist** | La checklist è l'elenco concreto per l'evento; il template è il modello riutilizzabile. | `TEMPLATE_CHECKLIST` e `VOCE_TEMPLATE` definiscono il modello per rito con giorni di anticipo (`GiorniPrima`); `CHECKLIST` e `ATTIVITA_CHECKLIST` rappresentano l'istanza operativa concreta legata all'evento, con scadenze temporali effettive. |

---

## 1.3 Glossario dei Termini

| Termine | Descrizione | Sinonimi | Collegamenti |
| :--- | :--- | :--- | :--- |
| **Persona** | Entità radice dei soggetti fisici censiti nel sistema, provvista di codice fiscale e recapiti. | Soggetto, Anagrafica base | Dipendente, Invitato, Coppia |
| **Coppia** | Entità committente formata dai due coniugi (ciascuno istanza di Persona) che stipula il servizio. | Clienti, Sposi | Persona, Evento, AssegnazioneDipendente, Comunicazione |
| **Dipendente** | Membro dello staff aziendale (specializzazione di Persona) con contratto e stato lavorativo. | Staff, Personale | Persona, RuoloDipendente, Disponibilità, Assegnazione |
| **Ruolo** | Mansione professionale codificata con limite massimo di eventi attivi contemporanei. | Qualifica, Livello | RuoloDipendente |
| **RuoloDipendente** | Reificazione dell'associazione molti-a-molti tra Dipendente e Ruolo (più ruoli per dipendente). | Inquadramento, Abilitazione | Dipendente, Ruolo |
| **Disponibilità** | Calendario delle presenze o delle assenze programmate/sopraggiunte del dipendente. | Calendario, Turno | Dipendente, MotivoAssenza |
| **MotivoAssenza** | Tipologia codificata di indisponibilità (ferie, malattia, congedo, permessi, dimissioni). | Giustificativo assenza | Disponibilità |
| **AssegnazioneDipendente** | Tracciamento storico del dipendente assegnato alla cura di una determinata coppia. | Incarico, Presa in carico | Coppia, Dipendente |
| **Evento** | Celebrazione nuziale organizzata in una data precisa, con budget approvato e tipo di rito. | Matrimonio, Nozze | Coppia, Location, Timeline, Checklist, ListaNozze, Preventivo |
| **Location** | Struttura fisica in cui ha luogo una fase dell'evento con capienza e canone d'affitto. | Sede, Villa, Chiesa | Evento |
| **Fornitore** | Impresa o professionista esterno convenzionato che eroga servizi specialistici per eventi. | Vendor, Partner | CategoriaFornitore, Collaborazione, Preventivo |
| **CategoriaFornitore** | Settore merceologico del fornitore (catering, foto/video, fiori, musica, trasporti, abiti, ecc.). | Settore, Categoria | Fornitore |
| **Collaborazione** | Periodo storico di convenzione e partnership tra l'agenzia e un fornitore esterno. | Accordo agenzia | Fornitore |
| **Preventivo** | Proposta economica dettagliata emessa da un fornitore per uno specifico evento (1:N). | Offerta economica | Fornitore, Evento, Dipendente, Contratto |
| **Contratto** | Accordo vincolante generato dall'accettazione del preventivo, con acconto, saldo e penali. | Scrittura contrattuale | Preventivo |
| **Invitato** | Persona fisica censita come potenziale ospite di uno o più matrimoni (specializzazione di Persona). | Ospite anagrafico | Persona, Partecipazione |
| **Partecipazione** | Adesione dell'ospite a uno specifico evento, con stato (RSVP), menù, allergie e tavolo. | Invito evento, Presenza | Invitato, Evento, Tavolo, Bomboniera, Prenotazione |
| **Tavolo** | Postazione della sala ricevimento assegnata agli ospiti confermati con capienza massima. | Postazione, Tavolata | Evento, Partecipazione |
| **Bomboniera** | Tipologia di dono/ricordo destinata a specifiche categorie di partecipanti. | Omaggio, Ricordo | Partecipazione |
| **Timeline** | Scaletta cronologica e programma orario della regia del giorno delle nozze. | Scaletta, Programma orario | Evento, AttivitaTimeline |
| **AttivitaTimeline** | Singolo blocco orario della giornata con durata, luogo, note e responsabile dello staff. | Momento, Tappa regia | Timeline, Dipendente |
| **TemplateChecklist** | Modello astratto predefinito di attività organizzative, suddiviso per tipologia di cerimonia. | Modello checklist, Piano tipo | VoceTemplate, Checklist |
| **VoceTemplate** | Compito standard del template con priorità, fase e giorni di anticipo previsti (giorni_prima). | Task tipo, Attività standard | TemplateChecklist, AttivitaChecklist |
| **Checklist** | Piano di lavoro organizzativo operativo associato a uno specifico evento. | Piano operativo compiti | Evento, AttivitaChecklist, TemplateChecklist |
| **AttivitaChecklist** | Singola operazione da svolgere per l'evento con scadenza calcolata e data completamento. | Task evento, Compito | Checklist, VoceTemplate, Dipendente |
| **ListaNozze** | Registro integrato dei doni desiderati dalla coppia per un evento. | Registro doni, Gift list | Evento, Regalo |
| **Regalo** | Singola voce della lista nozze con prezzo, tipologia, modalità frazionamento e stato. | Dono, Articolo | ListaNozze, Prenotazione |
| **Prenotazione** | Quota monetaria o donazione versata da un partecipante con dedica per un regalo. | Quota regalo, Contributo | Regalo, Partecipazione |
| **Comunicazione** | Messaggio formale o scambio documentale tra il wedding planner e la coppia. | Messaggio, Thread | Coppia, Dipendente |
| **Appuntamento** | Incontro programmato (di persona o videocall) tra il planner e la coppia con verbale. | Consulenza, Riunione | Coppia, Dipendente |
| **Recensione** | Giudizio qualitativo e punteggio espresso dalla coppia al termine delle nozze. | Valutazione sposi | Evento |
| **Foto** | Fotografia dell'evento archiviata per il portfolio aziendale di agenzia. | Scatto portfolio | Evento |

---

## 1.4 Specifiche Ristrutturate in Linguaggio Naturale

### A. Frasi di Carattere Generale
1. L'agenzia organizza eventi matrimoniali gestendo le relazioni con le coppie committenti, il coordinamento del personale interno, l'ingaggio dei fornitori esterni, la logistica del giorno delle nozze e il portfolio dei lavori realizzati.
2. La piattaforma centralizza i dati anagrafici dei soggetti tramite un'entità generalizzata `PERSONA`, evitando duplicazioni di recapiti o incongruenze tra ruoli diversi (ad esempio un dipendente o un fornitore che sia a sua volta invitato a un evento).
3. Ogni matrimonio è unico ed è caratterizzato da vincoli temporali stringenti sia nei preparativi (checklist) sia nella giornata stessa dell'evento (timeline).

### B. Frasi per Concetto / Macro-Area

#### 1. Persone, Coppie e Staff Aziendale
- Il sistema censisce le persone fisiche mediante Codice Fiscale, nome, cognome, indirizzo email personale e recapito telefonico.
- Una coppia committente è identificata da uno username univoco ed è composta da esattamente due persone fisiche censite nel sistema (coniuge 1 e coniuge 2). La coppia indica una data prevista per le nozze e un budget indicativo di spesa.
- L'agenzia impiega dipendenti (specializzazione di Persona), per ciascuno dei quali memorizza l'email aziendale, la data di assunzione, la data eventuale di fine rapporto e lo stato lavorativo (attivo, sospeso, dimesso).
- I dipendenti possono ricoprire più ruoli professionali contemporaneamente (es. Senior Planner, Assistente, Coordinatore on-site, Amministrativo). Ciascun ruolo stabilisce il numero massimo di eventi contemporanei che un dipendente può seguire.
- A ogni coppia viene assegnato un wedding planner disponibile dello staff. Il sistema memorizza lo storico completo delle assegnazioni (data inizio, data fine, motivo cambio e flag di assegnazione attiva corrente, al massimo una attiva per coppia).
- Il calendario del personale è gestito tramite periodi di disponibilità e indisponibilità con date di inizio e fine, motivate da causali codificate (ferie, malattia, congedo, ecc.).

#### 2. Evento e Location
- Un evento rappresenta la celebrazione delle nozze di una coppia in una data determinata. È caratterizzato da budget approvato definitivo, numero invitati previsti, numero invitati confermati, tipologia di cerimonia (civile, religiosa, simbolica, all'aperto) e stato operativo.
- Un evento può svolgersi presso una o più location (identificate da nome e indirizzo, con capienza massima e prezzo di locazione), con indicazione della fascia oraria (orario inizio e fine previsti).

#### 3. Fornitori, Preventivi (1:N) e Contratti
- L'agenzia gestisce un catalogo di fornitori esterni (identificati da Partita IVA, con ragione sociale, recapiti, zona di operatività, stato attivo/bloccato e valutazione agenzia), suddivisi per categoria merceologica.
- Per ogni fornitore si conserva lo storico delle convenzioni e collaborazioni con l'agenzia (date di vigenza, stato accordo e valutazione qualitativa).
- Per ciascun evento, il dipendente responsabile richiede uno o più preventivi ai fornitori. Ogni preventivo è intestato a uno specifico evento (relazione 1:N dall'evento) ed è identificato dal numero progressivo interno al fornitore, con data emissione, data scadenza, importo offerto e stato.
- L'accettazione di un preventivo genera esattamente un contratto formale con data firma, importo definitivo concordato, acconto, saldo, stato pagamenti e penali.

#### 4. Ospiti, Partecipazioni, Tavoli e Bomboniere
- Gli ospiti dell'evento sono persone fisiche censite come invitati (specializzazione di Persona con l'indicazione della relazione con la coppia).
- La partecipazione a uno specifico evento è formalizzata dall'entità reificata Partecipazione, che traccia lo stato di conferma (CONFERMATO, RIFIUTATO, IN_ATTESA), allergie, preferenze pasto, necessità di navetta/trasporto e note personali.
- L'evento definisce la disposizione dei tavoli nella sala (identificati da codice/nome per evento con capienza). A ogni tavolo possono sedere solo invitati con partecipazione confermata.
- All'evento sono associate bomboniere suddivise per tipologia e target.

#### 5. Timeline della Giornata delle Nozze
- Per ogni evento è istituita una timeline oraria coordinata per la regia della giornata.
- La timeline si articola in singole attività orarie identificate dall'orario di inizio, con durata in minuti, titolo, descrizione, luogo specifico nella location, stato di avanzamento, note per lo staff, note per gli sposi e la figura del personale responsabile del coordinamento.

#### 6. Template e Checklist Organizzativa
- L'amministratore configura i modelli di pianificazione (Template Checklist) suddivisi per tipologia di rito, composti da voci di template con titolo, descrizione, priorità, fase organizzativa e giorni di anticipo rispetto all'evento (`giorni_prima`).
- All'apertura dell'evento viene creata la checklist operativa (1:1 con l'evento). Le attività della checklist vengono derivate automaticamente calcolando la scadenza precisa:
  $$\text{Scadenza} = \text{EVENTO.Data} - \text{VOCE\_TEMPLATE.GiorniPrima}$$
- Ciascuna attività della checklist traccia la data di completamento effettiva (`DataCompletamento`), consentendo il calcolo metrico dei ritardi rispetto alla scadenza.

#### 7. Lista Nozze, Regali e Quote
- L'evento include una lista nozze con indicazione del valore economico complessivo desiderato e del totale raccolto.
- I regali sono voci della lista nozze provviste di prezzo, eventuale negozio/link web, stato e modalità di frazionamento (`INTERO` per beni indivisibili, `QUOTE_LIBERE` o `QUOTE_FISSE` per fondi aperti come il viaggio di nozze).
- Gli invitati registrati all'evento (sia che abbiano confermato o meno la partecipazione fisica) effettuano donazioni o prenotazioni collegando la loro Partecipazione al Regalo, con importo quota, timestamp e biglietto di auguri.

#### 8. Comunicazioni, Appuntamenti e Portfolio
- Il sistema registra tutte le comunicazioni scambiate con la coppia (timestamp, mittente, oggetto, testo, argomento e allegati) e gli appuntamenti (modalità, durata, resoconto).
- Al termine dell'evento (stato completato), la coppia compila la recensione con voto e tag di stile, e l'evento viene arricchito con la galleria fotografica per il portfolio pubblico.

---

## 1.5 Requisiti Funzionali e Operazioni sui Dati

### Operazioni Transazionali
1. **OP-01:** Registrazione di una nuova coppia con associazione dei due coniugi (istanze di Persona) e contestuale assegnazione del primo wedding planner disponibile.
2. **OP-02:** Creazione dell'evento con date, budget e assegnazione delle location con rispettive fasce orarie.
3. **OP-03:** Istanziazione della checklist operativa a partire dal template del rito prescelto con calcolo delle scadenze tramite i giorni di anticipo.
4. **OP-04:** Censimento di un nuovo fornitore nel catalogo e associazione alla categoria di pertinenza.
5. **OP-05:** Richiesta di preventivo a un fornitore per un determinato evento (relazione 1:N).
6. **OP-06:** Approvazione di un preventivo con stipula del contratto fornitore e registrazione dell'acconto.
7. **OP-07:** Inserimento di un invitato e creazione della partecipazione all'evento con preferenze menù e intolleranze.
8. **OP-08:** Conferma RSVP dell'ospite e assegnazione del posto al tavolo nel rispetto della capienza massima.
9. **OP-09:** Creazione della timeline della giornata con assegnazione dei momenti orari al coordinatore di staff.
10. **OP-10:** Inserimento di regali nella lista nozze e registrazione dei versamenti di quote da parte delle partecipazioni invitate.
11. **OP-11:** Completamento di un'attività della checklist con memorizzazione della data di completamento effettiva.
12. **OP-12:** Chiusura evento a completato, inserimento della recensione della coppia e archiviazione delle fotografie a portfolio.

### Interrogazioni Statistiche Direzionali (Query Complesse)
1. **STAT-01:** Analisi fornitori maggiormente contrattualizzati per categoria nell'ultimo anno, con totale contratti, fatturato complessivo e importo medio.
2. **STAT-02:** Monitoraggio dello scostamento percentuale tra budget preventivo approvato e spesa effettiva impegnata nei contratti, evidenziando gli eventi oltre la soglia di allerta.
3. **STAT-03:** Calcolo del tasso di conversione commerciale (contratti stipulati / preventivi emessi) per ciascun fornitore.
4. **STAT-04:** Produttività e gradimento dei wedding planner: individuazione del dipendente con il maggior numero di eventi gestiti con successo ponderato con il punteggio medio a portfolio.
5. **STAT-05:** Benchmark di costo medio, affluenza effettiva e soddisfazione suddiviso per tipologia di cerimonia.
6. **STAT-06:** Frequenza d'uso e capienza media effettiva delle location per tipologia di matrimonio.
7. **STAT-07:** Monitoraggio ritardi checklist: calcolo della percentuale di attività completate oltre la scadenza o attualmente scadute, aggregate per fase organizzativa e rito.
8. **STAT-08:** Analisi degli ospiti ricorrenti: individuazione degli invitati che hanno preso parte a più matrimoni gestiti dall'agenzia con aggregazione delle quote totali donate nelle liste nozze.

---

# PARTE 2: PROGETTAZIONE CONCETTUALE

## 2.1 Principi Metodologici di Modellazione
1. **Gerarchia di Generalizzazione `PERSONA`:** Tutti i soggetti umani (`DIPENDENTE`, `INVITATO`, e i componenti della `COPPIA`) condividono l'anagrafica di base (`CodiceFiscale`, `Nome`, `Cognome`, `Email`, `Telefono`). `DIPENDENTE` e `INVITATO` sono specializzazioni gerarchiche esclusive o sovrapponibili.
2. **Collegamento tra `COPPIA` e `PERSONA`:** La `COPPIA` è l'entità committente formata da esattamente due persone. È collegata a `PERSONA` tramite l'associazione `CONIUGI` con cardinalità `(2, 2)` da `COPPIA` a `PERSONA` e `(0, 1)` da `PERSONA` a `COPPIA`. Nella traduzione logica, `COPPIA` conterrà due chiavi esterne non nulle: `CF_Coniuge1` e `CF_Coniuge2` con vincolo `CHECK (CF_Coniuge1 <> CF_Coniuge2)`.
3. **Ruoli Multipli e Assegnazioni del Personale:** L'associazione tra `DIPENDENTE` e `RUOLO` è molti-a-molti ($N:M$, `ricopre`), mentre l'assegnazione storica dello staff all'evento avviene tramite l'entità `ASSEGNAZIONE` collegata a `DIPENDENTE`, `EVENTO` e `RUOLO`.
4. **Assoluto Divieto di ID Surrogati (`int id PK`):** Nessun identificatore artificiale. Si utilizzano chiavi naturali o identificatori esterni (misti o puri) tramite associazioni identificanti con cardinalità `(1, 1)`.
5. **Reificazione di Associazioni:** `PARTECIPAZIONE`, `QUOTA_REGALO`, `ASSEGNAZIONE`, `INCARICO`.

---

## 2.2 Schema Scheletro E/R

```
                  +-------------------+
                  |      PERSONA      |
                  +-------------------+
                    ^       |       ^
             (IS-A) |       | (2,2) | (IS-A)
       +------------+       |       +------------+
       |                    v                    |
+--------------+     +--------------+     +--------------+
|  DIPENDENTE  |     |    COPPIA    |     |   INVITATO   |
+--------------+     +--------------+     +--------------+
   |        |               |                    |
(N,M)     (1,N)           (1,N)                (1,N)
   v        v               v                    v
[RUOLO] [ASSEGN.] ------> [EVENTO] ----------> [PARTECIPAZIONE]
                            |                     |       |
                    +-------+-------+             |       |
                    |       |       |             v       v
                    v       v       v          [TAVOLO] [BOMB.]
                [LOCAT.] [TIMEL.] [CHECK.]        |
                            |       |             |
                            v       v             v
                         [ATT_TL] [ATT_CK] <--- [PRENOTAZIONE]
                                    ^             |
                                    |             v
                              [VOCE_TPL]       [REGALO]
                                    ^             ^
                                    |             |
                              [TPL_CHECK.]     [LISTA_NOZZE]
```

### Schema Concettuale Finale (DB-MAIN — 34 Entità, 45 Associazioni)

![Schema Concettuale E/R Completo (DB-MAIN)](../../relazione/img/er-completo.png)

> **Raffinamenti dallo schema scheletro allo schema finale (`er/wedding-planner.lun`):**
> - Gerarchia totale e sovrapposta $(t, o)$ su `PERSONA` con sottotipi `DIPENDENTE`, `CONIUGE` (neutro) e `INVITATO`.
> - Sostituzione di `DISPONIBILITA` con l'entità più snella `ASSENZA` collegata a `MOTIVO_ASSENZA`.
> - Introduzione di `PACCHETTO`, `INCARICO` e `PAGAMENTO` per modellare i ricavi diretti dell'agenzia (integrati da `CONTRATTO.commissione_agenzia`).
> - Eliminazione delle entità wrapper `TIMELINE` e `CHECKLIST` e dei template sulla timeline: resta il template su 3 livelli per la checklist (`TEMPLATE_CHECKLIST` → `VOCE_CHECKLIST` → `ATTIVITA_CHECKLIST`, legato a `TIPO_CERIMONIA`), mentre `ATTIVITA_TIMELINE` è collegata direttamente a `EVENTO` con gruppo esclusivo `exact-1` tra `DIPENDENTE` e `FORNITORE`.
> - Trasformazione di `PRENOTAZIONE` in entità `QUOTA_REGALO` collegata `(1,1)` a `PARTECIPAZIONE` (ammette donazioni anche da invitati assenti) e `(0,1)` a `REGALO` (ammette quote monetarie libere).
> - Eliminazione del flag statico `FORNITORE.Attivo`: la validità del fornitore è gestita dinamicamente tramite lo storico `COLLABORAZIONE.Stato`.

---

## 2.3 Dizionario Completo delle Entità (34 Entità)

| Entità | Descrizione | Identificatore | Attributi |
|---|---|---|---|
| `PERSONA` | Generalizzazione $(t, o)$ che unifica dipendenti, coniugi e invitati. | `CF` | `CF`, `nome`, `cognome`, `email[0-1]`, `telefono[0-1]` |
| `DIPENDENTE` | Sottotipo: membro dello staff interno dell'agenzia. | `CF` (da `PERSONA`) | `data_assunzione`, `data_fine_rapporto[0-1]` |
| `CONIUGE` | Sottotipo neutro: componente di una coppia committente. | `CF` (da `PERSONA`) | Nessun attributo proprio (eredita da `PERSONA`) |
| `INVITATO` | Sottotipo: ospite censito per almeno un matrimonio. | `CF` (da `PERSONA`) | `fascia_eta` |
| `RUOLO` | Mansione operativa aziendale con soglia di carico. | `nome` | `nome`, `descrizione[0-1]`, `max_eventi_contemporanei` |
| `MOTIVO_ASSENZA` | Causale codificata di indisponibilità del personale. | `categoria` | `categoria`, `descrizione[0-1]`, `remunerata` |
| `ASSENZA` | Periodo di indisponibilità registrato da un dipendente. | `(DIPENDENTE, data_inizio)` | `data_inizio`, `data_fine`, `note[0-1]` |
| `ASSEGNAZIONE` | Storico assegnazione dipendente-evento con ruolo ricoperto. | `(DIPENDENTE, EVENTO, data_inizio)` | `data_inizio`, `data_fine[0-1]`, `motivo_cambio[0-1]` |
| `COPPIA` | Soggetto committente formato da due coniugi distinti. | `(coniuge_1, coniuge_2)`; alternativo: `username` | `username`, `data_registrazione`, `data_prevista[0-1]`, `budget_indicativo[0-1]` |
| `COMUNICAZIONE` | Messaggio formale scambiato tra coppia e planner. | `(COPPIA, data_ora)` | `data_ora`, `direzione`, `oggetto`, `contenuto`, `argomento`, `allegati[0-1][N]` |
| `APPUNTAMENTO` | Incontro di consulenza in sede o da remoto con la coppia. | `(COPPIA, data_ora)` | `data_ora`, `modalita`, `luogo[0-1]`, `durata_minuti`, `resoconto[0-1]` |
| `TIPO_CERIMONIA` | Tipologia di rito (civile, religioso, simbolico, ecc.). | `nome` | `nome`, `descrizione[0-1]` |
| `EVENTO` | Progetto nuziale o evento correlato organizzato per la coppia. | `(COPPIA, data)` | `data`, `tipologia`, `budget_approvato`, `n_invitati_previsti`, `n_invitati_confermati`, `stato` |
| `LOCATION` | Struttura ricettiva o sede fisica convenzionata. | `(nome, indirizzo)` | `nome`, `indirizzo (via, civico, citta, cap)`, `capienza_max`, `prezzo_affitto`, `servizi_inclusi[0-1][N]` |
| `TAVOLO` | Tavolo della sala ricevimento associato all'evento. | `(EVENTO, nome)` | `nome`, `capienza`, `posizione[0-1]` |
| `PACCHETTO` | Servizio standard dell'agenzia (es. Full, Partial, Day-of). | `nome` | `nome`, `descrizione[0-1]`, `prezzo_base` |
| `INCARICO` | Contratto di mandato tra coppia e agenzia per un evento. | `EVENTO` (1:1) | `data_firma`, `compenso_pattuito`, `stato` |
| `PAGAMENTO` | Versamento effettuato dalla coppia per saldare l'incarico. | `(INCARICO, data)` | `data`, `importo`, `tipo`, `metodo` |
| `CATEGORIA_FORNITORE` | Settore merceologico dei fornitori (Catering, Foto, ecc.). | `nome` | `nome`, `descrizione[0-1]` |
| `FORNITORE` | Impresa partner esterna per servizi nuziali. | `partita_iva` | `partita_iva`, `ragione_sociale`, `email`, `telefono`, `zona_operativa`, `valutazione_interna[0-1]` |
| `COLLABORAZIONE` | Storico convenzioni contrattuali tra agenzia e fornitore. | `(FORNITORE, data_inizio)` | `data_inizio`, `data_fine[0-1]`, `stato`, `valutazione[0-1]`, `note[0-1]` |
| `PREVENTIVO` | Offerta economica proposta da un fornitore per un evento. | `(FORNITORE, numero)` | `numero`, `data_emissione`, `importo`, `descrizione_servizi`, `stato` |
| `CONTRATTO` | Accordo vincolante generato da un preventivo accettato. | `PREVENTIVO` (1:1) | `data_firma`, `importo_definitivo`, `acconto`, `saldo`, `stato_pagamento`, `penali[0-1]`, `commissione_agenzia[0-1]` |
| `TEMPLATE_CHECKLIST` | Modello di pianificazione associato a un tipo di cerimonia. | `nome` | `nome`, `descrizione[0-1]` |
| `VOCE_CHECKLIST` | Attività standard di template con anticipo in giorni. | `(TEMPLATE_CHECKLIST, titolo)` | `titolo`, `descrizione[0-1]`, `fase`, `priorita`, `giorni_prima` |
| `ATTIVITA_CHECKLIST` | Compito operativo dell'evento con scadenza e completamento. | `(EVENTO, titolo)` | `titolo`, `descrizione[0-1]`, `fase`, `priorita`, `scadenza`, `data_completamento[0-1]` |
| `ATTIVITA_TIMELINE` | Momento della scaletta oraria del giorno dell'evento. | `(EVENTO, orario_previsto, titolo)` | `titolo`, `orario_previsto`, `durata_minuti`, `luogo[0-1]`, `stato`, `nota_staff[0-1]`, `nota_coppia[0-1]` |
| `BOMBONIERA` | Tipologia di omaggio previsto per gli invitati. | `tipologia` | `tipologia`, `descrizione[0-1]`, `target` |
| `PARTECIPAZIONE` | Invito e stato di presenza di un ospite ad un evento. | `(INVITATO, EVENTO)` | `stato`, `relazione_sposi`, `allergie[0-1][N]`, `preferenza_menu[0-1]`, `trasporto`, `presente[0-1]`, `note[0-1]` |
| `LISTA_NOZZE` | Registro doni e riepilogo raccolta fondi dell'evento. | `EVENTO` (1:1) | `totale_desiderato`, `totale_raccolto`, `note[0-1]` |
| `REGALO` | Singolo articolo o voce desiderata nella lista nozze. | `(LISTA_NOZZE, nome)` | `nome`, `descrizione[0-1]`, `prezzo`, `tipologia`, `link[0-1]`, `negozio[0-1]`, `stato` |
| `QUOTA_REGALO` | Contributo economico versato da un invitato (su regalo o libero). | `(PARTECIPAZIONE, data_prenotazione)` | `quota`, `messaggio_auguri[0-1]`, `data_prenotazione`, `stato` |
| `RECENSIONE` | Valutazione rilasciata dalla coppia a evento completato. | `EVENTO` (1:1) | `voto`, `testo[0-1]`, `data`, `tag_stile[0-1][N]`, `stagione` |
| `FOTO` | Scatto fotografico ufficiale archiviato nel portfolio evento. | `(EVENTO, percorso_file)` | `percorso_file`, `didascalia[0-1]`, `autore[0-1]`, `data_scatto[0-1]` |

---

## 2.4 Dizionario Completo delle Associazioni (45 Associazioni)

| Associazione | Entità A (Card.) | Entità B (Card.) | Significato e Attributi |
|---|---|---|---|
| `coniuge_1` | `CONIUGE` `(0, N)` | `COPPIA` `(1, 1)` | Primo coniuge componente della coppia. |
| `coniuge_2` | `CONIUGE` `(0, N)` | `COPPIA` `(1, 1)` | Secondo coniuge componente della coppia. |
| `ricopre` | `DIPENDENTE` `(1, N)` | `RUOLO` `(0, N)` | Abilitazione del dipendente ai ruoli aziendali. |
| `registra` | `DIPENDENTE` `(0, N)` | `ASSENZA` `(1, 1)` | Associazione identificante delle assenze del dipendente. |
| `motivata_da` | `ASSENZA` `(1, 1)` | `MOTIVO_ASSENZA` `(0, N)` | Causale associata al periodo di assenza. |
| `seguito_da` | `EVENTO` `(1, N)` | `ASSEGNAZIONE` `(1, 1)` | Evento seguito tramite assegnazione di staff. |
| `incaricato` | `DIPENDENTE` `(0, N)` | `ASSEGNAZIONE` `(1, 1)` | Dipendente incaricato nell'assegnazione. |
| `in_ruolo` | `ASSEGNAZIONE` `(1, 1)` | `RUOLO` `(0, N)` | Ruolo specifico svolto dal dipendente nell'evento. |
| `corrispondenza` | `COPPIA` `(0, N)` | `COMUNICAZIONE` `(1, 1)` | Comunicazione afferente alla coppia (identificante). |
| `gestisce` | `DIPENDENTE` `(0, N)` | `COMUNICAZIONE` `(1, 1)` | Planner che gestisce il messaggio. |
| `incontra` | `COPPIA` `(0, N)` | `APPUNTAMENTO` `(1, 1)` | Appuntamento fissato con la coppia (identificante). |
| `conduce` | `DIPENDENTE` `(0, N)` | `APPUNTAMENTO` `(1, 1)` | Dipendente che conduce la consulenza. |
| `organizza` | `COPPIA` `(0, N)` | `EVENTO` `(1, 1)` | Identifica gli eventi organizzati dalla coppia, che può essere registrata prima di fissare il primo evento. |
| `di_tipo` | `EVENTO` `(0, 1)` | `TIPO_CERIMONIA` `(0, N)` | Rito associato all'evento (civile, religioso, ecc.). |
| `si_svolge` | `EVENTO` `(1, N)` | `LOCATION` `(0, N)` | Sedi in cui si svolge l'evento. Attributi: `ora_inizio`, `ora_fine`, `uso`. |
| `disposizione` | `EVENTO` `(0, N)` | `TAVOLO` `(1, 1)` | Tavoli allestiti per l'evento (identificante). |
| `include` | `PACCHETTO` `(0, N)` | `CATEGORIA_FORNITORE` `(0, N)` | Categorie di fornitori comprese nel pacchetto agenzia. |
| `affidato` | `EVENTO` `(0, 1)` | `INCARICO` `(1, 1)` | Incarico formale agenzia-coppia sull'evento. |
| `secondo` | `INCARICO` `(1, 1)` | `PACCHETTO` `(0, N)` | Pacchetto commerciale scelto per l'incarico. |
| `saldato_con` | `INCARICO` `(0, N)` | `PAGAMENTO` `(1, 1)` | Pagamenti effettuati a saldo dell'incarico. |
| `appartiene` | `FORNITORE` `(1, 1)` | `CATEGORIA_FORNITORE` `(0, N)` | Settore merceologico di appartenenza del fornitore. |
| `storico` | `FORNITORE` `(1, N)` | `COLLABORAZIONE` `(1, 1)` | Convenzioni storiche del fornitore (identificante). |
| `emette` | `FORNITORE` `(0, N)` | `PREVENTIVO` `(1, 1)` | Fornitore emittente del preventivo (identificante). |
| `per_evento` | `EVENTO` `(0, N)` | `PREVENTIVO` `(1, 1)` | Evento cui si riferisce la proposta economica. |
| `richiede` | `DIPENDENTE` `(0, N)` | `PREVENTIVO` `(1, 1)` | Planner che ha sollecitato il preventivo. |
| `genera` | `PREVENTIVO` `(0, 1)` | `CONTRATTO` `(1, 1)` | Formalizzazione del contratto da preventivo accettato. |
| `checklist_per` | `TEMPLATE_CHECKLIST` `(1, 1)` | `TIPO_CERIMONIA` `(0, N)` | Template checklist associato al tipo di rito. |
| `composto_da` | `TEMPLATE_CHECKLIST` `(1, N)` | `VOCE_CHECKLIST` `(1, 1)` | Voci standard che compongono il template. |
| `checklist` | `EVENTO` `(0, N)` | `ATTIVITA_CHECKLIST` `(1, 1)` | Attività operative nella checklist dell'evento. |
| `generata_da` | `VOCE_CHECKLIST` `(0, N)` | `ATTIVITA_CHECKLIST` `(0, 1)` | Tracciamento opzionale della voce template sorgente. |
| `responsabile` | `DIPENDENTE` `(0, N)` | `ATTIVITA_CHECKLIST` `(1, 1)` | Dipendente responsabile della scadenza checklist. |
| `coinvolge` | `FORNITORE` `(0, N)` | `ATTIVITA_CHECKLIST` `(0, 1)` | Eventuale fornitore coinvolto nell'attività. |
| `timeline` | `EVENTO` `(0, N)` | `ATTIVITA_TIMELINE` `(1, 1)` | Voci della regia oraria del giorno dell'evento. |
| `gestita_da` | `DIPENDENTE` `(0, N)` | `ATTIVITA_TIMELINE` `(0, 1)` | Dipendente supervisore (gruppo esclusivo `exact-1`). |
| `svolta_da` | `FORNITORE` `(0, N)` | `ATTIVITA_TIMELINE` `(0, 1)` | Fornitore esecutore (gruppo esclusivo `exact-1`). |
| `invitato_a` | `INVITATO` `(1, N)` | `PARTECIPAZIONE` `(1, 1)` | Persona fisica invitata all'evento. |
| `lista_invitati` | `EVENTO` `(0, N)` | `PARTECIPAZIONE` `(1, 1)` | Lista degli invitati dell'evento. |
| `siede` | `PARTECIPAZIONE` `(0, 1)` | `TAVOLO` `(0, N)` | Assegnazione del partecipante al tavolo. |
| `riceve` | `PARTECIPAZIONE` `(0, 1)` | `BOMBONIERA` `(0, N)` | Tipologia di bomboniera assegnata all'ospite. |
| `ha_lista` | `EVENTO` `(0, 1)` | `LISTA_NOZZE` `(1, 1)` | Lista nozze associata al matrimonio. |
| `contiene` | `LISTA_NOZZE` `(0, N)` | `REGALO` `(1, 1)` | Articoli inseriti nella lista nozze. |
| `versa_quota` | `PARTECIPAZIONE` `(0, N)` | `QUOTA_REGALO` `(1, 1)` | Quota versata da un invitato (anche se assente). |
| `destinata_a` | `REGALO` `(0, N)` | `QUOTA_REGALO` `(0, 1)` | Regalo destinatario (assente per quote libere). |
| `valutato` | `EVENTO` `(0, 1)` | `RECENSIONE` `(1, 1)` | Recensione rilasciata dalla coppia post-evento. |
| `galleria` | `EVENTO` `(0, N)` | `FOTO` `(1, 1)` | Raccolta fotografica ufficiale dell'evento. |

---

## 2.5 Vincoli Non Esprimibili nello Schema Concettuale (18 Vincoli Inespressi)

1. **[V-01] Distinzione dei Coniugi:** `coniuge_1.CF < coniuge_2.CF` (ordinamento canonico per evitare duplicati simmetrici).
2. **[V-02] Eleggibilità del Donatore:** Ogni `QUOTA_REGALO` è legata a una `PARTECIPAZIONE` dell'evento (ammessa anche per invitati assenti o quote libere senza `REGALO`).
3. **[V-03] Capienza Economica Regalo:** La somma delle `QUOTA_REGALO` confermate su un `REGALO` non può superare `REGALO.prezzo` (e per `INTERO` è ammessa al più una quota pari al prezzo).
4. **[V-04] Non Sovrapposizione delle Assenze:** Per uno stesso dipendente, non possono esistere due `ASSENZA` con intervalli `[data_inizio, data_fine]` sovrapposti (`data_inizio <= data_fine`).
5. **[V-05] Abilitazione e Disponibilità Staff:** Un dipendente può essere assegnato (`ASSEGNAZIONE`) solo a un ruolo che `ricopre` e non deve essere in `ASSENZA` nella data dell'evento.
6. **[V-06] Limite Carico Contemporaneo per Ruolo:** Il numero di assegnazioni attive su eventi aperti (`in_pianificazione`, `confermato`) per `(dipendente, ruolo)` non può superare `RUOLO.max_eventi_contemporanei`.
7. **[V-07] Unicità Assegnazione Attiva per Evento e Ruolo:** Per uno stesso `(EVENTO, RUOLO)` può esistere al più un'assegnazione attiva (`data_fine IS NULL`).
8. **[V-08] Coerenza Temporale Utilizzo Location:** `ora_inizio < ora_fine` su `si_svolge` e nessuna sovrapposizione oraria sulla stessa `LOCATION` nella medesima data.
9. **[V-09] Capienza Complessiva Location vs Invitati:** `EVENTO.n_invitati_confermati <= LOCATION.capienza_max` (lasciato a valutazione applicativa/operativa per ammettere riti civili in sale più piccole).
10. **[V-10] Assegnazione Tavolo Vincolata a RSVP Confermato:** Un partecipante può avere `siede` valorizzato solo se `stato = 'CONFERMATO'`.
11. **[V-11] Capienza Massima del Tavolo:** Il numero di partecipanti seduti al tavolo `t` non può superare `t.capienza`.
12. **[V-12] Validità Collaborazione Fornitore:** Un `CONTRATTO` può essere stipulato solo con un `FORNITORE` avente una `COLLABORAZIONE` in stato `'attiva'`.
13. **[V-13] Coerenza Economica e Temporale del Contratto:** Il `PREVENTIVO` deve essere `'accettato'`, `CONTRATTO.data_firma <= EVENTO.data` e `acconto + saldo = importo_definitivo`.
14. **[V-14] Coerenza Pagamenti dell'Incarico:** `INCARICO.data_firma <= EVENTO.data` e la somma dei `PAGAMENTO.importo` non può superare `INCARICO.compenso_pattuito`.
15. **[V-15] Scadenza Attività Checklist:** `scadenza = EVENTO.data - VOCE_CHECKLIST.giorni_prima <= EVENTO.data`.
16. **[V-16] Esclusività Responsabile Timeline (`exact-1`):** Ogni `ATTIVITA_TIMELINE` ha esattamente un responsabile tra `DIPENDENTE` (`gestita_da`) e `FORNITORE` (`svolta_da`).
17. **[V-17] Recensione Post-Evento:** Una `RECENSIONE` (`1 <= voto <= 5`) può essere registrata solo per eventi con `stato = 'completato'` e `RECENSIONE.data >= EVENTO.data`.
18. **[V-18] Chiusura Evento:** Il passaggio di `EVENTO.stato` a `'completato'` richiede che non vi siano pendenze operative/contabili (lasciato a valutazione dell'agenzia).
