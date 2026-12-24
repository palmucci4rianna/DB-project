-- =============================================================================
-- PROGETTAZIONE FISICA DATABASE: WEDDING PLANNER AGENCY
-- DBMS Target: MySQL 8.0 Community Server (Storage Engine: InnoDB)
-- File: sql/ddl.sql
-- Autori: Arianna Palmucci, Daniele Zappala, Favour Osaretin Emuwahen
-- Corso di Basi di Dati - Universita di Bologna (Prof.ssa Annalisa Franco)
-- Nota MySQL 8: sulle FK le cui colonne partecipano a vincoli CHECK si adotta
-- ON UPDATE RESTRICT per evitare l'errore 3823 (check constraint + cascade).
-- =============================================================================

DROP DATABASE IF EXISTS wedding_planner;
CREATE DATABASE wedding_planner
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE wedding_planner;

SET foreign_key_checks = 1;

-- =============================================================================
-- PARTE 1: DEFINIZIONE TABELLE E VINCOLI DDL (36 RELAZIONI)
-- =============================================================================

-- 1. SOGGETTI FISICI: PERSONA
CREATE TABLE PERSONA (
    codice_fiscale      VARCHAR(16)     NOT NULL,
    nome                VARCHAR(50)     NOT NULL,
    cognome             VARCHAR(50)     NOT NULL,
    email               VARCHAR(100)    NULL,
    telefono            VARCHAR(20)     NULL,
    CONSTRAINT pk_persona PRIMARY KEY (codice_fiscale),
    CONSTRAINT chk_persona_cf_len CHECK (CHAR_LENGTH(codice_fiscale) = 16)
) ENGINE=InnoDB;

-- 2. STAFF AZIENDALE: DIPENDENTE (Sottotipo di PERSONA)
CREATE TABLE DIPENDENTE (
    codice_fiscale      VARCHAR(16)     NOT NULL,
    data_assunzione     DATE            NOT NULL,
    data_fine_rapporto  DATE            NULL,
    CONSTRAINT pk_dipendente PRIMARY KEY (codice_fiscale),
    CONSTRAINT fk_dipendente_persona FOREIGN KEY (codice_fiscale)
        REFERENCES PERSONA (codice_fiscale) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_dipendente_fine_rapporto CHECK (data_fine_rapporto IS NULL OR data_fine_rapporto >= data_assunzione)
) ENGINE=InnoDB;

-- 3. OSPITI: INVITATO (Sottotipo di PERSONA)
CREATE TABLE INVITATO (
    codice_fiscale      VARCHAR(16)     NOT NULL,
    fascia_eta          VARCHAR(30)     NOT NULL DEFAULT 'ADULTO',
    CONSTRAINT pk_invitato PRIMARY KEY (codice_fiscale),
    CONSTRAINT fk_invitato_persona FOREIGN KEY (codice_fiscale)
        REFERENCES PERSONA (codice_fiscale) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_invitato_fascia CHECK (fascia_eta IN ('NEONATO', 'BAMBINO', 'RAGAZZO', 'ADULTO', 'SENIOR'))
) ENGINE=InnoDB;

-- 4. MANSIONI AZIENDALI: RUOLO
CREATE TABLE RUOLO (
    nome                        VARCHAR(50)     NOT NULL,
    descrizione                 VARCHAR(255)    NULL,
    max_eventi_contemporanei    INT             NOT NULL,
    CONSTRAINT pk_ruolo PRIMARY KEY (nome),
    CONSTRAINT chk_ruolo_max_eventi CHECK (max_eventi_contemporanei > 0)
) ENGINE=InnoDB;

