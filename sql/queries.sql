-- =============================================================================
-- INTERROGAZIONI ANALITICHE (STAT-01..08) & OPERAZIONI TRANSAZIONALI (OP-01..13)
-- File: sql/queries.sql (allineato a sql/ddl.sql e sql/dml.sql)
-- =============================================================================

USE wedding_planner;

-- =============================================================================
-- PARTE A: LE 8 INTERROGAZIONI STATISTICHE DIREZIONALI (OLAP)
-- =============================================================================

-- [STAT-01] Fornitori maggiormente contrattualizzati per categoria e spesa media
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

-- [STAT-02] Monitoraggio scostamento budget (Variance Analysis) per eventi attivi
SELECT 
    e.username_coppia AS Coppia,
    e.data AS DataEvento,
    e.stato AS StatoEvento,
    e.budget_approvato AS BudgetAllocato,
    COALESCE(loc.CostoLocation, 0.00) AS CostoTotaleLocation,
    COALESCE(ctr.CostoFornitori, 0.00) AS CostoTotaleFornitori,
    (COALESCE(loc.CostoLocation, 0.00) + COALESCE(ctr.CostoFornitori, 0.00)) AS CostoTotaleImpegnato,
    (e.budget_approvato - (COALESCE(loc.CostoLocation, 0.00) + COALESCE(ctr.CostoFornitori, 0.00))) AS ResiduoMargine,
    ROUND(((COALESCE(loc.CostoLocation, 0.00) + COALESCE(ctr.CostoFornitori, 0.00)) / e.budget_approvato) * 100, 2) AS PercentualeBudgetConsumato
