-- =============================================================================
-- POPOLAMENTO DATASET DI PROVA REALISTICO: WEDDING PLANNER AGENCY
-- File: sql/dml.sql (allineato alle 36 tabelle di sql/ddl.sql)
-- =============================================================================

USE wedding_planner;

-- 1. PERSONE (Coniugi, Dipendenti, Invitati)
INSERT INTO PERSONA (codice_fiscale, nome, cognome, email, telefono) VALUES
-- Staff (4 dipendenti)
('PLMMRC85A01H501Z', 'Marco', 'Plumari', 'marco.plumari@wpstudio.it', '+39 333 1000001'),
('BNCELN88B42H501K', 'Elena', 'Bianchi', 'elena.bianchi@wpstudio.it', '+39 333 1000002'),
('VRDLSN90C15H501W', 'Lorenzo', 'Verdi', 'lorenzo.verdi@wpstudio.it', '+39 333 1000003'),
('FRRCHR92D50H501J', 'Chiara', 'Ferrari', 'chiara.ferrari@wpstudio.it', '+39 333 1000004'),
-- Coppia 1: Marco & Elena
('CNGMRC89E10F205A', 'Marco', 'Conti', 'marco.conti@gmail.com', '+39 347 2000001'),
('RSSSLN91F55F205B', 'Elena', 'Rossi', 'elena.rossi@gmail.com', '+39 347 2000002'),
-- Coppia 2: Luca & Chiara
('GLLLCU87G12A944C', 'Luca', 'Galli', 'luca.galli@gmail.com', '+39 347 2000003'),
('MRTCHR90H48A944D', 'Chiara', 'Moretti', 'chiara.moretti@gmail.com', '+39 347 2000004'),
-- Coppia 3: Davide & Giulia
('CSTDVD88L20L219E', 'Davide', 'Costa', 'davide.costa@gmail.com', '+39 347 2000005'),
('FNTGLI92M62L219F', 'Giulia', 'Fontana', 'giulia.fontana@gmail.com', '+39 347 2000006'),
-- Coppia 4: Alessandro & Federica
('BNTLSN86P18D612G', 'Alessandro', 'Bentivoglio', 'ale.bentivoglio@gmail.com', '+39 347 2000007'),
('GRCFDR89R54D612H', 'Federica', 'Greco', 'federica.greco@gmail.com', '+39 347 2000008'),
-- Invitati (alcuni ricorrenti su piu eventi)
('INVMRT80A01F205X', 'Matteo', 'Rinaldi', 'matteo.rinaldi@email.it', '+39 348 3000001'),
('INVSRN84B45F205Y', 'Serena', 'De Luca', 'serena.deluca@email.it', '+39 348 3000002'),
('INVFBR79C12A944Z', 'Fabrizio', 'Lombardi', 'fabrizio.lombardi@email.it', '+39 348 3000003'),
('INVCLD95D50A944W', 'Claudia', 'Neri', 'claudia.neri@email.it', '+39 348 3000004'),
('INVGNN65E11L219K', 'Gianni', 'Conti', 'gianni.conti@email.it', '+39 348 3000005'),
('INVMRC98F60L219M', 'Marta', 'Rossi', 'marta.rossi@email.it', '+39 348 3000006'),
('INVLCA18G10F205N', 'Tommaso', 'Rinaldi', 'genitori.rinaldi@email.it', '+39 348 3000001'),
('INVSLV75H44D612P', 'Silvia', 'Marchetti', 'silvia.marchetti@email.it', '+39 348 3000008');

-- 2. DIPENDENTI
INSERT INTO DIPENDENTE (codice_fiscale, data_assunzione, data_fine_rapporto) VALUES
('PLMMRC85A01H501Z', '2020-01-15', NULL),
('BNCELN88B42H501K', '2021-03-01', NULL),
('VRDLSN90C15H501W', '2022-06-10', NULL),
('FRRCHR92D50H501J', '2023-02-01', NULL);

-- 3. INVITATI
INSERT INTO INVITATO (codice_fiscale, fascia_eta) VALUES
('INVMRT80A01F205X', 'ADULTO'),
('INVSRN84B45F205Y', 'ADULTO'),
('INVFBR79C12A944Z', 'ADULTO'),
('INVCLD95D50A944W', 'ADULTO'),
('INVGNN65E11L219K', 'SENIOR'),
('INVMRC98F60L219M', 'ADULTO'),
('INVLCA18G10F205N', 'BAMBINO'),
('INVSLV75H44D612P', 'ADULTO');