-- 5. ABILITAZIONE RUOLI: RICOPRE (N:M DIPENDENTE - RUOLO)
CREATE TABLE RICOPRE (
    dipendente_cf       VARCHAR(16)     NOT NULL,
    nome_ruolo          VARCHAR(50)     NOT NULL,
    CONSTRAINT pk_ricopre PRIMARY KEY (dipendente_cf, nome_ruolo),
    CONSTRAINT fk_ricopre_dip FOREIGN KEY (dipendente_cf)
        REFERENCES DIPENDENTE (codice_fiscale) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ricopre_ruolo FOREIGN KEY (nome_ruolo)
        REFERENCES RUOLO (nome) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 6. CAUSALI ASSENZA: MOTIVO_ASSENZA
CREATE TABLE MOTIVO_ASSENZA (
    categoria           VARCHAR(50)     NOT NULL,
    descrizione         VARCHAR(255)    NULL,
    remunerata          CHAR(1)         NOT NULL DEFAULT 'S',
    CONSTRAINT pk_motivo_assenza PRIMARY KEY (categoria),
    CONSTRAINT chk_motivo_remunerata CHECK (remunerata IN ('S', 'N'))
) ENGINE=InnoDB;

-- 7. CALENDARIO INDISPONIBILITA: ASSENZA (Debole da DIPENDENTE)
CREATE TABLE ASSENZA (
    dipendente_cf       VARCHAR(16)     NOT NULL,
    data_inizio         DATE            NOT NULL,
    data_fine           DATE            NOT NULL,
    note                VARCHAR(255)    NULL,
    categoria_assenza   VARCHAR(50)     NOT NULL,
    CONSTRAINT pk_assenza PRIMARY KEY (dipendente_cf, data_inizio),
    CONSTRAINT fk_assenza_dip FOREIGN KEY (dipendente_cf)
        REFERENCES DIPENDENTE (codice_fiscale) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_assenza_motivo FOREIGN KEY (categoria_assenza)
        REFERENCES MOTIVO_ASSENZA (categoria) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_assenza_date CHECK (data_fine >= data_inizio)
) ENGINE=InnoDB;

-- 8. COMMITTENTI: COPPIA (CONIUGE collassato in PERSONA)
-- FIX MySQL 8: ON UPDATE RESTRICT su cf_coniuge1/2 per compatibilita con CHECK
CREATE TABLE COPPIA (
    username            VARCHAR(50)     NOT NULL,
    cf_coniuge1         VARCHAR(16)     NOT NULL,
    cf_coniuge2         VARCHAR(16)     NOT NULL,
    data_registrazione  DATE            NOT NULL,
    data_prevista       DATE            NULL,
    budget_indicativo   DECIMAL(10,2)   NULL,
    CONSTRAINT pk_coppia PRIMARY KEY (username),
    CONSTRAINT uq_coppia_coniugi UNIQUE (cf_coniuge1, cf_coniuge2),
    CONSTRAINT fk_coppia_coniuge1 FOREIGN KEY (cf_coniuge1)
        REFERENCES PERSONA (codice_fiscale) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_coppia_coniuge2 FOREIGN KEY (cf_coniuge2)
        REFERENCES PERSONA (codice_fiscale) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_coppia_due_coniugi_distinti CHECK (cf_coniuge1 < cf_coniuge2),
    CONSTRAINT chk_coppia_budget_positivo CHECK (budget_indicativo IS NULL OR budget_indicativo > 0)
) ENGINE=InnoDB;

-- 9. COMUNICAZIONI COPPIA-STAFF: COMUNICAZIONE
CREATE TABLE COMUNICAZIONE (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_ora            DATETIME        NOT NULL,
    direzione           VARCHAR(20)     NOT NULL,
    oggetto             VARCHAR(150)    NOT NULL,
    contenuto           TEXT            NOT NULL,
    argomento           VARCHAR(100)    NOT NULL,
    allegati            VARCHAR(500)    NULL,
    dipendente_cf       VARCHAR(16)     NOT NULL,
    CONSTRAINT pk_comunicazione PRIMARY KEY (username_coppia, data_ora),
    CONSTRAINT fk_com_coppia FOREIGN KEY (username_coppia)
        REFERENCES COPPIA (username) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_com_dip FOREIGN KEY (dipendente_cf)
        REFERENCES DIPENDENTE (codice_fiscale) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_com_direzione CHECK (direzione IN ('coppia_a_agenzia', 'agenzia_a_coppia'))
) ENGINE=InnoDB;

-- 10. CONSULENZE: APPUNTAMENTO
CREATE TABLE APPUNTAMENTO (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_ora            DATETIME        NOT NULL,
    modalita            VARCHAR(30)     NOT NULL,
    luogo               VARCHAR(150)    NULL,
    durata_minuti       INT             NOT NULL DEFAULT 60,
    resoconto           TEXT            NULL,
    dipendente_cf       VARCHAR(16)     NOT NULL,
    CONSTRAINT pk_appuntamento PRIMARY KEY (username_coppia, data_ora),
    CONSTRAINT fk_app_coppia FOREIGN KEY (username_coppia)
        REFERENCES COPPIA (username) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_app_dip FOREIGN KEY (dipendente_cf)
        REFERENCES DIPENDENTE (codice_fiscale) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_app_modalita CHECK (modalita IN ('in_presenza', 'videocall', 'telefonico', 'sopralluogo')),
    CONSTRAINT chk_app_durata CHECK (durata_minuti > 0)
) ENGINE=InnoDB;

-- 11. TIPOLOGIE RITO: TIPO_CERIMONIA
CREATE TABLE TIPO_CERIMONIA (
    nome                VARCHAR(50)     NOT NULL,
    descrizione         VARCHAR(255)    NULL,
    CONSTRAINT pk_tipo_cerimonia PRIMARY KEY (nome)
) ENGINE=InnoDB;

-- 12. PROGETTO NUZIALE: EVENTO (con ridondanza n_invitati_confermati)
CREATE TABLE EVENTO (
    username_coppia         VARCHAR(50)     NOT NULL,
    data                    DATE            NOT NULL,
    tipologia               VARCHAR(50)     NOT NULL DEFAULT 'matrimonio',
    budget_approvato        DECIMAL(10,2)   NOT NULL,
    n_invitati_previsti     INT             NOT NULL,
    n_invitati_confermati   INT             NOT NULL DEFAULT 0,
    stato                   VARCHAR(25)     NOT NULL DEFAULT 'in_pianificazione',
    tipo_cerimonia          VARCHAR(50)     NULL,
    CONSTRAINT pk_evento PRIMARY KEY (username_coppia, data),
    CONSTRAINT fk_evento_coppia FOREIGN KEY (username_coppia)
        REFERENCES COPPIA (username) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_evento_tipo_cerimonia FOREIGN KEY (tipo_cerimonia)
        REFERENCES TIPO_CERIMONIA (nome) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_evento_budget CHECK (budget_approvato > 0),
    CONSTRAINT chk_evento_invitati CHECK (n_invitati_previsti > 0 AND n_invitati_confermati >= 0),
    CONSTRAINT chk_evento_stato CHECK (stato IN ('in_pianificazione', 'confermato', 'completato', 'annullato'))
) ENGINE=InnoDB;

-- 13. ASSEGNAZIONE STAFF SU EVENTO CON RUOLO: ASSEGNAZIONE
CREATE TABLE ASSEGNAZIONE (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    dipendente_cf       VARCHAR(16)     NOT NULL,
    data_inizio         DATE            NOT NULL,
    data_fine           DATE            NULL,
    motivo_cambio       VARCHAR(150)    NULL,
    nome_ruolo          VARCHAR(50)     NOT NULL,
    CONSTRAINT pk_assegnazione PRIMARY KEY (username_coppia, data_evento, dipendente_cf, data_inizio),
    CONSTRAINT fk_ass_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ass_dip FOREIGN KEY (dipendente_cf)
        REFERENCES DIPENDENTE (codice_fiscale) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_ass_ruolo FOREIGN KEY (nome_ruolo)
        REFERENCES RUOLO (nome) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_ass_date CHECK (data_fine IS NULL OR data_fine >= data_inizio)
) ENGINE=InnoDB;

-- 14. SEDI E STRUTTURE: LOCATION
CREATE TABLE LOCATION (
    nome                VARCHAR(100)    NOT NULL,
    indirizzo           VARCHAR(200)    NOT NULL,
    capienza_max        INT             NOT NULL,
    prezzo_affitto      DECIMAL(10,2)   NOT NULL,
    servizi_inclusi     VARCHAR(500)    NULL,
    CONSTRAINT pk_location PRIMARY KEY (nome, indirizzo),
    CONSTRAINT chk_loc_capienza CHECK (capienza_max > 0),
    CONSTRAINT chk_loc_prezzo CHECK (prezzo_affitto >= 0)
) ENGINE=InnoDB;

-- 15. SEDI UTILIZZATE PER EVENTO: SI_SVOLGE (N:M EVENTO - LOCATION)
CREATE TABLE SI_SVOLGE (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    nome_location       VARCHAR(100)    NOT NULL,
    indirizzo_location  VARCHAR(200)    NOT NULL,
    ora_inizio          TIME            NOT NULL,
    ora_fine            TIME            NOT NULL,
    uso                 VARCHAR(100)    NOT NULL,
    CONSTRAINT pk_si_svolge PRIMARY KEY (username_coppia, data_evento, nome_location, indirizzo_location),
    CONSTRAINT fk_ss_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ss_location FOREIGN KEY (nome_location, indirizzo_location)
        REFERENCES LOCATION (nome, indirizzo) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_ss_orari CHECK (ora_fine > ora_inizio)
) ENGINE=InnoDB;

-- 16. DISPOSIZIONE SALA: TAVOLO
CREATE TABLE TAVOLO (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    nome                VARCHAR(50)     NOT NULL,
    capienza            INT             NOT NULL,
    posizione           VARCHAR(100)    NULL,
    CONSTRAINT pk_tavolo PRIMARY KEY (username_coppia, data_evento, nome),
    CONSTRAINT fk_tavolo_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_tavolo_capienza CHECK (capienza > 0)
) ENGINE=InnoDB;

-- 17. CATALOGO AGENZIA: PACCHETTO
CREATE TABLE PACCHETTO (
    nome                VARCHAR(80)     NOT NULL,
    descrizione         VARCHAR(500)    NULL,
    prezzo_base         DECIMAL(10,2)   NOT NULL,
    CONSTRAINT pk_pacchetto PRIMARY KEY (nome),
    CONSTRAINT chk_pacchetto_prezzo CHECK (prezzo_base >= 0)
) ENGINE=InnoDB;

-- 18. SETTORI MERCEOLOGICI: CATEGORIA_FORNITORE
CREATE TABLE CATEGORIA_FORNITORE (
    nome                VARCHAR(50)     NOT NULL,
    descrizione         VARCHAR(255)    NULL,
    CONSTRAINT pk_categoria_fornitore PRIMARY KEY (nome)
) ENGINE=InnoDB;

-- 19. CATEGORIE COMPRESE NEL PACCHETTO: INCLUDE (N:M)
CREATE TABLE INCLUDE (
    nome_pacchetto      VARCHAR(80)     NOT NULL,
    nome_categoria      VARCHAR(50)     NOT NULL,
    CONSTRAINT pk_include PRIMARY KEY (nome_pacchetto, nome_categoria),
    CONSTRAINT fk_inc_pacchetto FOREIGN KEY (nome_pacchetto)
        REFERENCES PACCHETTO (nome) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_inc_categoria FOREIGN KEY (nome_categoria)
        REFERENCES CATEGORIA_FORNITORE (nome) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 20. MANDATO AGENZIA-COPPIA: INCARICO (1:1 con EVENTO)
CREATE TABLE INCARICO (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    data_firma          DATE            NOT NULL,
    compenso_pattuito   DECIMAL(10,2)   NOT NULL,
    stato               VARCHAR(25)     NOT NULL DEFAULT 'attivo',
    nome_pacchetto      VARCHAR(80)     NOT NULL,
    CONSTRAINT pk_incarico PRIMARY KEY (username_coppia, data_evento),
    CONSTRAINT fk_inc_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_inc_pac FOREIGN KEY (nome_pacchetto)
        REFERENCES PACCHETTO (nome) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_inc_compenso CHECK (compenso_pattuito >= 0),
    CONSTRAINT chk_inc_data CHECK (data_firma <= data_evento),
    CONSTRAINT chk_inc_stato CHECK (stato IN ('attivo', 'saldato', 'annullato'))
) ENGINE=InnoDB;

-- 21. VERSAMENTI COPPIA: PAGAMENTO (Debole da INCARICO)
CREATE TABLE PAGAMENTO (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    data                DATE            NOT NULL,
    importo             DECIMAL(10,2)   NOT NULL,
    tipo                VARCHAR(30)     NOT NULL,
    metodo              VARCHAR(30)     NOT NULL,
    CONSTRAINT pk_pagamento PRIMARY KEY (username_coppia, data_evento, data),
    CONSTRAINT fk_pag_incarico FOREIGN KEY (username_coppia, data_evento)
        REFERENCES INCARICO (username_coppia, data_evento) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_pag_importo CHECK (importo > 0),
    CONSTRAINT chk_pag_tipo CHECK (tipo IN ('acconto', 'rata', 'saldo')),
    CONSTRAINT chk_pag_metodo CHECK (metodo IN ('bonifico', 'carta', 'assegno', 'contanti'))
) ENGINE=InnoDB;

-- 22. ANAGRAFICA PARTNER: FORNITORE (senza flag attivo; gestito via COLLABORAZIONE)
CREATE TABLE FORNITORE (
    partita_iva         VARCHAR(20)     NOT NULL,
    ragione_sociale     VARCHAR(100)    NOT NULL,
    email               VARCHAR(100)    NOT NULL,
    telefono            VARCHAR(20)     NOT NULL,
    zona_operativa      VARCHAR(100)    NOT NULL,
    valutazione_interna DECIMAL(3,2)    NULL,
    nome_categoria      VARCHAR(50)     NOT NULL,
    CONSTRAINT pk_fornitore PRIMARY KEY (partita_iva),
    CONSTRAINT fk_forn_categoria FOREIGN KEY (nome_categoria)
        REFERENCES CATEGORIA_FORNITORE (nome) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_forn_val CHECK (valutazione_interna IS NULL OR (valutazione_interna >= 1.00 AND valutazione_interna <= 5.00))
) ENGINE=InnoDB;

-- 23. STORICO CONVENZIONI: COLLABORAZIONE
CREATE TABLE COLLABORAZIONE (
    fornitore_piva      VARCHAR(20)     NOT NULL,
    data_inizio         DATE            NOT NULL,
    data_fine           DATE            NULL,
    stato               VARCHAR(20)     NOT NULL DEFAULT 'attiva',
    valutazione         DECIMAL(3,2)    NULL,
    note                VARCHAR(255)    NULL,
    CONSTRAINT pk_collaborazione PRIMARY KEY (fornitore_piva, data_inizio),
    CONSTRAINT fk_coll_forn FOREIGN KEY (fornitore_piva)
        REFERENCES FORNITORE (partita_iva) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_coll_stato CHECK (stato IN ('attiva', 'sospesa', 'cessata')),
    CONSTRAINT chk_coll_date CHECK (data_fine IS NULL OR data_fine >= data_inizio)
) ENGINE=InnoDB;

-- 24. OFFERTE ECONOMICHE: PREVENTIVO
CREATE TABLE PREVENTIVO (
    fornitore_piva      VARCHAR(20)     NOT NULL,
    numero              VARCHAR(50)     NOT NULL,
    data_emissione      DATE            NOT NULL,
    importo             DECIMAL(10,2)   NOT NULL,
    descrizione_servizi TEXT            NOT NULL,
    stato               VARCHAR(20)     NOT NULL DEFAULT 'in_attesa',
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    dipendente_cf       VARCHAR(16)     NOT NULL,
    CONSTRAINT pk_preventivo PRIMARY KEY (fornitore_piva, numero),
    CONSTRAINT fk_prev_forn FOREIGN KEY (fornitore_piva)
        REFERENCES FORNITORE (partita_iva) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_prev_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_prev_dip FOREIGN KEY (dipendente_cf)
        REFERENCES DIPENDENTE (codice_fiscale) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_prev_importo CHECK (importo > 0),
    CONSTRAINT chk_prev_stato CHECK (stato IN ('in_attesa', 'accettato', 'rifiutato', 'scaduto'))
) ENGINE=InnoDB;

-- 25. ACCORDI VINCOLANTI: CONTRATTO (1:1 con PREVENTIVO)
CREATE TABLE CONTRATTO (
    fornitore_piva      VARCHAR(20)     NOT NULL,
    numero_preventivo   VARCHAR(50)     NOT NULL,
    data_firma          DATE            NOT NULL,
    importo_definitivo  DECIMAL(10,2)   NOT NULL,
    acconto             DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    saldo               DECIMAL(10,2)   NOT NULL,
    stato_pagamento     VARCHAR(20)     NOT NULL DEFAULT 'acconto',
    penali              TEXT            NULL,
    commissione_agenzia DECIMAL(10,2)   NULL DEFAULT 0.00,
    CONSTRAINT pk_contratto PRIMARY KEY (fornitore_piva, numero_preventivo),
    CONSTRAINT fk_contr_prev FOREIGN KEY (fornitore_piva, numero_preventivo)
        REFERENCES PREVENTIVO (fornitore_piva, numero) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_contr_importi CHECK (importo_definitivo > 0 AND acconto >= 0 AND saldo >= 0 AND (acconto + saldo = importo_definitivo)),
    CONSTRAINT chk_contr_comm CHECK (commissione_agenzia IS NULL OR commissione_agenzia >= 0),
    CONSTRAINT chk_contr_stato CHECK (stato_pagamento IN ('da_pagare', 'acconto', 'saldato'))
) ENGINE=InnoDB;

-- 26. MODELLI CHECKLIST: TEMPLATE_CHECKLIST
CREATE TABLE TEMPLATE_CHECKLIST (
    nome                VARCHAR(80)     NOT NULL,
    descrizione         VARCHAR(255)    NULL,
    tipo_cerimonia      VARCHAR(50)     NOT NULL,
    CONSTRAINT pk_template_checklist PRIMARY KEY (nome),
    CONSTRAINT fk_tpl_tipo_cerimonia FOREIGN KEY (tipo_cerimonia)
        REFERENCES TIPO_CERIMONIA (nome) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 27. VOCI STANDARD TEMPLATE: VOCE_CHECKLIST
CREATE TABLE VOCE_CHECKLIST (
    nome_template       VARCHAR(80)     NOT NULL,
    titolo              VARCHAR(120)    NOT NULL,
    descrizione         VARCHAR(255)    NULL,
    fase                VARCHAR(50)     NOT NULL,
    priorita            VARCHAR(20)     NOT NULL DEFAULT 'MEDIA',
    giorni_prima        INT             NOT NULL,
    CONSTRAINT pk_voce_checklist PRIMARY KEY (nome_template, titolo),
    CONSTRAINT fk_vc_template FOREIGN KEY (nome_template)
        REFERENCES TEMPLATE_CHECKLIST (nome) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_vc_priorita CHECK (priorita IN ('ALTA', 'MEDIA', 'BASSA')),
    CONSTRAINT chk_vc_giorni CHECK (giorni_prima >= 0)
) ENGINE=InnoDB;

-- 28. COMPITI OPERATIVI EVENTO: ATTIVITA_CHECKLIST (diretta su EVENTO)
CREATE TABLE ATTIVITA_CHECKLIST (
    username_coppia         VARCHAR(50)     NOT NULL,
    data_evento             DATE            NOT NULL,
    titolo                  VARCHAR(120)    NOT NULL,
    descrizione             VARCHAR(255)    NULL,
    fase                    VARCHAR(50)     NOT NULL,
    priorita                VARCHAR(20)     NOT NULL DEFAULT 'MEDIA',
    scadenza                DATE            NOT NULL,
    data_completamento      DATE            NULL,
    dipendente_cf           VARCHAR(16)     NOT NULL,
    fornitore_piva          VARCHAR(20)     NULL,
    voce_template_nome      VARCHAR(80)     NULL,
    voce_template_titolo    VARCHAR(120)    NULL,
    CONSTRAINT pk_attivita_checklist PRIMARY KEY (username_coppia, data_evento, titolo),
    CONSTRAINT fk_ac_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_ac_dip FOREIGN KEY (dipendente_cf)
        REFERENCES DIPENDENTE (codice_fiscale) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_ac_forn FOREIGN KEY (fornitore_piva)
        REFERENCES FORNITORE (partita_iva) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_ac_voce FOREIGN KEY (voce_template_nome, voce_template_titolo)
        REFERENCES VOCE_CHECKLIST (nome_template, titolo) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_ac_priorita CHECK (priorita IN ('ALTA', 'MEDIA', 'BASSA')),
    CONSTRAINT chk_ac_scadenza CHECK (scadenza <= data_evento)
) ENGINE=InnoDB;

-- 29. REGIA ORARIA: ATTIVITA_TIMELINE (diretta su EVENTO, exact-1 dipendente/fornitore)
CREATE TABLE ATTIVITA_TIMELINE (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    orario_previsto     TIME            NOT NULL,
    titolo              VARCHAR(120)    NOT NULL,
    durata_minuti       INT             NOT NULL,
    luogo               VARCHAR(100)    NULL,
    stato               VARCHAR(20)     NOT NULL DEFAULT 'pianificata',
    nota_staff          VARCHAR(255)    NULL,
    nota_coppia         VARCHAR(255)    NULL,
    dipendente_cf       VARCHAR(16)     NULL,
    fornitore_piva      VARCHAR(20)     NULL,
    CONSTRAINT pk_attivita_timeline PRIMARY KEY (username_coppia, data_evento, orario_previsto, titolo),
    CONSTRAINT fk_at_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_at_dip FOREIGN KEY (dipendente_cf)
        REFERENCES DIPENDENTE (codice_fiscale) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_at_forn FOREIGN KEY (fornitore_piva)
        REFERENCES FORNITORE (partita_iva) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_at_durata CHECK (durata_minuti > 0),
    CONSTRAINT chk_at_stato CHECK (stato IN ('pianificata', 'in_corso', 'completata', 'annullata')),
    CONSTRAINT chk_at_exact_one_resp CHECK (
        (dipendente_cf IS NOT NULL AND fornitore_piva IS NULL)
        OR (dipendente_cf IS NULL AND fornitore_piva IS NOT NULL)
    )
) ENGINE=InnoDB;

-- 30. OMAGGI OSPITI: BOMBONIERA
CREATE TABLE BOMBONIERA (
    tipologia           VARCHAR(50)     NOT NULL,
    descrizione         VARCHAR(255)    NULL,
    target              VARCHAR(50)     NOT NULL DEFAULT 'OSPITE',
    CONSTRAINT pk_bomboniera PRIMARY KEY (tipologia)
) ENGINE=InnoDB;

-- 31. PRESENZE, DIETE E POSTI: PARTECIPAZIONE
-- FIX MySQL 8: ON UPDATE RESTRICT su tavolo_nome per compatibilita con CHECK
CREATE TABLE PARTECIPAZIONE (
    codice_fiscale      VARCHAR(16)     NOT NULL,
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    stato               VARCHAR(20)     NOT NULL DEFAULT 'IN_ATTESA',
    relazione_sposi     VARCHAR(50)     NOT NULL,
    allergie            VARCHAR(255)    NULL,
    preferenza_menu     VARCHAR(50)     NULL DEFAULT 'STANDARD',
    trasporto           VARCHAR(50)     NOT NULL DEFAULT 'AUTONOMO',
    presente            CHAR(1)         NULL,
    note                VARCHAR(255)    NULL,
    tavolo_nome         VARCHAR(50)     NULL,
    bomboniera_tipologia VARCHAR(50)    NULL,
    CONSTRAINT pk_partecipazione PRIMARY KEY (codice_fiscale, username_coppia, data_evento),
    -- RESTRICT e non CASCADE: le cancellazioni a cascata non attivano i trigger delle ridondanze
    CONSTRAINT fk_part_invitato FOREIGN KEY (codice_fiscale)
        REFERENCES INVITATO (codice_fiscale) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_part_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_part_tavolo FOREIGN KEY (username_coppia, data_evento, tavolo_nome)
        REFERENCES TAVOLO (username_coppia, data_evento, nome) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_part_bomboniera FOREIGN KEY (bomboniera_tipologia)
        REFERENCES BOMBONIERA (tipologia) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_part_stato CHECK (stato IN ('CONFERMATO', 'RIFIUTATO', 'IN_ATTESA')),
    CONSTRAINT chk_part_tavolo_stato CHECK (tavolo_nome IS NULL OR stato = 'CONFERMATO'),
    CONSTRAINT chk_part_presente CHECK (presente IS NULL OR presente IN ('S', 'N'))
) ENGINE=InnoDB;

-- 32. REGISTRO DONI: LISTA_NOZZE (1:1 con EVENTO, con ridondanza totale_raccolto)
CREATE TABLE LISTA_NOZZE (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    totale_desiderato   DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    totale_raccolto     DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    note                VARCHAR(255)    NULL,
    CONSTRAINT pk_lista_nozze PRIMARY KEY (username_coppia, data_evento),
    CONSTRAINT fk_ln_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_ln_totali CHECK (totale_desiderato >= 0 AND totale_raccolto >= 0)
) ENGINE=InnoDB;

-- 33. ARTICOLI IN LISTA: REGALO
CREATE TABLE REGALO (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    nome                VARCHAR(120)    NOT NULL,
    descrizione         VARCHAR(255)    NULL,
    prezzo              DECIMAL(10,2)   NOT NULL,
    tipologia           VARCHAR(20)     NOT NULL DEFAULT 'QUOTE_LIBERE',
    link                VARCHAR(255)    NULL,
    negozio             VARCHAR(100)    NULL,
    stato               VARCHAR(20)     NOT NULL DEFAULT 'disponibile',
    CONSTRAINT pk_regalo PRIMARY KEY (username_coppia, data_evento, nome),
    CONSTRAINT fk_reg_ln FOREIGN KEY (username_coppia, data_evento)
        REFERENCES LISTA_NOZZE (username_coppia, data_evento) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_reg_prezzo CHECK (prezzo > 0),
    CONSTRAINT chk_reg_tipologia CHECK (tipologia IN ('INTERO', 'QUOTE_LIBERE', 'QUOTE_FISSE')),
    CONSTRAINT chk_reg_stato CHECK (stato IN ('disponibile', 'in_corso', 'completato'))
) ENGINE=InnoDB;

-- 34. DONAZIONI E QUOTE: QUOTA_REGALO (su regalo o quota libera; ammessa anche se RSVP assente)
CREATE TABLE QUOTA_REGALO (
    codice_fiscale      VARCHAR(16)     NOT NULL,
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    data_prenotazione   DATETIME        NOT NULL,
    quota               DECIMAL(10,2)   NOT NULL,
    messaggio_auguri    VARCHAR(255)    NULL,
    stato               VARCHAR(20)     NOT NULL DEFAULT 'confermato',
    nome_regalo         VARCHAR(120)    NULL,
    CONSTRAINT pk_quota_regalo PRIMARY KEY (codice_fiscale, username_coppia, data_evento, data_prenotazione),
    -- RESTRICT e non CASCADE: le cancellazioni a cascata non attivano i trigger delle ridondanze
    CONSTRAINT fk_qr_partecipazione FOREIGN KEY (codice_fiscale, username_coppia, data_evento)
        REFERENCES PARTECIPAZIONE (codice_fiscale, username_coppia, data_evento) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_qr_regalo FOREIGN KEY (username_coppia, data_evento, nome_regalo)
        REFERENCES REGALO (username_coppia, data_evento, nome) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_qr_quota CHECK (quota > 0),
    CONSTRAINT chk_qr_stato CHECK (stato IN ('confermato', 'annullato', 'in_attesa'))
) ENGINE=InnoDB;

-- 35. FEEDBACK POST-EVENTO: RECENSIONE (1:1 con EVENTO)
CREATE TABLE RECENSIONE (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    voto                INT             NOT NULL,
    testo               TEXT            NULL,
    data                DATE            NOT NULL,
    tag_stile           VARCHAR(150)    NULL,
    stagione            VARCHAR(20)     NOT NULL,
    CONSTRAINT pk_recensione PRIMARY KEY (username_coppia, data_evento),
    CONSTRAINT fk_rec_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT chk_rec_voto CHECK (voto BETWEEN 1 AND 5),
    CONSTRAINT chk_rec_stagione CHECK (stagione IN ('Primavera', 'Estate', 'Autunno', 'Inverno')),
    CONSTRAINT chk_rec_stagione_coerente CHECK (
        (MONTH(data_evento) IN (3, 4, 5) AND stagione = 'Primavera') OR
        (MONTH(data_evento) IN (6, 7, 8) AND stagione = 'Estate') OR
        (MONTH(data_evento) IN (9, 10, 11) AND stagione = 'Autunno') OR
        (MONTH(data_evento) IN (12, 1, 2) AND stagione = 'Inverno')
    )
) ENGINE=InnoDB;

-- 36. PORTFOLIO FOTOGRAFICO: FOTO
CREATE TABLE FOTO (
    username_coppia     VARCHAR(50)     NOT NULL,
    data_evento         DATE            NOT NULL,
    percorso_file       VARCHAR(255)    NOT NULL,
    didascalia          VARCHAR(255)    NULL,
    autore              VARCHAR(100)    NULL,
    data_scatto         DATE            NULL,
    CONSTRAINT pk_foto PRIMARY KEY (username_coppia, data_evento, percorso_file),
    CONSTRAINT fk_foto_evento FOREIGN KEY (username_coppia, data_evento)
        REFERENCES EVENTO (username_coppia, data) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =============================================================================
-- PARTE 2: INDICI SECONDARI B-TREE PER OTTIMIZZAZIONE PRESTAZIONALE
-- =============================================================================

CREATE INDEX idx_prev_evento ON PREVENTIVO (username_coppia, data_evento);
CREATE INDEX idx_part_tavolo ON PARTECIPAZIONE (username_coppia, data_evento, tavolo_nome);
CREATE INDEX idx_quota_regalo_evento ON QUOTA_REGALO (username_coppia, data_evento, nome_regalo);
CREATE INDEX idx_forn_cat ON FORNITORE (nome_categoria);
CREATE INDEX idx_ass_dip_attive ON ASSEGNAZIONE (dipendente_cf, data_fine);
CREATE INDEX idx_ac_scadenza ON ATTIVITA_CHECKLIST (scadenza, data_completamento);


-- =============================================================================
-- PARTE 3: TRIGGER PROCEDURALI PER VINCOLI INESPRESSI E RIDONDANZE
-- =============================================================================

DELIMITER //

-- [V-04] Non sovrapposizione assenze dello stesso dipendente
CREATE TRIGGER trg_assenza_before_insert
BEFORE INSERT ON ASSENZA
FOR EACH ROW
BEGIN
    DECLARE v_overlap INT DEFAULT 0;
    SELECT COUNT(*) INTO v_overlap
    FROM ASSENZA
    WHERE dipendente_cf = NEW.dipendente_cf
      AND data_inizio <= NEW.data_fine
      AND data_fine >= NEW.data_inizio;
    IF v_overlap > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-04] Periodo di assenza sovrapposto ad un intervallo gia registrato.';
    END IF;
END //

CREATE TRIGGER trg_assenza_before_update
BEFORE UPDATE ON ASSENZA
FOR EACH ROW
BEGIN
    DECLARE v_overlap INT DEFAULT 0;
    SELECT COUNT(*) INTO v_overlap
    FROM ASSENZA
    WHERE dipendente_cf = NEW.dipendente_cf
      AND data_inizio <> OLD.data_inizio
      AND data_inizio <= NEW.data_fine
      AND data_fine >= NEW.data_inizio;
    IF v_overlap > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-04] Periodo di assenza sovrapposto ad un intervallo gia registrato.';
    END IF;
END //

-- [V-05, V-06, V-07] Coerenza ruolo abilitato, assenza, unicita attiva e max carico
CREATE TRIGGER trg_assegnazione_before_insert
BEFORE INSERT ON ASSEGNAZIONE
FOR EACH ROW
BEGIN
    DECLARE v_abilitato INT DEFAULT 0;
    DECLARE v_assente INT DEFAULT 0;
    DECLARE v_attive_ev_ruolo INT DEFAULT 0;
    DECLARE v_attive_dip INT DEFAULT 0;
    DECLARE v_max_permessi INT DEFAULT 0;

    SELECT COUNT(*) INTO v_abilitato
    FROM RICOPRE
    WHERE dipendente_cf = NEW.dipendente_cf AND nome_ruolo = NEW.nome_ruolo;
    IF v_abilitato = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-05] Il dipendente non risulta abilitato al ruolo specificato.';
    END IF;

    SELECT COUNT(*) INTO v_assente
    FROM ASSENZA
    WHERE dipendente_cf = NEW.dipendente_cf
      AND data_inizio <= NEW.data_evento
      AND data_fine >= NEW.data_evento;
    IF v_assente > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-05] Il dipendente risulta assente nella data dell evento.';
    END IF;

    IF NEW.data_fine IS NULL THEN
        SELECT COUNT(*) INTO v_attive_ev_ruolo
        FROM ASSEGNAZIONE
        WHERE username_coppia = NEW.username_coppia
          AND data_evento = NEW.data_evento
          AND nome_ruolo = NEW.nome_ruolo
          AND data_fine IS NULL;
        IF v_attive_ev_ruolo > 0 THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '[V-07] Esiste gia un assegnazione attiva per questo evento e ruolo.';
        END IF;

        SELECT COUNT(*) INTO v_attive_dip
        FROM ASSEGNAZIONE a
        JOIN EVENTO e ON e.username_coppia = a.username_coppia AND e.data = a.data_evento
        WHERE a.dipendente_cf = NEW.dipendente_cf
          AND a.nome_ruolo = NEW.nome_ruolo
          AND a.data_fine IS NULL
          AND e.stato IN ('in_pianificazione', 'confermato');

        SELECT max_eventi_contemporanei INTO v_max_permessi
        FROM RUOLO WHERE nome = NEW.nome_ruolo;

        IF v_attive_dip >= v_max_permessi THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '[V-06] Limite massimo eventi contemporanei raggiunto per questo ruolo.';
        END IF;
    END IF;
