# Progettazione Concettuale della Base di Dati: Wedding Planner
## Documentazione Tecnica e Metodologica (Capitolo 2 della Relazione)
**Corso di Basi di Dati — Università di Bologna (Prof. D. Maio, Prof.ssa A. Franco)**

---

## 1. Strategia di Progettazione e Schema Scheletro

La progettazione concettuale è stata condotta adottando una **strategia mista** (*top-down* per i macro-concetti portanti + raffinamento *bottom-up* dagli attributi dell'intervista), portando alla definizione dello schema definitivo in DB-MAIN ([`er/wedding-planner.lun`](../er/wedding-planner.lun)) composto da **34 entità** e **45 associazioni**, suddiviso in 7 aree logiche:

1. **Area Persone e Gerarchia:** `PERSONA` con specializzazione totale e sovrapposta $(t, o)$ in `DIPENDENTE`, `CONIUGE` e `INVITATO`.
2. **Area Risorse Umane e Staff:** `RUOLO`, `ASSENZA`, `MOTIVO_ASSENZA`, `ASSEGNAZIONE` (con ruolo per singolo evento).
3. **Area Committenti e Consulenza:** `COPPIA`, `COMUNICAZIONE`, `APPUNTAMENTO`.
4. **Area Evento, Spazi e Contratti Agenzia:** `EVENTO`, `TIPO_CERIMONIA`, `LOCATION`, `TAVOLO`, `PACCHETTO`, `INCARICO`, `PAGAMENTO`.
5. **Area Fornitori e Acquisti:** `CATEGORIA_FORNITORE`, `FORNITORE`, `COLLABORAZIONE`, `PREVENTIVO`, `CONTRATTO`.
6. **Area Pianificazione e Regia:** `TEMPLATE_CHECKLIST`, `VOCE_CHECKLIST`, `ATTIVITA_CHECKLIST`, `ATTIVITA_TIMELINE`.
7. **Area Ospiti, Lista Nozze e Portfolio:** `PARTECIPAZIONE`, `BOMBONIERA`, `LISTA_NOZZE`, `REGALO`, `QUOTA_REGALO`, `RECENSIONE`, `FOTO`.

---

## 2. Raffinamenti Proposti e Schema Concettuale Finale

Principali raffinamenti dallo schema scheletro allo schema finale:
- **Gerarchia $(t, o)$ su `PERSONA`:** Unificazione anagrafica di `DIPENDENTE`, `CONIUGE` (neutro, senza distinzione di genere) e `INVITATO`.
- **Reificazione degli storici operativi:** `ASSEGNAZIONE` (storico planner-evento con ruolo), `ASSENZA` (indisponibilità con causale `MOTIVO_ASSENZA`) e `COLLABORAZIONE` (storico convenzioni fornitore, eliminando flag statici su `FORNITORE`).
- **Ricavi agenzia:** `PACCHETTO`, `INCARICO` e `PAGAMENTO` per i compensi dalla coppia, integrati da `CONTRATTO.commissione_agenzia`.
- **Checklist a template vs Timeline diretta:** Pattern a 3 livelli `TEMPLATE_CHECKLIST` → `VOCE_CHECKLIST` → `ATTIVITA_CHECKLIST` legato a `TIPO_CERIMONIA`; `ATTIVITA_TIMELINE` legata direttamente a `EVENTO` con gruppo esclusivo `exact-1` tra `DIPENDENTE` (`gestita_da`) e `FORNITORE` (`svolta_da`).
- **Lista Nozze flessibile (`QUOTA_REGALO`):** Entità collegata $(1,1)$ a `PARTECIPAZIONE` (ammette donazioni anche da invitati assenti) e $(0,1)$ a `REGALO` (ammette quote monetarie libere).

### Schema E/R Completo (DB-MAIN)

![Schema Concettuale E/R Completo](../er/er-completo.png)

---

## 3. Dizionario Completo delle Entità (34 Entità)

| Entità | Descrizione Semantica | Identificatore | Attributi Principali |
| :--- | :--- | :--- | :--- |
| **`PERSONA`** | Radice $(t, o)$ per dipendenti, coniugi e invitati | `CF` | `nome`, `cognome`, `email[0-1]`, `telefono[0-1]` |
| **`DIPENDENTE`** | Membro dello staff interno dell'agenzia | `CF` (da `PERSONA`) | `data_assunzione`, `data_fine_rapporto[0-1]` |
| **`CONIUGE`** | Componente neutro della coppia committente | `CF` (da `PERSONA`) | *(eredita da `PERSONA`)* |
| **`INVITATO`** | Ospite censito per almeno un matrimonio | `CF` (da `PERSONA`) | `fascia_eta` |
| **`RUOLO`** | Mansione aziendale con soglia di carico | `nome` | `descrizione[0-1]`, `max_eventi_contemporanei` |
| **`MOTIVO_ASSENZA`** | Causale codificata di assenza | `categoria` | `descrizione[0-1]`, `remunerata` |
| **`ASSENZA`** | Periodo di indisponibilità del dipendente | `(DIPENDENTE, data_inizio)` | `data_inizio`, `data_fine`, `note[0-1]` |
| **`ASSEGNAZIONE`** | Storico assegnazione dipendente-evento con ruolo | `(DIPENDENTE, EVENTO, data_inizio)` | `data_inizio`, `data_fine[0-1]`, `motivo_cambio[0-1]` |
| **`COPPIA`** | Soggetto committente formato da due coniugi | `(coniuge_1, coniuge_2)` | `data_registrazione`, `data_prevista[0-1]`, `budget_indicativo[0-1]` |
| **`COMUNICAZIONE`** | Messaggio formale tra coppia e planner | `(COPPIA, data_ora)` | `data_ora`, `direzione`, `oggetto`, `contenuto`, `argomento`, `allegati[0-1][N]` |
| **`APPUNTAMENTO`** | Consulenza in sede o da remoto | `(COPPIA, data_ora)` | `data_ora`, `modalita`, `luogo[0-1]`, `durata_minuti`, `resoconto[0-1]` |
| **`TIPO_CERIMONIA`** | Tipologia di rito (civile, religioso, ecc.) | `nome` | `descrizione[0-1]` |
| **`EVENTO`** | Progetto nuziale organizzato per la coppia | `(COPPIA, data)` | `data`, `tipologia`, `budget_approvato`, `n_invitati_previsti`, `n_invitati_confermati`, `stato` |
| **`LOCATION`** | Struttura ricettiva convenzionata | `nome` | `indirizzo` (composto), `capienza_max`, `prezzo_affitto`, `servizi_inclusi[0-1][N]` |
| **`TAVOLO`** | Tavolo della sala ricevimento | `(EVENTO, nome)` | `nome`, `capienza`, `posizione[0-1]` |
| **`PACCHETTO`** | Pacchetto servizi offerto dall'agenzia | `nome` | `descrizione[0-1]`, `prezzo_base` |
| **`INCARICO`** | Contratto di mandato coppia-agenzia | `EVENTO` (1:1) | `data_firma`, `compenso_pattuito`, `stato` |
| **`PAGAMENTO`** | Versamento della coppia per l'incarico | `(INCARICO, data)` | `data`, `importo`, `tipo`, `metodo` |
| **`CATEGORIA_FORNITORE`** | Settore merceologico dei fornitori | `nome` | `descrizione[0-1]` |
| **`FORNITORE`** | Impresa partner esterna | `partita_iva` | `ragione_sociale`, `email`, `telefono`, `zona_operativa`, `valutazione_interna[0-1]` |
| **`COLLABORAZIONE`** | Storico convenzioni con il fornitore | `(FORNITORE, data_inizio)` | `data_inizio`, `data_fine[0-1]`, `stato`, `valutazione[0-1]`, `note[0-1]` |
| **`PREVENTIVO`** | Offerta economica di un fornitore | `(FORNITORE, numero)` | `numero`, `data_emissione`, `importo`, `descrizione_servizi`, `stato` |
| **`CONTRATTO`** | Accordo vincolante da preventivo accettato | `PREVENTIVO` (1:1) | `data_firma`, `importo_definitivo`, `acconto`, `saldo`, `stato_pagamento`, `penali[0-1]`, `commissione_agenzia[0-1]` |
| **`TEMPLATE_CHECKLIST`** | Modello checklist per tipo di cerimonia | `nome` | `descrizione[0-1]` |
| **`VOCE_CHECKLIST`** | Voce standard del template checklist | `(TEMPLATE_CHECKLIST, titolo)` | `titolo`, `descrizione[0-1]`, `fase`, `priorita`, `giorni_prima` |
| **`ATTIVITA_CHECKLIST`** | Compito operativo dell'evento | `(EVENTO, titolo)` | `titolo`, `descrizione[0-1]`, `fase`, `priorita`, `scadenza`, `data_completamento[0-1]` |
| **`ATTIVITA_TIMELINE`** | Momento della regia oraria dell'evento | `(EVENTO, orario_previsto, titolo)` | `titolo`, `orario_previsto`, `durata_minuti`, `luogo[0-1]`, `stato`, `nota_staff[0-1]`, `nota_coppia[0-1]` |
| **`BOMBONIERA`** | Tipologia di omaggio agli invitati | `tipologia` | `descrizione[0-1]`, `target` |
| **`PARTECIPAZIONE`** | Invito e presenza di un ospite all'evento | `(INVITATO, EVENTO)` | `stato`, `relazione_sposi`, `allergie[0-1][N]`, `preferenza_menu[0-1]`, `trasporto`, `presente[0-1]`, `note[0-1]` |
| **`LISTA_NOZZE`** | Registro doni e raccolta fondi evento | `EVENTO` (1:1) | `totale_desiderato`, `totale_raccolto`, `note[0-1]` |
| **`REGALO`** | Articolo desiderato nella lista nozze | `(LISTA_NOZZE, nome)` | `nome`, `descrizione[0-1]`, `prezzo`, `tipologia`, `link[0-1]`, `negozio[0-1]`, `stato` |
| **`QUOTA_REGALO`** | Contributo economico da invitato (su regalo o libero) | `(PARTECIPAZIONE, data_prenotazione)` | `quota`, `messaggio_auguri[0-1]`, `data_prenotazione`, `stato` |
| **`RECENSIONE`** | Valutazione post-evento della coppia | `EVENTO` (1:1) | `voto`, `testo[0-1]`, `data`, `tag_stile[0-1][N]`, `stagione` |
| **`FOTO`** | Scatto ufficiale a portfolio evento | `(EVENTO, percorso_file)` | `percorso_file`, `didascalia[0-1]`, `autore[0-1]`, `data_scatto[0-1]` |

---

## 4. Dizionario Completo delle Associazioni (45 Associazioni)

| Associazione | Entità A (Card.) | Entità B (Card.) | Significato |
| :--- | :--- | :--- | :--- |
| `coniuge_1` | `CONIUGE` $(0,N)$ | `COPPIA` $(1,1)$ | Primo coniuge della coppia |
| `coniuge_2` | `CONIUGE` $(0,N)$ | `COPPIA` $(1,1)$ | Secondo coniuge della coppia |
| `ricopre` | `DIPENDENTE` $(1,N)$ | `RUOLO` $(0,N)$ | Abilitazione del dipendente ai ruoli |
| `registra` | `DIPENDENTE` $(0,N)$ | `ASSENZA` $(1,1)$ | Identificante delle assenze del dipendente |
| `motivata_da` | `ASSENZA` $(1,1)$ | `MOTIVO_ASSENZA` $(0,N)$ | Causale del periodo di assenza |
| `seguito_da` | `EVENTO` $(1,N)$ | `ASSEGNAZIONE` $(1,1)$ | Evento seguito dallo staff |
| `incaricato` | `DIPENDENTE` $(0,N)$ | `ASSEGNAZIONE` $(1,1)$ | Dipendente assegnato all'evento |
| `in_ruolo` | `ASSEGNAZIONE` $(1,1)$ | `RUOLO` $(0,N)$ | Ruolo svolto nell'assegnazione |
| `corrispondenza` | `COPPIA` $(0,N)$ | `COMUNICAZIONE` $(1,1)$ | Comunicazione con la coppia |
| `gestisce` | `DIPENDENTE` $(0,N)$ | `COMUNICAZIONE` $(1,1)$ | Dipendente gestore del messaggio |
| `incontra` | `COPPIA` $(0,N)$ | `APPUNTAMENTO` $(1,1)$ | Appuntamento fissato con la coppia |
| `conduce` | `DIPENDENTE` $(0,N)$ | `APPUNTAMENTO` $(1,1)$ | Dipendente che conduce l'incontro |
| `organizza` | `COPPIA` $(1,N)$ | `EVENTO` $(1,1)$ | Identificante degli eventi della coppia |
| `di_tipo` | `EVENTO` $(0,1)$ | `TIPO_CERIMONIA` $(0,N)$ | Rito dell'evento |
| `si_svolge` | `EVENTO` $(1,N)$ | `LOCATION` $(0,N)$ | Sedi evento (`ora_inizio`, `ora_fine`, `uso`) |
| `disposizione` | `EVENTO` $(0,N)$ | `TAVOLO` $(1,1)$ | Tavoli della sala evento |
| `include` | `PACCHETTO` $(0,N)$ | `CATEGORIA_FORNITORE` $(0,N)$ | Categorie incluse nel pacchetto |
| `affidato` | `EVENTO` $(0,1)$ | `INCARICO` $(1,1)$ | Mandato agenzia-coppia |
| `secondo` | `INCARICO` $(1,1)$ | `PACCHETTO` $(0,N)$ | Pacchetto selezionato |
| `saldato_con` | `INCARICO` $(0,N)$ | `PAGAMENTO` $(1,1)$ | Pagamenti dell'incarico |
| `appartiene` | `FORNITORE` $(1,1)$ | `CATEGORIA_FORNITORE` $(0,N)$ | Categoria merceologica fornitore |
| `storico` | `FORNITORE` $(1,N)$ | `COLLABORAZIONE` $(1,1)$ | Storico convenzioni fornitore |
| `emette` | `FORNITORE` $(0,N)$ | `PREVENTIVO` $(1,1)$ | Fornitore emittente del preventivo |
| `per_evento` | `EVENTO` $(0,N)$ | `PREVENTIVO` $(1,1)$ | Evento del preventivo |
| `richiede` | `DIPENDENTE` $(0,N)$ | `PREVENTIVO` $(1,1)$ | Dipendente richiedente |
| `genera` | `PREVENTIVO` $(0,1)$ | `CONTRATTO` $(1,1)$ | Contratto generato da preventivo |
| `checklist_per` | `TEMPLATE_CHECKLIST` $(1,1)$ | `TIPO_CERIMONIA` $(0,N)$ | Template per tipo di cerimonia |
| `composto_da` | `TEMPLATE_CHECKLIST` $(1,N)$ | `VOCE_CHECKLIST` $(1,1)$ | Voci del template |
| `checklist` | `EVENTO` $(0,N)$ | `ATTIVITA_CHECKLIST` $(1,1)$ | Attività della checklist evento |
| `generata_da` | `VOCE_CHECKLIST` $(0,N)$ | `ATTIVITA_CHECKLIST` $(0,1)$ | Voce template di origine (opzionale) |
| `responsabile` | `DIPENDENTE` $(0,N)$ | `ATTIVITA_CHECKLIST` $(1,1)$ | Responsabile attività checklist |
| `coinvolge` | `FORNITORE` $(0,N)$ | `ATTIVITA_CHECKLIST` $(0,1)$ | Eventuale fornitore coinvolto |
| `timeline` | `EVENTO` $(0,N)$ | `ATTIVITA_TIMELINE` $(1,1)$ | Voci della regia oraria |
| `gestita_da` | `DIPENDENTE` $(0,N)$ | `ATTIVITA_TIMELINE` $(0,1)$ | Supervisore staff (`exact-1` con `svolta_da`) |
| `svolta_da` | `FORNITORE` $(0,N)$ | `ATTIVITA_TIMELINE` $(0,1)$ | Fornitore esecutore (`exact-1` con `gestita_da`) |
| `invitato_a` | `INVITATO` $(1,N)$ | `PARTECIPAZIONE` $(1,1)$ | Ospite invitato all'evento |
| `lista_invitati` | `EVENTO` $(0,N)$ | `PARTECIPAZIONE` $(1,1)$ | Elenco invitati dell'evento |
| `siede` | `PARTECIPAZIONE` $(0,1)$ | `TAVOLO` $(0,N)$ | Posto assegnato al tavolo |
| `riceve` | `PARTECIPAZIONE` $(0,1)$ | `BOMBONIERA` $(0,N)$ | Bomboniera assegnata |
| `ha_lista` | `EVENTO` $(0,1)$ | `LISTA_NOZZE` $(1,1)$ | Lista nozze dell'evento |
| `contiene` | `LISTA_NOZZE` $(0,N)$ | `REGALO` $(1,1)$ | Regali in lista nozze |
| `versa_quota` | `PARTECIPAZIONE` $(0,N)$ | `QUOTA_REGALO` $(1,1)$ | Quota versata dall'invitato |
| `destinata_a` | `REGALO` $(0,N)$ | `QUOTA_REGALO` $(0,1)$ | Regalo destinatario (assente se quota libera) |
| `valutato` | `EVENTO` $(0,1)$ | `RECENSIONE` $(1,1)$ | Recensione post-evento |
| `galleria` | `EVENTO` $(0,N)$ | `FOTO` $(1,1)$ | Foto ufficiali dell'evento |

---

## 5. Vincoli Inespressi (18 Regole Formalizzate)

1. **[V-01]** Distinzione dei coniugi: $\text{coniuge\_1.CF} < \text{coniuge\_2.CF}$.
2. **[V-02]** Eleggibilità donatore: ogni `QUOTA_REGALO` appartiene a una `PARTECIPAZIONE` dell'evento (ammessa anche per invitati con stato `RIFIUTATO`/`IN_ATTESA`), con `destinata_a` opzionale (quote libere ammesse) e coerente con lo stesso evento.
3. **[V-03]** Plafond regalo: $\sum q.\text{quota} \le r.\text{prezzo}$.
4. **[V-04]** Coerenza e non sovrapposizione delle `ASSENZA` dello stesso dipendente.
5. **[V-05]** Assegnazione coerente: il dipendente deve ricoprire il ruolo assegnato e non essere in `ASSENZA` alla data dell'evento.
6. **[V-06]** Limite carico contemporaneo: $\text{COUNT}(\text{eventi attivi}) \le \text{RUOLO.max\_eventi\_contemporanei}$.
7. **[V-07]** Unicità assegnazione attiva per `(EVENTO, RUOLO)`.
8. **[V-08]** Coerenza oraria e non sovrapposizione di `si_svolge` sulla stessa `LOCATION` nella stessa data.
9. **[V-09]** Capienza location: `n_invitati_confermati` $\le$ `LOCATION.capienza_max`.
10. **[V-10]** Assegnazione al tavolo (`siede`) consentita solo con `PARTECIPAZIONE.stato = 'CONFERMATO'`.
11. **[V-11]** Capienza massima del tavolo: $\text{COUNT}(\text{partecipanti}) \le \text{TAVOLO.capienza}$.
12. **[V-12]** Nuovi contratti consentiti solo per fornitori con `COLLABORAZIONE.stato = 'attiva'`.
13. **[V-13]** Contratto su preventivo `'accettato'`, `data_firma <= EVENTO.data` e `acconto + saldo = importo_definitivo`.
14. **[V-14]** Coerenza pagamenti incarico: $\sum \text{PAGAMENTO.importo} \le \text{INCARICO.compenso\_pattuito}$ e `data_firma <= EVENTO.data`.
15. **[V-15]** Scadenza checklist: $\text{scadenza} = \text{EVENTO.data} - \text{VOCE\_CHECKLIST.giorni\_prima} \le \text{EVENTO.data}$.
16. **[V-16]** Esclusività responsabile timeline (`exact-1`): esattamente uno tra `gestita_da` (`DIPENDENTE`) e `svolta_da` (`FORNITORE`).
17. **[V-17]** Recensione ($1 \le \text{voto} \le 5$) ammessa solo per `EVENTO.stato = 'completato'` con `data >= EVENTO.data`.
18. **[V-18]** Chiusura evento (`stato = 'completato'`) vincolata all'assenza di pendenze critiche.