-- 4. RUOLI
INSERT INTO RUOLO (nome, descrizione, max_eventi_contemporanei) VALUES
('Lead Planner', 'Responsabile progettazione, budget e regia complessiva matrimonio', 5),
('Assistant Planner', 'Supporto operativo, gestione fornitori e ospiti', 8),
('On-Site Coordinator', 'Coordinamento logistico nella giornata delle nozze', 6),
('Amministrativo', 'Gestione contratti, pagamenti e rendicontazione', 15);

-- 5. RICOPRE
INSERT INTO RICOPRE (dipendente_cf, nome_ruolo) VALUES
('PLMMRC85A01H501Z', 'Lead Planner'),
('PLMMRC85A01H501Z', 'On-Site Coordinator'),
('BNCELN88B42H501K', 'Lead Planner'),
('VRDLSN90C15H501W', 'Assistant Planner'),
('VRDLSN90C15H501W', 'On-Site Coordinator'),
('FRRCHR92D50H501J', 'Assistant Planner'),
('FRRCHR92D50H501J', 'Amministrativo');

-- 6. MOTIVO_ASSENZA
INSERT INTO MOTIVO_ASSENZA (categoria, descrizione, remunerata) VALUES
('Ferie', 'Ferie annuali programmate', 'S'),
('Malattia', 'Assenza per malattia certificata', 'S'),
('Permesso', 'Permesso personale retribuito', 'S'),
('Aspettativa', 'Congedo non retribuito', 'N');

-- 7. ASSENZA
INSERT INTO ASSENZA (dipendente_cf, data_inizio, data_fine, note, categoria_assenza) VALUES
('VRDLSN90C15H501W', '2025-08-01', '2025-08-15', 'Ferie estive concordate', 'Ferie'),
('FRRCHR92D50H501J', '2025-05-10', '2025-05-12', 'Influenza stagionale', 'Malattia');

-- 8. COPPIE (cf_coniuge1 < cf_coniuge2 rispettato)
INSERT INTO COPPIA (username, cf_coniuge1, cf_coniuge2, data_registrazione, data_prevista, budget_indicativo) VALUES
('marco_elena', 'CNGMRC89E10F205A', 'RSSSLN91F55F205B', '2024-06-01', '2025-06-14', 45000.00),
('luca_chiara', 'GLLLCU87G12A944C', 'MRTCHR90H48A944D', '2024-09-10', '2025-09-20', 55000.00),
('davide_giulia', 'CSTDVD88L20L219E', 'FNTGLI92M62L219F', '2025-01-15', '2026-05-16', 38000.00),
('alessandro_federica', 'BNTLSN86P18D612G', 'GRCFDR89R54D612H', '2025-02-20', '2026-07-11', 65000.00);

-- 9. COMUNICAZIONE
INSERT INTO COMUNICAZIONE (username_coppia, data_ora, direzione, oggetto, contenuto, argomento, allegati, dipendente_cf) VALUES
('marco_elena', '2025-01-10 10:30:00', 'coppia_a_agenzia', 'Conferma menu vegetariani', 'Inviamo elenco aggiornato ospiti con intolleranze.', 'Catering', NULL, 'PLMMRC85A01H501Z'),
('luca_chiara', '2025-03-05 15:00:00', 'agenzia_a_coppia', 'Proposta allestimento floreale', 'In allegato moodboard fiori bianchi e ulivo.', 'Allestimenti', 'moodboard_fiori.pdf', 'BNCELN88B42H501K');

-- 10. APPUNTAMENTO
INSERT INTO APPUNTAMENTO (username_coppia, data_ora, modalita, luogo, durata_minuti, resoconto, dipendente_cf) VALUES
('marco_elena', '2025-02-15 16:00:00', 'sopralluogo', 'Villa Aurelia, Bologna', 90, 'Definita disposizione tavoli imperiali e area taglio torta.', 'PLMMRC85A01H501Z'),
('luca_chiara', '2025-04-12 11:00:00', 'videocall', NULL, 45, 'Revisione preventivi fotografi e musicisti.', 'BNCELN88B42H501K');