END //

-- [V-08] Non sovrapposizione oraria sulla stessa location nella medesima data
CREATE TRIGGER trg_si_svolge_before_insert
BEFORE INSERT ON SI_SVOLGE
FOR EACH ROW
BEGIN
    DECLARE v_overlap INT DEFAULT 0;
    SELECT COUNT(*) INTO v_overlap
    FROM SI_SVOLGE
    WHERE nome_location = NEW.nome_location
      AND indirizzo_location = NEW.indirizzo_location
      AND data_evento = NEW.data_evento
      AND ora_inizio < NEW.ora_fine
      AND ora_fine > NEW.ora_inizio;
    IF v_overlap > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-08] Location gia impegnata in questa fascia oraria nella data indicata.';
    END IF;
END //

-- [V-11] Capienza massima del tavolo in fase di assegnazione posto
CREATE TRIGGER trg_partecipazione_before_insert
BEFORE INSERT ON PARTECIPAZIONE
FOR EACH ROW
BEGIN
    DECLARE v_capienza INT DEFAULT 0;
    DECLARE v_occupati INT DEFAULT 0;
    IF NEW.tavolo_nome IS NOT NULL THEN
        -- FOR UPDATE blocca la riga del tavolo: due assegnazioni contemporanee si mettono in coda
        SELECT capienza INTO v_capienza
        FROM TAVOLO
        WHERE username_coppia = NEW.username_coppia
          AND data_evento = NEW.data_evento
          AND nome = NEW.tavolo_nome
        FOR UPDATE;
        -- LOCK IN SHARE MODE legge i posti gia confermati da altre transazioni, non una copia vecchia
        SELECT COUNT(*) INTO v_occupati
        FROM PARTECIPAZIONE
        WHERE username_coppia = NEW.username_coppia
          AND data_evento = NEW.data_evento
          AND tavolo_nome = NEW.tavolo_nome
        LOCK IN SHARE MODE;
        IF v_occupati >= v_capienza THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '[V-11] Tavolo completo: capienza massima raggiunta.';
        END IF;
    END IF;
