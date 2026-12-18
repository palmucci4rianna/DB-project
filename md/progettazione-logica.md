# Progettazione Logica della Base di Dati: Wedding Planner
## Documentazione Tecnica e Metodologica (Capitolo 3 della Relazione)
**Corso di Basi di Dati — Università di Bologna (Prof. D. Maio, Prof.ssa A. Franco)**

---

# 1. Introduzione Metodologica

La fase di **Progettazione Logica** traduce lo Schema Concettuale E/R definitivo ([`er/wedding-planner.lun`](../er/wedding-planner.lun), 34 entità e 45 associazioni) nello Schema Relazionale normalizzato per **MySQL 8.0 (InnoDB)**:

1. **Stima dei Volumi dei Dati** a regime quinquennale (40 matrimoni/anno, 200 eventi totali).
2. **Tabella delle Operazioni e Frequenze** (13 operazioni interattive OLTP + 8 statistiche batch OLAP).
3. **Schemi di Navigazione e Tabelle degli Accessi** ($L=1$, $S=2$).
4. **Analisi Quantitativa delle Ridondanze** (4 candidati: 2 accettati, 2 scartati).
5. **Ristrutturazione dello Schema E/R** (eliminazione gerarchie IS-A, attributi composti/multivalore, scelta delle chiavi).
6. **Schema Relazionale Finale** e **Query SQL Analitiche**.

---

# 2. Stima dei Volumi dei Dati

| Concetto | Tipologia | Volume (Tuple) | Motivazione e Criteri di Stima |
| :--- | :--- | :---: | :--- |
| **`PERSONA`** | Entità (Radice) | **26.000** | 500 Coniugi, 10 Dipendenti, 25.490 Invitati unici |
| **`CONIUGE`** | Sottotipo | **500** | 250 coppie registrate (2 coniugi per coppia) |
| **`DIPENDENTE`** | Sottotipo | **10** | Staff interno (planner, assistenti, coordinatori) |
| **`INVITATO`** | Sottotipo | **25.000** | Anagrafica globale ospiti |
| **`RUOLO`** | Entità | **4** | Mansioni aziendali codificate |
| **`ricopre`** | Assoc. $N:M$ | **16** | Media 1.6 ruoli abilitati per dipendente |
| **`MOTIVO_ASSENZA`** | Entità | **8** | Causali di indisponibilità |
| **`ASSENZA`** | Entità Debole | **400** | Storico assenze (8/anno per dipendente in 5 anni) |
| **`ASSEGNAZIONE`** | Entità | **400** | Storico assegnazioni staff-evento con ruolo |
| **`COPPIA`** | Entità | **250** | 200 eventi realizzati + 50 in pianificazione |
| **`COMUNICAZIONE`** | Entità Debole | **3.000** | Media 12 comunicazioni per coppia |
| **`APPUNTAMENTO`** | Entità Debole | **1.250** | Media 5 incontri di consulenza per coppia |
| **`TIPO_CERIMONIA`** | Entità | **6** | Tipologie di rito (Civile, Religioso, Simbolico, ecc.) |
| **`EVENTO`** | Entità Debole | **200** | 40 matrimoni/anno $\times$ 5 anni |
| **`LOCATION`** | Entità | **25** | Sedi e ville convenzionate |
| **`si_svolge`** | Assoc. $N:M$ | **400** | Media 2 location utilizzate per matrimonio |
| **`TAVOLO`** | Entità Debole | **2.400** | Media 12 tavoli per ricevimento |
| **`PACCHETTO`** | Entità | **4** | Pacchetti agenzia (Full, Partial, Day-Of, Luxury) |
| **`include`** | Assoc. $N:M$ | **20** | Categorie fornitori comprese nei pacchetti |
| **`INCARICO`** | Entità (1:1) | **200** | 1 mandato contrattuale coppia-agenzia per evento |
| **`PAGAMENTO`** | Entità Debole | **500** | Media 2.5 rate (acconto, intermedio, saldo) per incarico |
| **`CATEGORIA_FORNITORE`** | Entità | **8** | Settori merceologici |
| **`FORNITORE`** | Entità | **60** | Fornitori partner accreditati |
| **`COLLABORAZIONE`** | Entità Debole | **120** | Storico convenzioni stipulate |
| **`PREVENTIVO`** | Entità Debole | **1.200** | Media 6 preventivi richiesti per evento |
| **`CONTRATTO`** | Entità (1:1) | **600** | 50% conversione (3 contratti/evento) |
| **`TEMPLATE_CHECKLIST`** | Entità | **6** | 1 template standard per tipo di cerimonia |
| **`VOCE_CHECKLIST`** | Entità Debole | **180** | Media 30 voci per template |
| **`ATTIVITA_CHECKLIST`** | Entità Debole | **6.000** | Media 30 attività operative per evento |
| **`ATTIVITA_TIMELINE`** | Entità Debole | **2.400** | Media 12 momenti orari per evento |
| **`BOMBONIERA`** | Entità | **12** | Tipologie bomboniera a catalogo |
| **`PARTECIPAZIONE`** | Entità | **25.500** | Media ~127 invitati/evento |
| **`LISTA_NOZZE`** | Entità (1:1) | **200** | 1 lista nozze per matrimonio |
| **`REGALO`** | Entità Debole | **1.600** | Media 8 articoli per lista nozze |
| **`QUOTA_REGALO`** | Entità Debole | **10.000** | Media 50 donazioni/quote per evento |
| **`RECENSIONE`** | Entità (1:1) | **180** | Rilasciata dal 90% delle coppie |
| **`FOTO`** | Entità Debole | **1.800** | Media 9 foto ufficiali per evento |