-- 11. TIPO_CERIMONIA
INSERT INTO TIPO_CERIMONIA (nome, descrizione) VALUES
('Religiosa', 'Cerimonia nuziale con rito cattolico o religioso in chiesa'),
('Civile', 'Cerimonia civile ufficiale in municipio o casa comunale'),
('Simbolica', 'Rito simbolico personalizzato in villa o giardino'),
('All_aperto', 'Cerimonia en plein air in tenuta o spiaggia');

-- 12. EVENTO
INSERT INTO EVENTO (username_coppia, data, tipologia, budget_approvato, n_invitati_previsti, n_invitati_confermati, stato, tipo_cerimonia) VALUES
('marco_elena', '2025-06-14', 'matrimonio', 48000.00, 120, 0, 'completato', 'Religiosa'),
('luca_chiara', '2025-09-20', 'matrimonio', 55000.00, 140, 0, 'confermato', 'Simbolica'),
('davide_giulia', '2026-05-16', 'matrimonio', 40000.00, 95, 0, 'in_pianificazione', 'Civile'),
('alessandro_federica', '2026-07-11', 'matrimonio', 68000.00, 160, 0, 'in_pianificazione', 'All_aperto');

-- 13. ASSEGNAZIONE (staff su evento con ruolo)
INSERT INTO ASSEGNAZIONE (username_coppia, data_evento, dipendente_cf, data_inizio, data_fine, motivo_cambio, nome_ruolo) VALUES
('marco_elena', '2025-06-14', 'PLMMRC85A01H501Z', '2024-06-05', NULL, NULL, 'Lead Planner'),
('marco_elena', '2025-06-14', 'VRDLSN90C15H501W', '2025-05-01', NULL, NULL, 'On-Site Coordinator'),
('luca_chiara', '2025-09-20', 'BNCELN88B42H501K', '2024-09-12', NULL, NULL, 'Lead Planner'),
('davide_giulia', '2026-05-16', 'PLMMRC85A01H501Z', '2025-01-20', NULL, NULL, 'Lead Planner'),
('alessandro_federica', '2026-07-11', 'BNCELN88B42H501K', '2025-02-22', NULL, NULL, 'Lead Planner');

-- 14. LOCATION
INSERT INTO LOCATION (nome, indirizzo, capienza_max, prezzo_affitto, servizi_inclusi) VALUES
('Villa Aurelia', 'Via dei Colli 14, Bologna (BO)', 200, 8500.00, 'Parco secolare, Limonaia, Parcheggio custodito'),
('Basilica di San Domenico', 'Piazza San Domenico 13, Bologna (BO)', 250, 800.00, 'Organo a canne, Sagrato riservato'),
('Castello di Bentivoglio', 'Via Saliceto 3, Bentivoglio (BO)', 180, 9200.00, 'Sala affrescata, Corte interna, Suite sposi'),
('Tenuta dei Pini', 'Via delle Vigne 22, Imola (BO)', 220, 7500.00, 'Giardino piscina, Tensostruttura'),
('Palazzo Comunale Sala Rossa', 'Piazza Maggiore 6, Bologna (BO)', 80, 600.00, 'Impianto audio, Addobbo istituzionale');

-- 15. SI_SVOLGE
INSERT INTO SI_SVOLGE (username_coppia, data_evento, nome_location, indirizzo_location, ora_inizio, ora_fine, uso) VALUES
('marco_elena', '2025-06-14', 'Basilica di San Domenico', 'Piazza San Domenico 13, Bologna (BO)', '11:00:00', '12:30:00', 'Cerimonia religiosa'),
('marco_elena', '2025-06-14', 'Villa Aurelia', 'Via dei Colli 14, Bologna (BO)', '13:30:00', '23:30:00', 'Ricevimento e festa serale'),
('luca_chiara', '2025-09-20', 'Castello di Bentivoglio', 'Via Saliceto 3, Bentivoglio (BO)', '16:00:00', '23:59:00', 'Rito simbolico e banchetto'),
('davide_giulia', '2026-05-16', 'Palazzo Comunale Sala Rossa', 'Piazza Maggiore 6, Bologna (BO)', '10:30:00', '12:00:00', 'Cerimonia civile'),
('davide_giulia', '2026-05-16', 'Tenuta dei Pini', 'Via delle Vigne 22, Imola (BO)', '13:00:00', '22:30:00', 'Pranzo nuziale'),
('alessandro_federica', '2026-07-11', 'Villa Aurelia', 'Via dei Colli 14, Bologna (BO)', '17:00:00', '23:59:00', 'Cerimonia in giardino e cena');