END //

CREATE TRIGGER trg_partecipazione_before_update
BEFORE UPDATE ON PARTECIPAZIONE
FOR EACH ROW
BEGIN
    DECLARE v_capienza INT DEFAULT 0;
    DECLARE v_occupati INT DEFAULT 0;
    IF NEW.tavolo_nome IS NOT NULL AND (OLD.tavolo_nome IS NULL OR NEW.tavolo_nome <> OLD.tavolo_nome) THEN
        -- FOR UPDATE blocca la riga del tavolo: due assegnazioni contemporanee si mettono in coda
        SELECT capienza INTO v_capienza
        FROM TAVOLO
        WHERE username_coppia = NEW.username_coppia
          AND data_evento = NEW.data_evento
          AND nome = NEW.tavolo_nome
        FOR UPDATE;
        -- LOCK IN SHARE MODE legge i posti gia confermati da altre transazioni, non una copia vecchia
        SELECT COUNT(*) INTO v_occupati
        FROM PARTECIPAZIONE
        WHERE username_coppia = NEW.username_coppia
          AND data_evento = NEW.data_evento
          AND tavolo_nome = NEW.tavolo_nome
        LOCK IN SHARE MODE;
        IF v_occupati >= v_capienza THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '[V-11] Tavolo completo: capienza massima raggiunta.';
        END IF;
    END IF;