---

# 3. Tabella delle Operazioni e Frequenze

| Codice | Descrizione dell'Operazione | Tipo | Frequenza ($F_{\text{anno}}$) |
| :--- | :--- | :---: | :--- |
| **OP-01** | Registrazione nuova coppia con due coniugi e apertura incarico/pacchetto | I | 24 / anno |
| **OP-02** | Creazione evento, assegnazione staff con ruolo e prenotazione location | I | 24 / anno |
| **OP-03** | Istanziazione automatica attività checklist da template | I | 24 / anno |
| **OP-04** | Inserimento fornitore con categoria e prima collaborazione | I | 12 / anno |
| **OP-05** | Richiesta preventivo a un fornitore per un evento | I | 240 / anno |
| **OP-06** | Accettazione preventivo, stipula contratto fornitore e registrazione pagamento | I | 120 / anno |
| **OP-07** | Censimento invitato e inserimento partecipazione (RSVP, allergie, menù) | I | 2.400 / anno |
| **OP-08** | Conferma RSVP (`CONFERMATO`) e assegnazione posto al tavolo | I | 1.200 / anno |
| **OP-09** | Inserimento voce regalo nella lista nozze | I | 360 / anno |
| **OP-10** | Registrazione quota regalo da invitato (su regalo o quota libera) | I | 1.800 / anno |
| **OP-11** | Chiusura attività checklist con registrazione data completamento | I | 1.200 / anno |
| **OP-12** | Inserimento attività nella timeline con responsabile esclusivo | I | 480 / anno |
| **OP-13** | Registrazione recensione e caricamento foto a portfolio post-evento | I | 36 / anno |
| **STAT-01**| Fornitori maggiormente contrattualizzati per categoria e spesa media | B | 12 / anno |
| **STAT-02**| Monitoraggio scostamento budget (Variance Analysis) per eventi attivi | B | 48 / anno |
| **STAT-03**| Tasso di conversione commerciale (preventivi $\rightarrow$ contratti) | B | 12 / anno |
| **STAT-04**| Analisi saturazione e capienza tavoli per ricevimento | B | 48 / anno |
| **STAT-05**| Avanzamento checklist operativa e tassi di ritardo per fase | B | 48 / anno |
| **STAT-06**| Distribuzione regali e avanzamento raccolta fondi lista nozze | B | 24 / anno |
| **STAT-07**| Profilassi allergenica e statistiche menù speciali per catering | B | 48 / anno |
| **STAT-08**| Tracciamento ospiti ricorrenti e totale quote donate nelle liste nozze | B | 24 / anno |

---

# 4. Tabelle degli Accessi ($L=1, S=2$)