-- 16. TAVOLO
INSERT INTO TAVOLO (username_coppia, data_evento, nome, capienza, posizione) VALUES
('marco_elena', '2025-06-14', 'Tavolo Sposi', 4, 'Centro Sala Limonaia'),
('marco_elena', '2025-06-14', 'Tavolo Rose', 8, 'Ala Est'),
('marco_elena', '2025-06-14', 'Tavolo Ulivo', 8, 'Ala Ovest'),
('luca_chiara', '2025-09-20', 'Tavolo Imperiale', 12, 'Corte Centrale'),
('luca_chiara', '2025-09-20', 'Tavolo Torre', 8, 'Loggiato Nord'),
('davide_giulia', '2026-05-16', 'Tavolo Principale', 10, 'Veranda Giardino'),
('alessandro_federica', '2026-07-11', 'Tavolo Pergola', 10, 'Terrazza Panoramica');

-- 17. PACCHETTO & 18. CATEGORIA_FORNITORE & 19. INCLUDE
INSERT INTO PACCHETTO (nome, descrizione, prezzo_base) VALUES
('Full Planning', 'Organizzazione completa chiavi in mano dall ideazione alla regia', 6500.00),
('Partial Planning', 'Supporto selezione fornitori e coordinamento ultimi 4 mesi', 3800.00),
('Day-Of Coordination', 'Regia e coordinamento esclusivo del giorno delle nozze', 1800.00);

INSERT INTO CATEGORIA_FORNITORE (nome, descrizione) VALUES
('Catering & Banqueting', 'Alta cucina, open bar e banqueting nuziale'),
('Foto & Video', 'Reportage fotografico, riprese drone e cinema'),
('Fiori & Allestimenti', 'Floral design, strutture e scenografie'),
('Musica & Spettacolo', 'Band live, DJ set e service luci'),
('Abiti & Sartoria', 'Atelier sposa, abiti su misura e accessori');

INSERT INTO INCLUDE (nome_pacchetto, nome_categoria) VALUES
('Full Planning', 'Catering & Banqueting'),
('Full Planning', 'Foto & Video'),
('Full Planning', 'Fiori & Allestimenti'),
('Full Planning', 'Musica & Spettacolo'),
('Full Planning', 'Abiti & Sartoria'),
('Partial Planning', 'Catering & Banqueting'),
('Partial Planning', 'Fiori & Allestimenti'),
('Day-Of Coordination', 'Musica & Spettacolo');

-- 20. INCARICO & 21. PAGAMENTO
INSERT INTO INCARICO (username_coppia, data_evento, data_firma, compenso_pattuito, stato, nome_pacchetto) VALUES
('marco_elena', '2025-06-14', '2024-06-05', 6500.00, 'saldato', 'Full Planning'),
('luca_chiara', '2025-09-20', '2024-09-12', 6200.00, 'attivo', 'Full Planning'),
('davide_giulia', '2026-05-16', '2025-01-20', 3800.00, 'attivo', 'Partial Planning'),
('alessandro_federica', '2026-07-11', '2025-02-22', 6800.00, 'attivo', 'Full Planning');

INSERT INTO PAGAMENTO (username_coppia, data_evento, data, importo, tipo, metodo) VALUES
('marco_elena', '2025-06-14', '2024-06-10', 2500.00, 'acconto', 'bonifico'),
('marco_elena', '2025-06-14', '2025-05-30', 4000.00, 'saldo', 'bonifico'),
('luca_chiara', '2025-09-20', '2024-09-15', 2000.00, 'acconto', 'bonifico'),
('davide_giulia', '2026-05-16', '2025-01-25', 1200.00, 'acconto', 'carta'),
('alessandro_federica', '2026-07-11', '2025-02-25', 2200.00, 'acconto', 'bonifico');