END //

-- Mantenimento ridondanza EVENTO.n_invitati_confermati
CREATE TRIGGER trg_partecipazione_after_insert
AFTER INSERT ON PARTECIPAZIONE
FOR EACH ROW
BEGIN
    IF NEW.stato = 'CONFERMATO' THEN
        UPDATE EVENTO
        SET n_invitati_confermati = n_invitati_confermati + 1
        WHERE username_coppia = NEW.username_coppia AND data = NEW.data_evento;
    END IF;
END //

CREATE TRIGGER trg_partecipazione_after_update
AFTER UPDATE ON PARTECIPAZIONE
FOR EACH ROW
BEGIN
    IF OLD.stato <> 'CONFERMATO' AND NEW.stato = 'CONFERMATO' THEN
        UPDATE EVENTO
        SET n_invitati_confermati = n_invitati_confermati + 1
        WHERE username_coppia = NEW.username_coppia AND data = NEW.data_evento;
    ELSEIF OLD.stato = 'CONFERMATO' AND NEW.stato <> 'CONFERMATO' THEN
        UPDATE EVENTO
        SET n_invitati_confermati = GREATEST(0, n_invitati_confermati - 1)
        WHERE username_coppia = NEW.username_coppia AND data = NEW.data_evento;
    END IF;