### OP-08: Conferma RSVP e Assegnazione Tavolo ($F = 1.200/\text{anno}$)
| Tabella | Tipo | Accessi | Costo Unit. | Parziale |
| :--- | :---: | :---: | :---: | :---: |
| `PARTECIPAZIONE` | L | 1 | 1 | 1 |
| `TAVOLO` | L | 1 | 1 | 1 |
| `PARTECIPAZIONE` | L | 10 | 1 | 10 |
| `PARTECIPAZIONE` | S | 1 | 2 | 2 |
| **Totale Singolo / Annuo** | | | | **14 / 16.800** |

### OP-10: Registrazione Quota Regalo ($F = 1.800/\text{anno}$)
| Tabella | Tipo | Accessi | Costo Unit. | Parziale |
| :--- | :---: | :---: | :---: | :---: |
| `PARTECIPAZIONE` | L | 1 | 1 | 1 |
| `REGALO` | L | 1 | 1 | 1 |
| `QUOTA_REGALO` | L | 6 | 1 | 6 |
| `QUOTA_REGALO` | S | 1 | 2 | 2 |
| **Totale Singolo / Annuo** | | | | **10 / 18.000** |

### STAT-02: Variance Analysis Budget ($F = 48/\text{anno}$)
| Tabella | Tipo | Accessi | Costo Unit. | Parziale |
| :--- | :---: | :---: | :---: | :---: |
| `EVENTO` | L | 40 | 1 | 40 |
| `PREVENTIVO` | L | 240 | 1 | 240 |
| `CONTRATTO` | L | 120 | 1 | 120 |
| `SI_SVOLGE` | L | 80 | 1 | 80 |
| `LOCATION` | L | 80 | 1 | 80 |
| **Totale Singolo / Annuo** | | | | **560 / 26.880** |

---

# 5. Analisi Critica delle Ridondanze

| Attributo Ridondante | Entità | Costo $S_1$ (Senza) | Costo $S_2$ (Con) | Esito |
| :--- | :--- | :---: | :---: | :--- |
| **`totale_raccolto`** | `LISTA_NOZZE` | 273.600 | 14.400 | **ACCETTATA** ($-94.7\%$ accessi; aggiornata via trigger). |
| **`n_invitati_confermati`** | `EVENTO` | 307.200 | 8.400 | **ACCETTATA** ($-97.3\%$ accessi; aggiornata via trigger). |
| **`totale_versato`** | `INCARICO` | 1.200 | 2.500 | **SCARTATA** (media di sole 2.5 rate per incarico). |
| **`posti_occupati`** | `TAVOLO` | 14.400 | 10.800 | **SCARTATA** (evita lock di riga concorrenti nel seating). |

---

# 6. Ristrutturazione dello Schema E/R

1. **Eliminazione Gerarchia `PERSONA` $(t, o)$:**
   - `CONIUGE` $\rightarrow$ **collasso verso l'alto** in `PERSONA` (privo di attributi propri).
   - `DIPENDENTE` $\rightarrow$ **sostituzione con associazione** (tabella dedicata `DIPENDENTE` con PK `codice_fiscale` $\rightarrow$ `PERSONA`).
   - `INVITATO` $\rightarrow$ **sostituzione con associazione** (tabella dedicata `INVITATO(codice_fiscale, fascia_eta)` $\rightarrow$ `PERSONA`).
2. **Attributi composti e multivalore:** `LOCATION.indirizzo` appiattito; attributi `[0-N]` (`allergie`, `servizi_inclusi`, `allegati`, `tag_stile`) normalizzati in 1NF.
3. **Chiave di `COPPIA`:** Adottato l'identificatore naturale sintetico `username` come PK per evitare FK a 3--4 colonne su tutte le entità deboli, mantenendo `(cf_coniuge1, cf_coniuge2)` come chiave alternativa `UNIQUE` con `cf_coniuge1 < cf_coniuge2`.

---

# 7. Schema Relazionale Finale

Lo schema relazionale completo è formalizzato in dettaglio in [`relazione/capitolo3_logico.tex`](../relazione/capitolo3_logico.tex) (Sezione 7), allineato alle 34 entità e alle associazioni $N:M$ reificate (`RICOPRE`, `SI_SVOLGE`, `INCLUDE`).