-- 22. FORNITORE & 23. COLLABORAZIONE
INSERT INTO FORNITORE (partita_iva, ragione_sociale, email, telefono, zona_operativa, valutazione_interna, nome_categoria) VALUES
('IT01234560371', 'Gusto Reale Banqueting Srl', 'info@gustoreale.it', '051 445566', 'Emilia-Romagna', 4.90, 'Catering & Banqueting'),
('IT02345670372', 'Convivio Gourmet Catering', 'eventi@conviviogourmet.it', '051 778899', 'Nord Italia', 4.70, 'Catering & Banqueting'),
('IT03456780373', 'Luce & Ombra Studio Foto', 'studio@luceombra.it', '051 334455', 'Emilia-Romagna e Toscana', 4.85, 'Foto & Video'),
('IT04567890374', 'Botanica Scenografica', 'fiori@botanicasceno.it', '051 990011', 'Bologna e Modena', 4.80, 'Fiori & Allestimenti'),
('IT05678900375', 'Armonia Live Ensemble', 'booking@armonialive.it', '051 667788', 'Italia', 4.60, 'Musica & Spettacolo'),
('IT06789010376', 'Atelier Seta Bianca', 'atelier@setabianca.it', '051 223344', 'Bologna', 4.95, 'Abiti & Sartoria');

INSERT INTO COLLABORAZIONE (fornitore_piva, data_inizio, data_fine, stato, valutazione, note) VALUES
('IT01234560371', '2023-01-01', NULL, 'attiva', 4.90, 'Partner prioritario catering'),
('IT02345670372', '2024-01-01', NULL, 'attiva', 4.70, 'Ottima cucina vegetariana/vegana'),
('IT03456780373', '2022-05-01', NULL, 'attiva', 4.85, 'Esclusiva riprese aeree'),
('IT04567890374', '2023-03-01', NULL, 'attiva', 4.80, 'Fornitore floreale ufficiale'),
('IT05678900375', '2023-06-01', NULL, 'attiva', 4.60, 'Band jazz e dj set'),
('IT06789010376', '2024-02-01', '2025-01-01', 'sospesa', 4.50, 'In rinnovo listino');

-- 24. PREVENTIVO & 25. CONTRATTO
INSERT INTO PREVENTIVO (fornitore_piva, numero, data_emissione, importo, descrizione_servizi, stato, username_coppia, data_evento, dipendente_cf) VALUES
('IT01234560371', 'PRV-2025-001', '2024-11-10', 18000.00, 'Banchetto 120 ospiti + open bar serale', 'accettato', 'marco_elena', '2025-06-14', 'PLMMRC85A01H501Z'),
('IT03456780373', 'PRV-2025-002', '2024-11-15', 3800.00, 'Servizio foto+video full day con drone', 'accettato', 'marco_elena', '2025-06-14', 'PLMMRC85A01H501Z'),
('IT04567890374', 'PRV-2025-003', '2024-12-01', 4200.00, 'Allestimento chiesa e Villa Aurelia', 'accettato', 'marco_elena', '2025-06-14', 'PLMMRC85A01H501Z'),
('IT01234560371', 'PRV-2025-004', '2025-01-20', 21500.00, 'Banchetto Castello 140 invitati', 'accettato', 'luca_chiara', '2025-09-20', 'BNCELN88B42H501K'),
('IT05678900375', 'PRV-2025-005', '2025-02-01', 2800.00, 'Quartetto archi + DJ set', 'accettato', 'luca_chiara', '2025-09-20', 'BNCELN88B42H501K'),
('IT02345670372', 'PRV-2025-006', '2025-02-15', 14500.00, 'Menu degustazione 95 persone', 'accettato', 'davide_giulia', '2026-05-16', 'PLMMRC85A01H501Z'),
('IT03456780373', 'PRV-2025-007', '2025-03-01', 3500.00, 'Reportage fotografico', 'in_attesa', 'davide_giulia', '2026-05-16', 'PLMMRC85A01H501Z'),
('IT01234560371', 'PRV-2025-008', '2025-03-10', 26000.00, 'Gala dinner 160 invitati Villa Aurelia', 'accettato', 'alessandro_federica', '2026-07-11', 'BNCELN88B42H501K'),
('IT04567890374', 'PRV-2025-009', '2025-03-15', 5500.00, 'Scenografia pergola luminosa e fiori', 'rifiutato', 'alessandro_federica', '2026-07-11', 'BNCELN88B42H501K');