END //

CREATE TRIGGER trg_partecipazione_after_delete
AFTER DELETE ON PARTECIPAZIONE
FOR EACH ROW
BEGIN
    IF OLD.stato = 'CONFERMATO' THEN
        UPDATE EVENTO
        SET n_invitati_confermati = GREATEST(0, n_invitati_confermati - 1)
        WHERE username_coppia = OLD.username_coppia AND data = OLD.data_evento;
    END IF;
END //

-- [V-12, V-13] Collaborazione attiva e coerenza temporale stipula contratto fornitore
CREATE TRIGGER trg_contratto_before_insert
BEFORE INSERT ON CONTRATTO
FOR EACH ROW
BEGIN
    DECLARE v_coll_attive INT DEFAULT 0;
    DECLARE v_prev_stato VARCHAR(20);
    DECLARE v_prev_emissione DATE;
    DECLARE v_evento_data DATE;

    SELECT COUNT(*) INTO v_coll_attive
    FROM COLLABORAZIONE
    WHERE fornitore_piva = NEW.fornitore_piva
      AND stato = 'attiva'
      AND data_inizio <= NEW.data_firma
      AND (data_fine IS NULL OR data_fine >= NEW.data_firma);
    IF v_coll_attive = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-12] Impossibile stipulare contratto: nessuna collaborazione attiva per il fornitore.';
    END IF;

    SELECT p.stato, p.data_emissione, e.data
    INTO v_prev_stato, v_prev_emissione, v_evento_data
    FROM PREVENTIVO p
    JOIN EVENTO e ON p.username_coppia = e.username_coppia AND p.data_evento = e.data
    WHERE p.fornitore_piva = NEW.fornitore_piva AND p.numero = NEW.numero_preventivo;

    IF v_prev_stato <> 'accettato' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-13] Il preventivo deve risultare accettato prima della stipula del contratto.';
    END IF;

    IF NEW.data_firma < v_prev_emissione OR NEW.data_firma > v_evento_data THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-13] Data firma contratto non coerente con emissione preventivo o data evento.';
    END IF;