FROM EVENTO e
LEFT JOIN (
    SELECT ss.username_coppia, ss.data_evento, SUM(l.prezzo_affitto) AS CostoLocation
    FROM SI_SVOLGE ss
    JOIN LOCATION l ON ss.nome_location = l.nome AND ss.indirizzo_location = l.indirizzo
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

-- [STAT-03] Tasso di conversione commerciale (preventivi -> contratti) per fornitore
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

-- [STAT-04] Carico di lavoro e produttivita dei Wedding Planner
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

-- [STAT-05] Benchmark di budget, invitati e soddisfazione per tipo di cerimonia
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

-- [STAT-06] Frequenza d'uso, capienza e canone medio delle Location
SELECT 
    l.nome AS Location,
    l.indirizzo AS Indirizzo,
    l.capienza_max AS CapienzaMassima,
    l.prezzo_affitto AS CanoneAffitto,
    COUNT(DISTINCT CONCAT(ss.username_coppia, ss.data_evento)) AS EventiOspitati,
    ROUND(COALESCE(AVG(e.n_invitati_confermati), 0), 1) AS MediaInvitatiConfermati
FROM LOCATION l
LEFT JOIN SI_SVOLGE ss ON l.nome = ss.nome_location AND l.indirizzo = ss.indirizzo_location
LEFT JOIN EVENTO e ON ss.username_coppia = e.username_coppia AND ss.data_evento = e.data
GROUP BY l.nome, l.indirizzo, l.capienza_max, l.prezzo_affitto
ORDER BY EventiOspitati DESC, l.prezzo_affitto DESC;

-- [STAT-07] Monitoraggio criticita e percentuale attivita checklist in ritardo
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

-- [STAT-08] Tracciamento ospiti ricorrenti (> 1 evento) e totale quote donate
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


-- =============================================================================
-- PARTE B: LE 13 OPERAZIONI INTERATTIVE SEMPLICI (OLTP - PREPARED STATEMENTS)
-- =============================================================================

-- [OP-01] Registrazione nuova coppia con due coniugi
-- (una volta per coniuge; se la persona esiste gia, per esempio perche era stata invitata altrove, resta com'e)
-- INSERT INTO PERSONA (codice_fiscale, nome, cognome, email, telefono) VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE nome = nome;
-- INSERT INTO COPPIA (username, cf_coniuge1, cf_coniuge2, data_registrazione, data_prevista, budget_indicativo) VALUES (?, ?, ?, CURRENT_DATE, ?, ?);

-- [OP-02] Creazione evento, assegnazione staff con ruolo e prenotazione location
-- INSERT INTO EVENTO (username_coppia, data, tipologia, budget_approvato, n_invitati_previsti, n_invitati_confermati, stato, tipo_cerimonia) VALUES (?, ?, ?, ?, ?, 0, 'in_pianificazione', ?);
-- INSERT INTO ASSEGNAZIONE (username_coppia, data_evento, dipendente_cf, data_inizio, nome_ruolo) VALUES (?, ?, ?, CURRENT_DATE, ?);
-- INSERT INTO SI_SVOLGE (username_coppia, data_evento, nome_location, indirizzo_location, ora_inizio, ora_fine, uso) VALUES (?, ?, ?, ?, ?, ?, ?);

-- [OP-03] Istanziazione automatica checklist da template
-- INSERT INTO ATTIVITA_CHECKLIST (username_coppia, data_evento, titolo, descrizione, fase, priorita, scadenza, dipendente_cf, voce_template_nome, voce_template_titolo)
-- SELECT ?, ?, v.titolo, v.descrizione, v.fase, v.priorita, DATE_SUB(?, INTERVAL v.giorni_prima DAY), ?, v.nome_template, v.titolo
-- FROM VOCE_CHECKLIST v JOIN TEMPLATE_CHECKLIST t ON v.nome_template = t.nome WHERE t.tipo_cerimonia = ?;

-- [OP-04] Inserimento fornitore e collaborazione attiva
-- INSERT INTO FORNITORE (partita_iva, ragione_sociale, email, telefono, zona_operativa, nome_categoria) VALUES (?, ?, ?, ?, ?, ?);
-- INSERT INTO COLLABORAZIONE (fornitore_piva, data_inizio, stato, valutazione, note) VALUES (?, CURRENT_DATE, 'attiva', ?, ?);

-- [OP-05] Richiesta preventivo a fornitore
-- INSERT INTO PREVENTIVO (fornitore_piva, numero, data_emissione, importo, descrizione_servizi, stato, username_coppia, data_evento, dipendente_cf) VALUES (?, ?, CURRENT_DATE, ?, ?, 'in_attesa', ?, ?, ?);

-- [OP-06] Accettazione preventivo e stipula contratto fornitore
-- UPDATE PREVENTIVO SET stato = 'accettato' WHERE fornitore_piva = ? AND numero = ?;
-- INSERT INTO CONTRATTO (fornitore_piva, numero_preventivo, data_firma, importo_definitivo, acconto, saldo, stato_pagamento, commissione_agenzia) VALUES (?, ?, CURRENT_DATE, ?, ?, ?, 'acconto', ?);

-- [OP-07] Censimento invitato e partecipazione
-- INSERT INTO INVITATO (codice_fiscale, fascia_eta) VALUES (?, ?);
-- INSERT INTO PARTECIPAZIONE (codice_fiscale, username_coppia, data_evento, stato, relazione_sposi, allergie, preferenza_menu, trasporto) VALUES (?, ?, ?, 'IN_ATTESA', ?, ?, ?, ?);

-- [OP-08] Conferma RSVP e assegnazione posto al tavolo
-- UPDATE PARTECIPAZIONE SET stato = 'CONFERMATO', tavolo_nome = ? WHERE codice_fiscale = ? AND username_coppia = ? AND data_evento = ?;

-- [OP-09] Inserimento voce regalo nella lista nozze
-- INSERT INTO REGALO (username_coppia, data_evento, nome, descrizione, prezzo, tipologia, link, negozio, stato) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'disponibile');

-- [OP-10] Registrazione quota regalo (su regalo o quota libera NULL)
-- INSERT INTO QUOTA_REGALO (codice_fiscale, username_coppia, data_evento, data_prenotazione, quota, messaggio_auguri, stato, nome_regalo) VALUES (?, ?, ?, NOW(), ?, ?, 'confermato', ?);

-- [OP-11] Chiusura attivita checklist
-- UPDATE ATTIVITA_CHECKLIST SET data_completamento = CURRENT_DATE WHERE username_coppia = ? AND data_evento = ? AND titolo = ?;

-- [OP-12] Inserimento attivita nella timeline con responsabile esclusivo (exact-1)
-- INSERT INTO ATTIVITA_TIMELINE (username_coppia, data_evento, orario_previsto, titolo, durata_minuti, luogo, stato, dipendente_cf, fornitore_piva) VALUES (?, ?, ?, ?, ?, ?, 'pianificata', ?, ?);

-- [OP-13] Registrazione recensione e foto portfolio post-evento
-- INSERT INTO RECENSIONE (username_coppia, data_evento, voto, testo, data, tag_stile, stagione) VALUES (?, ?, ?, ?, CURRENT_DATE, ?, ?);
-- INSERT INTO FOTO (username_coppia, data_evento, percorso_file, didascalia, autore, data_scatto) VALUES (?, ?, ?, ?, ?, ?);

-- =============================================================================
-- INTERROGAZIONI SEMPLICI DI CONSULTAZIONE (SEL-01..06)
-- =============================================================================

-- [SEL-01] Elenco matrimoni con wedding planner assegnato
SELECT e.username_coppia, e.data, e.stato, e.budget_approvato,
       e.n_invitati_previsti, e.n_invitati_confermati,
       CONCAT(p.nome, ' ', p.cognome) AS LeadPlanner
FROM EVENTO e
LEFT JOIN ASSEGNAZIONE a ON e.username_coppia = a.username_coppia
    AND e.data = a.data_evento AND a.data_fine IS NULL
    AND a.nome_ruolo = 'Lead Planner'
LEFT JOIN PERSONA p ON a.dipendente_cf = p.codice_fiscale
ORDER BY e.data ASC;

-- [SEL-02] Elenco invitati per evento (esempio: marco_elena)
SELECT pa.codice_fiscale, p.cognome, p.nome, pa.stato,
       pa.tavolo_nome, pa.preferenza_menu, pa.allergie
FROM PARTECIPAZIONE pa
JOIN PERSONA p ON pa.codice_fiscale = p.codice_fiscale
WHERE pa.username_coppia = 'marco_elena' AND pa.data_evento = '2025-06-14'
ORDER BY p.cognome, p.nome;

-- [SEL-03] Tavoli della sala e posti occupati (esempio: marco_elena)
SELECT t.nome, t.capienza, COUNT(pa.codice_fiscale) AS PostiOccupati,
       (t.capienza - COUNT(pa.codice_fiscale)) AS PostiLiberi
FROM TAVOLO t
LEFT JOIN PARTECIPAZIONE pa ON t.username_coppia = pa.username_coppia
    AND t.data_evento = pa.data_evento AND t.nome = pa.tavolo_nome
WHERE t.username_coppia = 'marco_elena' AND t.data_evento = '2025-06-14'
GROUP BY t.nome, t.capienza
ORDER BY t.nome;

-- [SEL-04] Catalogo fornitori filtrato per categoria
SELECT partita_iva, ragione_sociale, nome_categoria,
       telefono, email, zona_operativa
FROM FORNITORE
WHERE nome_categoria = 'Catering & Banqueting'
ORDER BY ragione_sociale;

-- [SEL-05] Attivita checklist per evento
SELECT username_coppia, data_evento, titolo, fase, priorita, scadenza, data_completamento
FROM ATTIVITA_CHECKLIST
ORDER BY scadenza ASC;

-- [SEL-06] Timeline oraria della giornata dell'evento
SELECT username_coppia, data_evento, orario_previsto, titolo, durata_minuti, luogo, stato
FROM ATTIVITA_TIMELINE
ORDER BY data_evento, orario_previsto ASC;