INSERT INTO CONTRATTO (fornitore_piva, numero_preventivo, data_firma, importo_definitivo, acconto, saldo, stato_pagamento, penali, commissione_agenzia) VALUES
('IT01234560371', 'PRV-2025-001', '2024-11-25', 17500.00, 17500.00, 0.00, 'saldato', 'Penale 20% entro 60gg', 875.00),
('IT03456780373', 'PRV-2025-002', '2024-11-28', 3800.00, 3800.00, 0.00, 'saldato', 'Penale 15% entro 30gg', 190.00),
('IT04567890374', 'PRV-2025-003', '2024-12-10', 4200.00, 4200.00, 0.00, 'saldato', 'Nessuna', 210.00),
('IT01234560371', 'PRV-2025-004', '2025-02-01', 21000.00, 7000.00, 14000.00, 'acconto', 'Penale 25% entro 45gg', 1050.00),
('IT05678900375', 'PRV-2025-005', '2025-02-12', 2700.00, 900.00, 1800.00, 'acconto', 'Penale 10%', 135.00),
('IT02345670372', 'PRV-2025-006', '2025-03-01', 14200.00, 4000.00, 10200.00, 'acconto', 'Penale 15%', 710.00),
('IT01234560371', 'PRV-2025-008', '2025-03-20', 25500.00, 8500.00, 17000.00, 'acconto', 'Penale 20%', 1275.00);

-- 26. TEMPLATE_CHECKLIST & 27. VOCE_CHECKLIST
INSERT INTO TEMPLATE_CHECKLIST (nome, descrizione, tipo_cerimonia) VALUES
('Tpl_Religioso_Standard', 'Checklist completa per matrimonio religioso', 'Religiosa'),
('Tpl_Civile_Standard', 'Checklist per cerimonia civile in comune', 'Civile'),
('Tpl_Simbolico_Standard', 'Checklist per rito simbolico in location', 'Simbolica');

INSERT INTO VOCE_CHECKLIST (nome_template, titolo, descrizione, fase, priorita, giorni_prima) VALUES
('Tpl_Religioso_Standard', 'Prenotazione Chiesa e Corso Prematrimoniale', 'Verifica disponibilita parrocchia e documenti', 'Documenti & Rito', 'ALTA', 240),
('Tpl_Religioso_Standard', 'Conferma Menu Catering e Allergie', 'Invio lista definitiva intolleranze al banqueting', 'Logistica & Ospiti', 'ALTA', 15),
('Tpl_Civile_Standard', 'Pubblicazioni in Comune', 'Richiesta pubblicazioni matrimonio civile', 'Documenti & Rito', 'ALTA', 90),
('Tpl_Simbolico_Standard', 'Scelta Testo Cerimonia e Promesse', 'Definizione scaletta rito con celebrante', 'Documenti & Rito', 'MEDIA', 45);

-- 28. ATTIVITA_CHECKLIST (diretta su EVENTO)
INSERT INTO ATTIVITA_CHECKLIST (username_coppia, data_evento, titolo, descrizione, fase, priorita, scadenza, data_completamento, dipendente_cf, fornitore_piva, voce_template_nome, voce_template_titolo) VALUES
('marco_elena', '2025-06-14', 'Prenotazione Chiesa e Corso Prematrimoniale', 'Completato corso in parrocchia', 'Documenti & Rito', 'ALTA', '2024-10-17', '2024-10-10', 'PLMMRC85A01H501Z', NULL, 'Tpl_Religioso_Standard', 'Prenotazione Chiesa e Corso Prematrimoniale'),
('marco_elena', '2025-06-14', 'Conferma Menu Catering e Allergie', 'Inviato file allergie', 'Logistica & Ospiti', 'ALTA', '2025-05-30', '2025-06-02', 'PLMMRC85A01H501Z', 'IT01234560371', 'Tpl_Religioso_Standard', 'Conferma Menu Catering e Allergie'),
('luca_chiara', '2025-09-20', 'Scelta Testo Cerimonia e Promesse', 'Bozza approvata', 'Documenti & Rito', 'MEDIA', '2025-08-06', NULL, 'BNCELN88B42H501K', NULL, 'Tpl_Simbolico_Standard', 'Scelta Testo Cerimonia e Promesse'),
('davide_giulia', '2026-05-16', 'Pubblicazioni in Comune', 'Appuntamento fissato', 'Documenti & Rito', 'ALTA', '2026-02-15', NULL, 'PLMMRC85A01H501Z', NULL, 'Tpl_Civile_Standard', 'Pubblicazioni in Comune');