END //

-- [V-14] Coerenza somma pagamenti rispetto al compenso pattuito nell incarico
CREATE TRIGGER trg_pagamento_before_insert
BEFORE INSERT ON PAGAMENTO
FOR EACH ROW
BEGIN
    DECLARE v_compenso DECIMAL(10,2) DEFAULT 0.00;
    DECLARE v_pagato DECIMAL(10,2) DEFAULT 0.00;

    SELECT compenso_pattuito INTO v_compenso
    FROM INCARICO
    WHERE username_coppia = NEW.username_coppia AND data_evento = NEW.data_evento;

    SELECT COALESCE(SUM(importo), 0.00) INTO v_pagato
    FROM PAGAMENTO
    WHERE username_coppia = NEW.username_coppia AND data_evento = NEW.data_evento;

    IF (v_pagato + NEW.importo) > v_compenso THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-14] La somma dei pagamenti supera il compenso pattuito per l incarico.';
    END IF;
END //

CREATE TRIGGER trg_pagamento_before_update
BEFORE UPDATE ON PAGAMENTO
FOR EACH ROW
BEGIN
    DECLARE v_compenso DECIMAL(10,2) DEFAULT 0.00;
    DECLARE v_altri DECIMAL(10,2) DEFAULT 0.00;

    SELECT compenso_pattuito INTO v_compenso
    FROM INCARICO
    WHERE username_coppia = NEW.username_coppia AND data_evento = NEW.data_evento;

    -- Somma degli altri pagamenti dell incarico, esclusa la riga che si sta modificando
    SELECT COALESCE(SUM(importo), 0.00) INTO v_altri
    FROM PAGAMENTO
    WHERE username_coppia = NEW.username_coppia AND data_evento = NEW.data_evento
      AND NOT (username_coppia = OLD.username_coppia AND data_evento = OLD.data_evento AND data = OLD.data);

    IF (v_altri + NEW.importo) > v_compenso THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-14] La somma dei pagamenti supera il compenso pattuito per l incarico.';
    END IF;
END //

-- [V-03] Plafond massimo regalo su QUOTA_REGALO (quote libere con nome_regalo NULL ammesse)
CREATE TRIGGER trg_quota_regalo_before_insert
BEFORE INSERT ON QUOTA_REGALO
FOR EACH ROW
BEGIN
    DECLARE v_prezzo DECIMAL(10,2) DEFAULT 0.00;
    DECLARE v_tipologia VARCHAR(20);
    DECLARE v_somma_attuale DECIMAL(10,2) DEFAULT 0.00;

    IF NEW.nome_regalo IS NOT NULL THEN
        SELECT prezzo, tipologia INTO v_prezzo, v_tipologia
        FROM REGALO
        WHERE username_coppia = NEW.username_coppia
          AND data_evento = NEW.data_evento
          AND nome = NEW.nome_regalo;

        IF v_tipologia = 'INTERO' AND NEW.quota <> v_prezzo THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '[V-03] Regalo INTERO non frazionabile: la quota deve corrispondere al prezzo intero.';
        END IF;

        SELECT COALESCE(SUM(quota), 0.00) INTO v_somma_attuale
        FROM QUOTA_REGALO
        WHERE username_coppia = NEW.username_coppia
          AND data_evento = NEW.data_evento
          AND nome_regalo = NEW.nome_regalo
          AND stato = 'confermato';

        IF (v_somma_attuale + NEW.quota) > v_prezzo THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '[V-03] La somma delle quote supera il prezzo del regalo.';
        END IF;
    END IF;
END //

