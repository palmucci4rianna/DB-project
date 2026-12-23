package db_lab.dao;

import db_lab.data.DAOUtils;
import db_lab.data.QueryResult;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class OperazioniDAO {

    public record ParamDef(String name, String label, String defaultValue, boolean nullable) {}

    public record OpInfo(
        String id,
        String title,
        String description,
        String sql,
        List<ParamDef> params
    ) {}

    public record OpExecutionResult(int affectedRows, QueryResult verificationResult, long executionTimeMs) {}

    public static final Map<String, OpInfo> OPERATIONS = new LinkedHashMap<>();

    // Un coniuge può essere già in PERSONA, per esempio perché invitato a un altro matrimonio: in quel caso
    // la riga resta com'è. Rispetto a INSERT IGNORE, gli altri errori (come un CF troppo corto) restano visibili.
    private static final String INSERT_PERSONA_SE_NUOVA =
        "INSERT INTO PERSONA (codice_fiscale, nome, cognome, email, telefono) VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE nome = nome";

    static {
        OPERATIONS.put("OP-01", new OpInfo(
            "OP-01",
            "Registrazione nuova coppia con due coniugi",
            "Inserisce i due coniugi (se non sono già presenti come persone) e registra la relativa coppia in un'unica transazione.",
            """
            INSERT INTO PERSONA (codice_fiscale, nome, cognome, email, telefono) VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE nome = nome;
            INSERT INTO PERSONA (codice_fiscale, nome, cognome, email, telefono) VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE nome = nome;
            INSERT INTO COPPIA (username, cf_coniuge1, cf_coniuge2, data_registrazione, data_prevista, budget_indicativo)
            VALUES (?, ?, ?, CURRENT_DATE, ?, ?);
            """,
            List.of(
                new ParamDef("cf1", "CF Coniuge 1", "BNCGUL92B45H501Y", false),
                new ParamDef("nome1", "Nome Coniuge 1", "Giulia", false),
                new ParamDef("cognome1", "Cognome Coniuge 1", "Bianchi", false),
                new ParamDef("email1", "Email Coniuge 1", "giulia.bianchi@email.it", true),
                new ParamDef("tel1", "Telefono Coniuge 1", "3334445566", true),
                new ParamDef("cf2", "CF Coniuge 2", "RSSMRA90A01H501X", false),
                new ParamDef("nome2", "Nome Coniuge 2", "Mario", false),
                new ParamDef("cognome2", "Cognome Coniuge 2", "Rossi", false),
                new ParamDef("email2", "Email Coniuge 2", "mario.rossi@email.it", true),
                new ParamDef("tel2", "Telefono Coniuge 2", "3331112233", true),
                new ParamDef("username", "Username Coppia", "mario_giulia", false),
                new ParamDef("data_prevista", "Data Prevista (YYYY-MM-DD)", "2026-09-12", true),
                new ParamDef("budget", "Budget Indicativo (€)", "45000.00", true)
            )
        ));

        OPERATIONS.put("OP-02", new OpInfo(
            "OP-02",
            "Creazione evento, assegnazione staff con ruolo e prenotazione location",
            "Crea un nuovo evento per una coppia esistente, assegna il wedding planner responsabile e prenota la location.",
            """
            INSERT INTO EVENTO (username_coppia, data, tipologia, budget_approvato, n_invitati_previsti, n_invitati_confermati, stato, tipo_cerimonia)
            VALUES (?, ?, ?, ?, ?, 0, 'in_pianificazione', ?);
            INSERT INTO ASSEGNAZIONE (username_coppia, data_evento, dipendente_cf, data_inizio, nome_ruolo)
            VALUES (?, ?, ?, CURRENT_DATE, ?);
            INSERT INTO SI_SVOLGE (username_coppia, data_evento, nome_location, indirizzo_location, ora_inizio, ora_fine, uso)
            VALUES (?, ?, ?, ?, ?, ?, ?);
            """,
            List.of(
                new ParamDef("username_coppia", "Username Coppia", "davide_giulia", false),
                new ParamDef("data", "Data Evento (YYYY-MM-DD)", "2026-10-10", false),
                new ParamDef("tipologia", "Tipologia", "Ricevimento Completo", false),
                new ParamDef("budget", "Budget Approvato (€)", "42000.00", false),
                new ParamDef("n_previsti", "Invitati Previsti", "120", false),
                new ParamDef("tipo_cerimonia", "Tipo Cerimonia", "Civile", false),
                new ParamDef("dipendente_cf", "CF Dipendente", "PLMMRC85A01H501Z", false),
                new ParamDef("nome_ruolo", "Ruolo Staff", "Lead Planner", false),
                new ParamDef("nome_location", "Location", "Villa Aurelia", false),
                new ParamDef("indirizzo_location", "Indirizzo Location", "Via dei Colli 14, Bologna (BO)", false),
                new ParamDef("ora_inizio", "Ora Inizio (HH:MM:SS)", "11:00:00", false),
                new ParamDef("ora_fine", "Ora Fine (HH:MM:SS)", "23:30:00", false),
                new ParamDef("uso", "Uso Location", "Cerimonia e Ricevimento", false)
            )
        ));

        OPERATIONS.put("OP-03", new OpInfo(
            "OP-03",
            "Istanziazione automatica checklist da template",
            "Genera le attività della checklist dell'evento a partire dalle voci del template corrispondente al tipo di cerimonia.",
            """
            INSERT INTO ATTIVITA_CHECKLIST (username_coppia, data_evento, titolo, descrizione, fase, priorita, scadenza, dipendente_cf, voce_template_nome, voce_template_titolo)
            SELECT ?, ?, v.titolo, v.descrizione, v.fase, v.priorita, DATE_SUB(?, INTERVAL v.giorni_prima DAY), ?, v.nome_template, v.titolo
            FROM VOCE_CHECKLIST v
            JOIN TEMPLATE_CHECKLIST t ON v.nome_template = t.nome
            WHERE t.tipo_cerimonia = ?;
            """,
            List.of(
                new ParamDef("username_coppia", "Username Coppia", "alessandro_federica", false),
                new ParamDef("data_evento", "Data Evento (YYYY-MM-DD)", "2026-07-11", false),
                new ParamDef("dipendente_cf", "CF Dipendente", "BNCELN88B42H501K", false),
                new ParamDef("tipo_cerimonia", "Tipo Cerimonia Template", "Religiosa", false)
            )
        ));

        OPERATIONS.put("OP-04", new OpInfo(
            "OP-04",
            "Inserimento fornitore e collaborazione attiva",
            "Registra un nuovo fornitore partner e avvia la relativa collaborazione attiva con l'agenzia.",
            """
            INSERT INTO FORNITORE (partita_iva, ragione_sociale, email, telefono, zona_operativa, nome_categoria)
            VALUES (?, ?, ?, ?, ?, ?);
            INSERT INTO COLLABORAZIONE (fornitore_piva, data_inizio, stato, valutazione, note)
            VALUES (?, CURRENT_DATE, 'attiva', ?, ?);
            """,
            List.of(
                new ParamDef("piva", "Partita IVA", "IT09876540379", false),
                new ParamDef("ragione_sociale", "Ragione Sociale", "Note di Luce Quartet", false),
                new ParamDef("email", "Email", "info@notediluce.it", false),
                new ParamDef("telefono", "Telefono", "0519988776", false),
                new ParamDef("zona", "Zona Operativa", "Bologna e Provincia", false),
                new ParamDef("categoria", "Categoria", "Musica & Spettacolo", false),
                new ParamDef("valutazione", "Valutazione (1-5)", "5", true),
                new ParamDef("note", "Note Collaborazione", "Disponibile per cerimonie serali", true)
            )
        ));

        OPERATIONS.put("OP-05", new OpInfo(
            "OP-05",
            "Richiesta preventivo a fornitore",
            "Registra una nuova richiesta di preventivo in stato 'in_attesa' per un evento.",
            """
            INSERT INTO PREVENTIVO (fornitore_piva, numero, data_emissione, importo, descrizione_servizi, stato, username_coppia, data_evento, dipendente_cf)
            VALUES (?, ?, CURRENT_DATE, ?, ?, 'in_attesa', ?, ?, ?);
            """,
            List.of(
                new ParamDef("piva", "Partita IVA Fornitore", "IT06789010376", false),
                new ParamDef("numero", "Numero Preventivo", "PRV-2026-010", false),
                new ParamDef("importo", "Importo (€)", "3200.00", false),
                new ParamDef("descrizione", "Descrizione Servizi", "Abito su misura + prove sartoriali", false),
                new ParamDef("username_coppia", "Username Coppia", "davide_giulia", false),
                new ParamDef("data_evento", "Data Evento (YYYY-MM-DD)", "2026-05-16", false),
                new ParamDef("dipendente_cf", "CF Dipendente", "BNCELN88B42H501K", false)
            )
        ));

        OPERATIONS.put("OP-06", new OpInfo(
            "OP-06",
            "Accettazione preventivo e stipula contratto fornitore",
            "Aggiorna il preventivo a 'accettato' e crea il contratto definitivo con acconto, saldo e commissione.",
            """
            UPDATE PREVENTIVO SET stato = 'accettato' WHERE fornitore_piva = ? AND numero = ?;
            INSERT INTO CONTRATTO (fornitore_piva, numero_preventivo, data_firma, importo_definitivo, acconto, saldo, stato_pagamento, commissione_agenzia)
            VALUES (?, ?, ?, ?, ?, ?, 'acconto', ?);
            """,
            List.of(
                new ParamDef("piva", "Partita IVA Fornitore", "IT03456780373", false),
                new ParamDef("numero", "Numero Preventivo", "PRV-2025-007", false),
                new ParamDef("data_firma", "Data Firma (YYYY-MM-DD)", "2026-03-15", false),
                new ParamDef("importo_def", "Importo Definitivo (€)", "4100.00", false),
                new ParamDef("acconto", "Acconto (€)", "1200.00", false),
                new ParamDef("saldo", "Saldo (€)", "2900.00", false),
                new ParamDef("commissione", "Commissione Agenzia (€)", "410.00", true)
            )
        ));

        OPERATIONS.put("OP-07", new OpInfo(
            "OP-07",
            "Censimento invitato e partecipazione",
            "Registra l'anagrafica persona/invitato (se non presente) e aggiunge la sua partecipazione all'evento.",
            """
            INSERT IGNORE INTO PERSONA (codice_fiscale, nome, cognome, email, telefono) VALUES (?, ?, ?, ?, ?);
            INSERT IGNORE INTO INVITATO (codice_fiscale, fascia_eta) VALUES (?, ?);
            INSERT INTO PARTECIPAZIONE (codice_fiscale, username_coppia, data_evento, stato, relazione_sposi, allergie, preferenza_menu, trasporto)
            VALUES (?, ?, ?, 'IN_ATTESA', ?, ?, ?, ?);
            """,
            List.of(
                new ParamDef("cf", "CF Invitato", "INVNCL91C12F205K", false),
                new ParamDef("nome", "Nome", "Nicola", false),
                new ParamDef("cognome", "Cognome", "Conti", false),
                new ParamDef("email", "Email", "nicola.conti@email.it", true),
                new ParamDef("telefono", "Telefono", "3471234567", true),
                new ParamDef("fascia_eta", "Fascia Età", "ADULTO", false),
                new ParamDef("username_coppia", "Username Coppia", "davide_giulia", false),
                new ParamDef("data_evento", "Data Evento (YYYY-MM-DD)", "2026-05-16", false),
                new ParamDef("relazione", "Relazione Sposi", "Amico dello sposo", false),
                new ParamDef("allergie", "Allergie", "", true),
                new ParamDef("menu", "Preferenza Menu", "STANDARD", false),
                new ParamDef("trasporto", "Trasporto", "AUTONOMO", false)
            )
        ));

        OPERATIONS.put("OP-08", new OpInfo(
            "OP-08",
            "Conferma RSVP e assegnazione posto al tavolo",
            "Conferma la partecipazione di un invitato e lo assegna al tavolo indicato (aggiornando n_invitati_confermati via trigger).",
            """
            UPDATE PARTECIPAZIONE
            SET stato = 'CONFERMATO', tavolo_nome = ?
            WHERE codice_fiscale = ? AND username_coppia = ? AND data_evento = ?;
            """,
            List.of(
                new ParamDef("tavolo", "Nome Tavolo", "Tavolo Principale", false),
                new ParamDef("cf", "CF Invitato", "INVMRC98F60L219M", false),
                new ParamDef("username_coppia", "Username Coppia", "davide_giulia", false),
                new ParamDef("data_evento", "Data Evento (YYYY-MM-DD)", "2026-05-16", false)
            )
        ));

        OPERATIONS.put("OP-09", new OpInfo(
            "OP-09",
            "Inserimento voce regalo nella lista nozze",
            "Aggiunge un nuovo regalo in stato 'disponibile' nella lista nozze di un evento.",
            """
            INSERT INTO REGALO (username_coppia, data_evento, nome, descrizione, prezzo, tipologia, link, negozio, stato)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'disponibile');
            """,
            List.of(
                new ParamDef("username_coppia", "Username Coppia", "davide_giulia", false),
                new ParamDef("data_evento", "Data Evento (YYYY-MM-DD)", "2026-05-16", false),
                new ParamDef("nome", "Nome Regalo", "Robot da Cucina", false),
                new ParamDef("descrizione", "Descrizione", "Robot multifunzione acciaio", true),
                new ParamDef("prezzo", "Prezzo (€)", "850.00", false),
                new ParamDef("tipologia", "Tipologia (INTERO/QUOTE_LIBERE/QUOTE_FISSE)", "QUOTE_LIBERE", false),
                new ParamDef("link", "Link", "", true),
                new ParamDef("negozio", "Negozio", "Casa & Design Bologna", true)
            )
        ));

        OPERATIONS.put("OP-10", new OpInfo(
            "OP-10",
            "Registrazione quota regalo (su regalo o quota libera NULL)",
            "Registra una quota versata da un invitato, aggiornando automaticamente totale_raccolto e stato del regalo tramite trigger.",
            """
            INSERT INTO QUOTA_REGALO (codice_fiscale, username_coppia, data_evento, data_prenotazione, quota, messaggio_auguri, stato, nome_regalo)
            VALUES (?, ?, ?, NOW(), ?, ?, 'confermato', ?);
            """,
            List.of(
                new ParamDef("cf", "CF Invitato", "INVMRT80A01F205X", false),
                new ParamDef("username_coppia", "Username Coppia", "luca_chiara", false),
                new ParamDef("data_evento", "Data Evento (YYYY-MM-DD)", "2025-09-20", false),
                new ParamDef("quota", "Quota (€)", "250.00", false),
                new ParamDef("messaggio", "Messaggio Auguri", "Tantissimi auguri di cuore!", true),
                new ParamDef("nome_regalo", "Nome Regalo (vuoto = quota libera)", "", true)
            )
        ));

        OPERATIONS.put("OP-11", new OpInfo(
            "OP-11",
            "Chiusura attività checklist",
            "Imposta la data di completamento odierna su un'attività aperta della checklist.",
            """
            UPDATE ATTIVITA_CHECKLIST
            SET data_completamento = CURRENT_DATE
            WHERE username_coppia = ? AND data_evento = ? AND titolo = ?;
            """,
            List.of(
                new ParamDef("username_coppia", "Username Coppia", "luca_chiara", false),
                new ParamDef("data_evento", "Data Evento (YYYY-MM-DD)", "2025-09-20", false),
                new ParamDef("titolo", "Titolo Attività", "Scelta Testo Cerimonia e Promesse", false)
            )
        ));

        OPERATIONS.put("OP-12", new OpInfo(
            "OP-12",
            "Inserimento attività nella timeline con responsabile esclusivo (exact-1)",
            "Inserisce una voce nella timeline del giorno dell'evento assegnando in modo esclusivo un dipendente oppure un fornitore.",
            """
            INSERT INTO ATTIVITA_TIMELINE (username_coppia, data_evento, orario_previsto, titolo, durata_minuti, luogo, stato, dipendente_cf, fornitore_piva)
            VALUES (?, ?, ?, ?, ?, ?, 'pianificata', ?, ?);
            """,
            List.of(
                new ParamDef("username_coppia", "Username Coppia", "luca_chiara", false),
                new ParamDef("data_evento", "Data Evento (YYYY-MM-DD)", "2025-09-20", false),
                new ParamDef("orario", "Orario Previsto (HH:MM:SS)", "18:30:00", false),
                new ParamDef("titolo", "Titolo Attività", "Taglio Torta Nuziale", false),
                new ParamDef("durata", "Durata (minuti)", "30", false),
                new ParamDef("luogo", "Luogo", "Giardino Castello", true),
                new ParamDef("dipendente_cf", "CF Dipendente (oppure vuoto)", "PLMMRC85A01H501Z", true),
                new ParamDef("fornitore_piva", "P.IVA Fornitore (oppure vuoto)", "", true)
            )
        ));

        OPERATIONS.put("OP-13", new OpInfo(
            "OP-13",
            "Registrazione recensione e foto portfolio post-evento",
            "Registra la recensione della coppia e una foto nel portfolio dell'evento completato.",
            """
            INSERT INTO RECENSIONE (username_coppia, data_evento, voto, testo, data, tag_stile, stagione)
            VALUES (?, ?, ?, ?, CURRENT_DATE, ?, ?);
            INSERT INTO FOTO (username_coppia, data_evento, percorso_file, didascalia, autore, data_scatto)
            VALUES (?, ?, ?, ?, ?, ?);
            """,
            List.of(
                new ParamDef("username_coppia", "Username Coppia", "luca_chiara", false),
                new ParamDef("data_evento", "Data Evento (YYYY-MM-DD)", "2025-09-20", false),
                new ParamDef("voto", "Voto (1-5)", "5", false),
                new ParamDef("testo", "Testo Recensione", "Giornata indimenticabile, organizzazione impeccabile!", true),
                new ParamDef("tag_stile", "Tag Stile", "Romantico", false),
                new ParamDef("stagione", "Stagione", "Autunno", false),
                new ParamDef("percorso_file", "Percorso File Foto", "/portfolio/luca_chiara_01.jpg", false),
                new ParamDef("didascalia", "Didascalia", "Brindisi al tramonto", true),
                new ParamDef("autore", "Autore", "Luce & Ombra Studio Foto", true),
                new ParamDef("data_scatto", "Data Scatto (YYYY-MM-DD)", "2025-09-20", true)
            )
        ));
    }

    public static OpExecutionResult executeOperation(Connection conn, String opId, Map<String, String> v) {
        long startTime = System.currentTimeMillis();
        boolean prevAutoCommit = true;
        try {
            prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int affected = 0;
            QueryResult verify;

            switch (opId) {
                case "OP-01" -> {
                    String cf1 = req(v, "cf1");
                    String cf2 = req(v, "cf2");
                    if (cf1.equalsIgnoreCase(cf2)) {
                        throw new IllegalArgumentException("I due coniugi devono avere codici fiscali distinti.");
                    }
                    String c1 = cf1.compareTo(cf2) < 0 ? cf1 : cf2;
                    String c2 = cf1.compareTo(cf2) < 0 ? cf2 : cf1;
                    affected += execUpdate(conn,
                        INSERT_PERSONA_SE_NUOVA,
                        cf1, req(v, "nome1"), req(v, "cognome1"), opt(v, "email1"), opt(v, "tel1"));
                    affected += execUpdate(conn,
                        INSERT_PERSONA_SE_NUOVA,
                        cf2, req(v, "nome2"), req(v, "cognome2"), opt(v, "email2"), opt(v, "tel2"));
                    affected += execUpdate(conn,
                        "INSERT INTO COPPIA (username, cf_coniuge1, cf_coniuge2, data_registrazione, data_prevista, budget_indicativo) VALUES (?, ?, ?, CURRENT_DATE, ?, ?)",
                        req(v, "username"), c1, c2, optDate(v, "data_prevista"), optDec(v, "budget"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT c.username, c.cf_coniuge1, CONCAT(p1.nome, ' ', p1.cognome) AS coniuge1, c.cf_coniuge2, CONCAT(p2.nome, ' ', p2.cognome) AS coniuge2, c.data_registrazione, c.data_prevista, c.budget_indicativo FROM COPPIA c JOIN PERSONA p1 ON c.cf_coniuge1 = p1.codice_fiscale JOIN PERSONA p2 ON c.cf_coniuge2 = p2.codice_fiscale WHERE c.username = ?",
                        req(v, "username"));
                }
                case "OP-02" -> {
                    String coppia = req(v, "username_coppia");
                    Date data = reqDate(v, "data");
                    affected += execUpdate(conn,
                        "INSERT INTO EVENTO (username_coppia, data, tipologia, budget_approvato, n_invitati_previsti, n_invitati_confermati, stato, tipo_cerimonia) VALUES (?, ?, ?, ?, ?, 0, 'in_pianificazione', ?)",
                        coppia, data, req(v, "tipologia"), reqDec(v, "budget"), reqInt(v, "n_previsti"), req(v, "tipo_cerimonia"));
                    affected += execUpdate(conn,
                        "INSERT INTO ASSEGNAZIONE (username_coppia, data_evento, dipendente_cf, data_inizio, nome_ruolo) VALUES (?, ?, ?, CURRENT_DATE, ?)",
                        coppia, data, req(v, "dipendente_cf"), req(v, "nome_ruolo"));
                    affected += execUpdate(conn,
                        "INSERT INTO SI_SVOLGE (username_coppia, data_evento, nome_location, indirizzo_location, ora_inizio, ora_fine, uso) VALUES (?, ?, ?, ?, ?, ?, ?)",
                        coppia, data, req(v, "nome_location"), req(v, "indirizzo_location"), reqTime(v, "ora_inizio"), reqTime(v, "ora_fine"), req(v, "uso"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT e.username_coppia, e.data, e.tipologia, e.budget_approvato, a.dipendente_cf, a.nome_ruolo, s.nome_location FROM EVENTO e JOIN ASSEGNAZIONE a ON e.username_coppia = a.username_coppia AND e.data = a.data_evento JOIN SI_SVOLGE s ON e.username_coppia = s.username_coppia AND e.data = s.data_evento WHERE e.username_coppia = ? AND e.data = ?",
                        coppia, data);
                }
                case "OP-03" -> {
                    String coppia = req(v, "username_coppia");
                    Date data = reqDate(v, "data_evento");
                    affected += execUpdate(conn,
                        "INSERT INTO ATTIVITA_CHECKLIST (username_coppia, data_evento, titolo, descrizione, fase, priorita, scadenza, dipendente_cf, voce_template_nome, voce_template_titolo) " +
                        "SELECT ?, ?, v.titolo, v.descrizione, v.fase, v.priorita, DATE_SUB(?, INTERVAL v.giorni_prima DAY), ?, v.nome_template, v.titolo " +
                        "FROM VOCE_CHECKLIST v JOIN TEMPLATE_CHECKLIST t ON v.nome_template = t.nome WHERE t.tipo_cerimonia = ?",
                        coppia, data, data, req(v, "dipendente_cf"), req(v, "tipo_cerimonia"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT username_coppia, data_evento, titolo, fase, priorita, scadenza, voce_template_nome FROM ATTIVITA_CHECKLIST WHERE username_coppia = ? AND data_evento = ? ORDER BY scadenza",
                        coppia, data);
                }
                case "OP-04" -> {
                    String piva = req(v, "piva");
                    affected += execUpdate(conn,
                        "INSERT INTO FORNITORE (partita_iva, ragione_sociale, email, telefono, zona_operativa, nome_categoria) VALUES (?, ?, ?, ?, ?, ?)",
                        piva, req(v, "ragione_sociale"), req(v, "email"), req(v, "telefono"), req(v, "zona"), req(v, "categoria"));
                    affected += execUpdate(conn,
                        "INSERT INTO COLLABORAZIONE (fornitore_piva, data_inizio, stato, valutazione, note) VALUES (?, CURRENT_DATE, 'attiva', ?, ?)",
                        piva, optInt(v, "valutazione"), opt(v, "note"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT f.partita_iva, f.ragione_sociale, f.nome_categoria, c.data_inizio, c.stato, c.valutazione FROM FORNITORE f JOIN COLLABORAZIONE c ON f.partita_iva = c.fornitore_piva WHERE f.partita_iva = ?",
                        piva);
                }
                case "OP-05" -> {
                    String piva = req(v, "piva");
                    String numero = req(v, "numero");
                    affected += execUpdate(conn,
                        "INSERT INTO PREVENTIVO (fornitore_piva, numero, data_emissione, importo, descrizione_servizi, stato, username_coppia, data_evento, dipendente_cf) VALUES (?, ?, CURRENT_DATE, ?, ?, 'in_attesa', ?, ?, ?)",
                        piva, numero, reqDec(v, "importo"), req(v, "descrizione"), req(v, "username_coppia"), reqDate(v, "data_evento"), req(v, "dipendente_cf"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT fornitore_piva, numero, data_emissione, importo, stato, username_coppia, data_evento FROM PREVENTIVO WHERE fornitore_piva = ? AND numero = ?",
                        piva, numero);
                }
                case "OP-06" -> {
                    String piva = req(v, "piva");
                    String numero = req(v, "numero");
                    affected += execUpdate(conn,
                        "UPDATE PREVENTIVO SET stato = 'accettato' WHERE fornitore_piva = ? AND numero = ?",
                        piva, numero);
                    affected += execUpdate(conn,
                        "INSERT INTO CONTRATTO (fornitore_piva, numero_preventivo, data_firma, importo_definitivo, acconto, saldo, stato_pagamento, commissione_agenzia) VALUES (?, ?, ?, ?, ?, ?, 'acconto', ?)",
                        piva, numero, reqDate(v, "data_firma"), reqDec(v, "importo_def"), reqDec(v, "acconto"), reqDec(v, "saldo"), optDec(v, "commissione"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT p.fornitore_piva, p.numero, p.stato AS stato_preventivo, c.data_firma, c.importo_definitivo, c.acconto, c.saldo, c.stato_pagamento FROM PREVENTIVO p JOIN CONTRATTO c ON p.fornitore_piva = c.fornitore_piva AND p.numero = c.numero_preventivo WHERE p.fornitore_piva = ? AND p.numero = ?",
                        piva, numero);
                }
                case "OP-07" -> {
                    String cf = req(v, "cf");
                    String coppia = req(v, "username_coppia");
                    Date data = reqDate(v, "data_evento");
                    affected += execUpdate(conn,
                        "INSERT IGNORE INTO PERSONA (codice_fiscale, nome, cognome, email, telefono) VALUES (?, ?, ?, ?, ?)",
                        cf, req(v, "nome"), req(v, "cognome"), opt(v, "email"), opt(v, "telefono"));
                    affected += execUpdate(conn,
                        "INSERT IGNORE INTO INVITATO (codice_fiscale, fascia_eta) VALUES (?, ?)",
                        cf, req(v, "fascia_eta"));
                    affected += execUpdate(conn,
                        "INSERT INTO PARTECIPAZIONE (codice_fiscale, username_coppia, data_evento, stato, relazione_sposi, allergie, preferenza_menu, trasporto) VALUES (?, ?, ?, 'IN_ATTESA', ?, ?, ?, ?)",
                        cf, coppia, data, req(v, "relazione"), opt(v, "allergie"), req(v, "menu"), req(v, "trasporto"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT pa.codice_fiscale, p.nome, p.cognome, pa.username_coppia, pa.data_evento, pa.stato, pa.relazione_sposi, pa.preferenza_menu FROM PARTECIPAZIONE pa JOIN PERSONA p ON pa.codice_fiscale = p.codice_fiscale WHERE pa.codice_fiscale = ? AND pa.username_coppia = ? AND pa.data_evento = ?",
                        cf, coppia, data);
                }
                case "OP-08" -> {
                    String cf = req(v, "cf");
                    String coppia = req(v, "username_coppia");
                    Date data = reqDate(v, "data_evento");
                    affected += execUpdate(conn,
                        "UPDATE PARTECIPAZIONE SET stato = 'CONFERMATO', tavolo_nome = ? WHERE codice_fiscale = ? AND username_coppia = ? AND data_evento = ?",
                        req(v, "tavolo"), cf, coppia, data);
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT pa.codice_fiscale, pa.username_coppia, pa.data_evento, pa.stato, pa.tavolo_nome, e.n_invitati_confermati FROM PARTECIPAZIONE pa JOIN EVENTO e ON pa.username_coppia = e.username_coppia AND pa.data_evento = e.data WHERE pa.codice_fiscale = ? AND pa.username_coppia = ? AND pa.data_evento = ?",
                        cf, coppia, data);
                }
                case "OP-09" -> {
                    String coppia = req(v, "username_coppia");
                    Date data = reqDate(v, "data_evento");
                    String nome = req(v, "nome");
                    affected += execUpdate(conn,
                        "INSERT INTO REGALO (username_coppia, data_evento, nome, descrizione, prezzo, tipologia, link, negozio, stato) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'disponibile')",
                        coppia, data, nome, opt(v, "descrizione"), reqDec(v, "prezzo"), req(v, "tipologia"), opt(v, "link"), opt(v, "negozio"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT username_coppia, data_evento, nome, prezzo, tipologia, negozio, stato FROM REGALO WHERE username_coppia = ? AND data_evento = ? ORDER BY nome",
                        coppia, data);
                }
                case "OP-10" -> {
                    String cf = req(v, "cf");
                    String coppia = req(v, "username_coppia");
                    Date data = reqDate(v, "data_evento");
                    affected += execUpdate(conn,
                        "INSERT INTO QUOTA_REGALO (codice_fiscale, username_coppia, data_evento, data_prenotazione, quota, messaggio_auguri, stato, nome_regalo) VALUES (?, ?, ?, NOW(), ?, ?, 'confermato', ?)",
                        cf, coppia, data, reqDec(v, "quota"), opt(v, "messaggio"), opt(v, "nome_regalo"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT q.codice_fiscale, q.username_coppia, q.data_evento, q.data_prenotazione, q.quota, q.stato, q.nome_regalo, l.totale_raccolto FROM QUOTA_REGALO q JOIN LISTA_NOZZE l ON q.username_coppia = l.username_coppia AND q.data_evento = l.data_evento WHERE q.username_coppia = ? AND q.data_evento = ? ORDER BY q.data_prenotazione DESC",
                        coppia, data);
                }
                case "OP-11" -> {
                    String coppia = req(v, "username_coppia");
                    Date data = reqDate(v, "data_evento");
                    String titolo = req(v, "titolo");
                    affected += execUpdate(conn,
                        "UPDATE ATTIVITA_CHECKLIST SET data_completamento = CURRENT_DATE WHERE username_coppia = ? AND data_evento = ? AND titolo = ?",
                        coppia, data, titolo);
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT username_coppia, data_evento, titolo, scadenza, data_completamento FROM ATTIVITA_CHECKLIST WHERE username_coppia = ? AND data_evento = ? AND titolo = ?",
                        coppia, data, titolo);
                }
                case "OP-12" -> {
                    String coppia = req(v, "username_coppia");
                    Date data = reqDate(v, "data_evento");
                    affected += execUpdate(conn,
                        "INSERT INTO ATTIVITA_TIMELINE (username_coppia, data_evento, orario_previsto, titolo, durata_minuti, luogo, stato, dipendente_cf, fornitore_piva) VALUES (?, ?, ?, ?, ?, ?, 'pianificata', ?, ?)",
                        coppia, data, reqTime(v, "orario"), req(v, "titolo"), reqInt(v, "durata"), opt(v, "luogo"), opt(v, "dipendente_cf"), opt(v, "fornitore_piva"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT username_coppia, data_evento, orario_previsto, titolo, durata_minuti, luogo, stato, dipendente_cf, fornitore_piva FROM ATTIVITA_TIMELINE WHERE username_coppia = ? AND data_evento = ? ORDER BY orario_previsto",
                        coppia, data);
                }
                case "OP-13" -> {
                    String coppia = req(v, "username_coppia");
                    Date data = reqDate(v, "data_evento");
                    affected += execUpdate(conn,
                        "UPDATE EVENTO SET stato = 'completato' WHERE username_coppia = ? AND data = ? AND stato <> 'completato'",
                        coppia, data);
                    affected += execUpdate(conn,
                        "INSERT INTO RECENSIONE (username_coppia, data_evento, voto, testo, data, tag_stile, stagione) VALUES (?, ?, ?, ?, CURRENT_DATE, ?, ?)",
                        coppia, data, reqInt(v, "voto"), opt(v, "testo"), req(v, "tag_stile"), req(v, "stagione"));
                    affected += execUpdate(conn,
                        "INSERT INTO FOTO (username_coppia, data_evento, percorso_file, didascalia, autore, data_scatto) VALUES (?, ?, ?, ?, ?, ?)",
                        coppia, data, req(v, "percorso_file"), opt(v, "didascalia"), opt(v, "autore"), optDate(v, "data_scatto"));
                    conn.commit();
                    verify = DAOUtils.executeGenericQuery(conn,
                        "SELECT r.username_coppia, r.data_evento, r.voto, r.tag_stile, r.stagione, f.percorso_file, f.didascalia FROM RECENSIONE r JOIN FOTO f ON r.username_coppia = f.username_coppia AND r.data_evento = f.data_evento WHERE r.username_coppia = ? AND r.data_evento = ?",
                        coppia, data);
                }
                default -> throw new IllegalArgumentException("Operazione sconosciuta: " + opId);
            }

            long elapsed = System.currentTimeMillis() - startTime;
            return new OpExecutionResult(affected, verify, elapsed);
        } catch (Exception ex) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            throw new RuntimeException(ex.getMessage(), ex);
        } finally {
            try {
                conn.setAutoCommit(prevAutoCommit);
            } catch (SQLException ignored) {
            }
        }
    }

    private static int execUpdate(Connection conn, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                if (values[i] == null) {
                    ps.setNull(i + 1, Types.VARCHAR);
                } else {
                    ps.setObject(i + 1, values[i]);
                }
            }
            return ps.executeUpdate();
        }
    }

    private static String req(Map<String, String> v, String key) {
        String val = v.get(key);
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException("Il campo '" + key + "' è obbligatorio.");
        }
        return val.trim();
    }

    private static String opt(Map<String, String> v, String key) {
        String val = v.get(key);
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }

    private static int reqInt(Map<String, String> v, String key) {
        return Integer.parseInt(req(v, key));
    }

    private static Integer optInt(Map<String, String> v, String key) {
        String s = opt(v, key);
        return s == null ? null : Integer.parseInt(s);
    }

    private static BigDecimal reqDec(Map<String, String> v, String key) {
        return new BigDecimal(req(v, key).replace(',', '.'));
    }

    private static BigDecimal optDec(Map<String, String> v, String key) {
        String s = opt(v, key);
        return s == null ? null : new BigDecimal(s.replace(',', '.'));
    }

    private static Date reqDate(Map<String, String> v, String key) {
        return Date.valueOf(req(v, key));
    }

    private static Date optDate(Map<String, String> v, String key) {
        String s = opt(v, key);
        return s == null ? null : Date.valueOf(s);
    }

    private static Time reqTime(Map<String, String> v, String key) {
        String s = req(v, key);
        if (s.length() == 5) {
            s = s + ":00";
        }
        return Time.valueOf(s);
    }
}