-- 29. ATTIVITA_TIMELINE (exact-1 dipendente OR fornitore)
INSERT INTO ATTIVITA_TIMELINE (username_coppia, data_evento, orario_previsto, titolo, durata_minuti, luogo, stato, nota_staff, nota_coppia, dipendente_cf, fornitore_piva) VALUES
('marco_elena', '2025-06-14', '11:00:00', 'Ingresso Sposi in Basilica', 15, 'Basilica di San Domenico', 'completata', 'Coordinare paggetti', 'Musica organo', 'VRDLSN90C15H501W', NULL),
('marco_elena', '2025-06-14', '13:30:00', 'Aperitivo di Benvenuto', 90, 'Giardino Villa Aurelia', 'completata', 'Allestire isole finger food', NULL, NULL, 'IT01234560371'),
('luca_chiara', '2025-09-20', '16:30:00', 'Inizio Rito Simbolico', 45, 'Corte Castello', 'pianificata', 'Microfoni attivi', NULL, 'BNCELN88B42H501K', NULL),
('luca_chiara', '2025-09-20', '22:30:00', 'Taglio Torta e DJ Set', 120, 'Loggiato Castello', 'pianificata', 'Luci calde pronte', NULL, NULL, 'IT05678900375');

-- 30. BOMBONIERA
INSERT INTO BOMBONIERA (tipologia, descrizione, target) VALUES
('Standard', 'Confettata artigianale in scatola lino e olio DOP', 'OSPITE'),
('Testimoni', 'Cornice argento incisa e bottiglia pregiata', 'TESTIMONE'),
('Bambini', 'Sacchetto dolcezze e piccolo gioco in legno', 'BAMBINO');

-- 31. PARTECIPAZIONE (aggiorna automaticamente EVENTO.n_invitati_confermati via trigger)
INSERT INTO PARTECIPAZIONE (codice_fiscale, username_coppia, data_evento, stato, relazione_sposi, allergie, preferenza_menu, trasporto, presente, note, tavolo_nome, bomboniera_tipologia) VALUES
('INVMRT80A01F205X', 'marco_elena', '2025-06-14', 'CONFERMATO', 'Amico Sposo', 'Lattosio', 'SENZA_LATTOSIO', 'AUTONOMO', 'S', NULL, 'Tavolo Rose', 'Testimoni'),
('INVSRN84B45F205Y', 'marco_elena', '2025-06-14', 'CONFERMATO', 'Amica Sposa', 'Glutine', 'CELIACO', 'AUTONOMO', 'S', NULL, 'Tavolo Rose', 'Standard'),
('INVFBR79C12A944Z', 'marco_elena', '2025-06-14', 'RIFIUTATO', 'Collega', NULL, 'STANDARD', 'AUTONOMO', 'N', 'All estero per lavoro', NULL, NULL),
('INVLCA18G10F205N', 'marco_elena', '2025-06-14', 'CONFERMATO', 'Nipote', NULL, 'BAMBINI', 'AUTONOMO', 'S', 'Seggiolone', 'Tavolo Rose', 'Bambini'),
('INVMRT80A01F205X', 'luca_chiara', '2025-09-20', 'CONFERMATO', 'Amico Sposo', 'Lattosio', 'SENZA_LATTOSIO', 'NAVETTA', NULL, NULL, 'Tavolo Imperiale', 'Standard'),
('INVCLD95D50A944W', 'luca_chiara', '2025-09-20', 'CONFERMATO', 'Sorella Sposa', NULL, 'VEGANO', 'AUTONOMO', NULL, NULL, 'Tavolo Imperiale', 'Testimoni'),
('INVGNN65E11L219K', 'luca_chiara', '2025-09-20', 'IN_ATTESA', 'Zio', NULL, 'STANDARD', 'AUTONOMO', NULL, NULL, NULL, 'Standard'),
('INVMRC98F60L219M', 'davide_giulia', '2026-05-16', 'CONFERMATO', 'Cugina', 'Frutta a guscio', 'STANDARD', 'AUTONOMO', NULL, NULL, 'Tavolo Principale', 'Standard'),
('INVSRN84B45F205Y', 'alessandro_federica', '2026-07-11', 'CONFERMATO', 'Amica Sposa', 'Glutine', 'CELIACO', 'AUTONOMO', NULL, NULL, 'Tavolo Pergola', 'Standard'),
('INVSLV75H44D612P', 'alessandro_federica', '2026-07-11', 'IN_ATTESA', 'Zia', NULL, 'VEGETARIANO', 'AUTONOMO', NULL, NULL, NULL, 'Standard');