CREATE TRIGGER trg_quota_regalo_before_update
BEFORE UPDATE ON QUOTA_REGALO
FOR EACH ROW
BEGIN
    DECLARE v_prezzo DECIMAL(10,2) DEFAULT 0.00;
    DECLARE v_tipologia VARCHAR(20);
    DECLARE v_altre DECIMAL(10,2) DEFAULT 0.00;

    -- Una quota annullata o in attesa non pesa sul regalo: si controllano solo quelle confermate
    IF NEW.nome_regalo IS NOT NULL AND NEW.stato = 'confermato' THEN
        SELECT prezzo, tipologia INTO v_prezzo, v_tipologia
        FROM REGALO
        WHERE username_coppia = NEW.username_coppia
          AND data_evento = NEW.data_evento
          AND nome = NEW.nome_regalo;

        IF v_tipologia = 'INTERO' AND NEW.quota <> v_prezzo THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '[V-03] Regalo INTERO non frazionabile: la quota deve corrispondere al prezzo intero.';
        END IF;

        -- Somma delle altre quote confermate, esclusa la riga che si sta modificando
        SELECT COALESCE(SUM(quota), 0.00) INTO v_altre
        FROM QUOTA_REGALO
        WHERE username_coppia = NEW.username_coppia
          AND data_evento = NEW.data_evento
          AND nome_regalo = NEW.nome_regalo
          AND stato = 'confermato'
          AND NOT (codice_fiscale = OLD.codice_fiscale AND username_coppia = OLD.username_coppia
                   AND data_evento = OLD.data_evento AND data_prenotazione = OLD.data_prenotazione);

        IF (v_altre + NEW.quota) > v_prezzo THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '[V-03] La somma delle quote supera il prezzo del regalo.';
        END IF;
    END IF;
END //

-- Mantenimento ridondanza LISTA_NOZZE.totale_raccolto e stato REGALO
CREATE TRIGGER trg_quota_regalo_after_insert
AFTER INSERT ON QUOTA_REGALO
FOR EACH ROW
BEGIN
    IF NEW.stato = 'confermato' THEN
        UPDATE LISTA_NOZZE
        SET totale_raccolto = totale_raccolto + NEW.quota
        WHERE username_coppia = NEW.username_coppia AND data_evento = NEW.data_evento;

        IF NEW.nome_regalo IS NOT NULL THEN
            UPDATE REGALO r
            SET r.stato = CASE
                WHEN (SELECT COALESCE(SUM(q.quota), 0.00) FROM QUOTA_REGALO q
                      WHERE q.username_coppia = NEW.username_coppia AND q.data_evento = NEW.data_evento
                        AND q.nome_regalo = NEW.nome_regalo AND q.stato = 'confermato') >= r.prezzo
                THEN 'completato'
                ELSE 'in_corso'
            END
            WHERE r.username_coppia = NEW.username_coppia
              AND r.data_evento = NEW.data_evento
              AND r.nome = NEW.nome_regalo;
        END IF;
    END IF;
END //

CREATE TRIGGER trg_quota_regalo_after_update
AFTER UPDATE ON QUOTA_REGALO
FOR EACH ROW
BEGIN
    UPDATE LISTA_NOZZE
    SET totale_raccolto = GREATEST(
        0.00,
        totale_raccolto
        - IF(OLD.stato = 'confermato', OLD.quota, 0.00)
        + IF(NEW.stato = 'confermato', NEW.quota, 0.00)
    )
    WHERE username_coppia = NEW.username_coppia AND data_evento = NEW.data_evento;

    IF OLD.nome_regalo IS NOT NULL THEN
        UPDATE REGALO r
        SET r.stato = CASE
            WHEN (SELECT COALESCE(SUM(q.quota), 0.00) FROM QUOTA_REGALO q
                  WHERE q.username_coppia = OLD.username_coppia AND q.data_evento = OLD.data_evento
                    AND q.nome_regalo = OLD.nome_regalo AND q.stato = 'confermato') >= r.prezzo
            THEN 'completato'
            WHEN (SELECT COALESCE(SUM(q.quota), 0.00) FROM QUOTA_REGALO q
                  WHERE q.username_coppia = OLD.username_coppia AND q.data_evento = OLD.data_evento
                    AND q.nome_regalo = OLD.nome_regalo AND q.stato = 'confermato') > 0
            THEN 'in_corso'
            ELSE 'disponibile'
        END
        WHERE r.username_coppia = OLD.username_coppia
          AND r.data_evento = OLD.data_evento
          AND r.nome = OLD.nome_regalo;
    END IF;

    IF NEW.nome_regalo IS NOT NULL AND (OLD.nome_regalo IS NULL OR NEW.nome_regalo <> OLD.nome_regalo) THEN
        UPDATE REGALO r
        SET r.stato = CASE
            WHEN (SELECT COALESCE(SUM(q.quota), 0.00) FROM QUOTA_REGALO q
                  WHERE q.username_coppia = NEW.username_coppia AND q.data_evento = NEW.data_evento
                    AND q.nome_regalo = NEW.nome_regalo AND q.stato = 'confermato') >= r.prezzo
            THEN 'completato'
            WHEN (SELECT COALESCE(SUM(q.quota), 0.00) FROM QUOTA_REGALO q
                  WHERE q.username_coppia = NEW.username_coppia AND q.data_evento = NEW.data_evento
                    AND q.nome_regalo = NEW.nome_regalo AND q.stato = 'confermato') > 0
            THEN 'in_corso'
            ELSE 'disponibile'
        END
        WHERE r.username_coppia = NEW.username_coppia
          AND r.data_evento = NEW.data_evento
          AND r.nome = NEW.nome_regalo;
    END IF;
END //

CREATE TRIGGER trg_quota_regalo_after_delete
AFTER DELETE ON QUOTA_REGALO
FOR EACH ROW
BEGIN
    IF OLD.stato = 'confermato' THEN
        UPDATE LISTA_NOZZE
        SET totale_raccolto = GREATEST(0.00, totale_raccolto - OLD.quota)
        WHERE username_coppia = OLD.username_coppia AND data_evento = OLD.data_evento;
    END IF;

    IF OLD.nome_regalo IS NOT NULL THEN
        UPDATE REGALO r
        SET r.stato = CASE
            WHEN (SELECT COALESCE(SUM(q.quota), 0.00) FROM QUOTA_REGALO q
                  WHERE q.username_coppia = OLD.username_coppia AND q.data_evento = OLD.data_evento
                    AND q.nome_regalo = OLD.nome_regalo AND q.stato = 'confermato') >= r.prezzo
            THEN 'completato'
            WHEN (SELECT COALESCE(SUM(q.quota), 0.00) FROM QUOTA_REGALO q
                  WHERE q.username_coppia = OLD.username_coppia AND q.data_evento = OLD.data_evento
                    AND q.nome_regalo = OLD.nome_regalo AND q.stato = 'confermato') > 0
            THEN 'in_corso'
            ELSE 'disponibile'
        END
        WHERE r.username_coppia = OLD.username_coppia
          AND r.data_evento = OLD.data_evento
          AND r.nome = OLD.nome_regalo;
    END IF;
END //

-- [V-17] Recensione riservata ad eventi completati con data >= data evento
CREATE TRIGGER trg_recensione_before_insert
BEFORE INSERT ON RECENSIONE
FOR EACH ROW
BEGIN
    DECLARE v_stato VARCHAR(25);
    DECLARE v_data_ev DATE;

    SELECT stato, data INTO v_stato, v_data_ev
    FROM EVENTO
    WHERE username_coppia = NEW.username_coppia AND data = NEW.data_evento;

    IF v_stato <> 'completato' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-17] Recensione consentita solo per eventi in stato completato.';
    END IF;

    IF NEW.data < v_data_ev THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '[V-17] La data della recensione non puo precedere la data dell evento.';
    END IF;
END //

DELIMITER ;