-- 32. LISTA_NOZZE & 33. REGALO
INSERT INTO LISTA_NOZZE (username_coppia, data_evento, totale_desiderato, totale_raccolto, note) VALUES
('marco_elena', '2025-06-14', 8000.00, 0.00, 'Viaggio di nozze in Giappone e arredo casa'),
('luca_chiara', '2025-09-20', 6000.00, 0.00, 'Safari in Tanzania e arredamento'),
('davide_giulia', '2026-05-16', 4500.00, 0.00, 'Viaggio in Islanda'),
('alessandro_federica', '2026-07-11', 10000.00, 0.00, 'Polinesia Francese');

INSERT INTO REGALO (username_coppia, data_evento, nome, descrizione, prezzo, tipologia, link, negozio, stato) VALUES
('marco_elena', '2025-06-14', 'Voli A/R Tokyo', 'Biglietti aerei per il viaggio di nozze', 2400.00, 'QUOTE_LIBERE', NULL, 'Agenzia Viaggi Orizzonti', 'disponibile'),
('marco_elena', '2025-06-14', 'Macchina Caffe Espresso', 'Macchina caffe automatica acciaio', 650.00, 'INTERO', NULL, 'Rinascente Bologna', 'disponibile'),
('luca_chiara', '2025-09-20', 'Tenda Lodge Serengeti', '3 notti in lodge nel parco Serengeti', 1800.00, 'QUOTE_LIBERE', NULL, 'Safari Tours', 'disponibile'),
('davide_giulia', '2026-05-16', 'Tour Anello d Islanda', 'Noleggio 4x4 e alloggi', 2500.00, 'QUOTE_LIBERE', NULL, 'Nordic Travel', 'disponibile'),
('alessandro_federica', '2026-07-11', 'Bungalow Bora Bora', 'Soggiorno sull acqua 4 notti', 4000.00, 'QUOTE_LIBERE', NULL, 'Tahiti Dreams', 'disponibile');

-- 34. QUOTA_REGALO (include regalo specifico, regalo intero, donazione da invitato assente RIFIUTATO, e quota libera NULL)
INSERT INTO QUOTA_REGALO (codice_fiscale, username_coppia, data_evento, data_prenotazione, quota, messaggio_auguri, stato, nome_regalo) VALUES
('INVMRT80A01F205X', 'marco_elena', '2025-06-14', '2025-05-10 11:00:00', 500.00, 'Buon viaggio meraviglioso!', 'confermato', 'Voli A/R Tokyo'),
('INVSRN84B45F205Y', 'marco_elena', '2025-06-14', '2025-05-12 18:30:00', 650.00, 'Per i vostri caffe mattutini!', 'confermato', 'Macchina Caffe Espresso'),
('INVFBR79C12A944Z', 'marco_elena', '2025-06-14', '2025-05-20 09:15:00', 300.00, 'Purtroppo non posso esserci ma vi abbraccio!', 'confermato', NULL),
('INVMRT80A01F205X', 'luca_chiara', '2025-09-20', '2025-07-01 14:20:00', 400.00, 'Viva gli sposi!', 'confermato', 'Tenda Lodge Serengeti'),
('INVCLD95D50A944W', 'luca_chiara', '2025-09-20', '2025-07-05 19:00:00', 600.00, 'Tanti auguri sorellina!', 'confermato', NULL),
('INVSRN84B45F205Y', 'alessandro_federica', '2026-07-11', '2025-08-01 10:00:00', 350.00, 'Siete splendidi!', 'confermato', 'Bungalow Bora Bora');

-- 35. RECENSIONE & 36. FOTO (solo su evento completato marco_elena)
INSERT INTO RECENSIONE (username_coppia, data_evento, voto, testo, data, tag_stile, stagione) VALUES
('marco_elena', '2025-06-14', 5, 'Organizzazione impeccabile, ogni dettaglio curato con amore e zero stress!', '2025-06-25', 'Classico, Romantico, Floreale', 'Estate');

INSERT INTO FOTO (username_coppia, data_evento, percorso_file, didascalia, autore, data_scatto) VALUES
('marco_elena', '2025-06-14', '/portfolio/2025/marco_elena_ingresso.jpg', 'Ingresso trionfale in Basilica', 'Luce & Ombra Studio Foto', '2025-06-14'),
('marco_elena', '2025-06-14', '/portfolio/2025/marco_elena_taglio_torta.jpg', 'Taglio della torta sotto le luci della Limonaia', 'Luce & Ombra Studio Foto', '2025-06-14');
