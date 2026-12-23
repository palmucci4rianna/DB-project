package db_lab.dao;

import db_lab.data.DAOUtils;
import db_lab.data.QueryResult;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;

public final class StatisticheDAO {

    public record StatQueryInfo(String id, String title, String description, String sql) {}

    public static final Map<String, StatQueryInfo> QUERIES = new LinkedHashMap<>();

    static {
        QUERIES.put("STAT-01", new StatQueryInfo(
            "STAT-01",
            "Fornitori Maggiormente Contrattualizzati per Categoria e Spesa Media",
            "Individua per ciascun settore merceologico i fornitori partner con contratti stipulati, fatturato totale generato e spesa media.",
            """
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
            """
        ));

        QUERIES.put("STAT-02", new StatQueryInfo(
            "STAT-02",
            "Monitoraggio Scostamento Budget (Variance Analysis) per Eventi Attivi",
            "Confronta il budget approvato agli eventi con gli impegni contrattuali assunti (contratti fornitori + canoni location), evidenziando margini residui o sforamenti.",
            """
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
            """
        ));

        QUERIES.put("STAT-03", new StatQueryInfo(
            "STAT-03",
            "Tasso di Conversione Commerciale per Fornitore Partner",
            "Misura l'efficacia commerciale dei fornitori nel convertire preventivi proposti in contratti stipulati.",
            """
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
            """
        ));

        QUERIES.put("STAT-04", new StatQueryInfo(
            "STAT-04",
            "Carico di Lavoro e Produttività dei Wedding Planner",
            "Analizza gli eventi seguiti e completati da ciascun membro dello staff e la valutazione media ricevuta a portfolio.",
            """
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
            """
        ));

        QUERIES.put("STAT-05", new StatQueryInfo(
            "STAT-05",
            "Benchmark di Budget, Invitati e Soddisfazione per Tipo di Cerimonia",
            "Confronta budget medio, invitati confermati medi e voto medio per ciascuna tipologia di rito.",
            """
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
            """
        ));

        QUERIES.put("STAT-06", new StatQueryInfo(
            "STAT-06",
            "Frequenza d'Uso, Capienza e Canone Medio delle Location",
            "Classifica le location convenzionate per numero di matrimoni ospitati, capienza e media ospiti confermati.",
            """
            SELECT 
                l.nome AS Location,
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
            """
        ));

        QUERIES.put("STAT-07", new StatQueryInfo(
            "STAT-07",
            "Monitoraggio Criticità e Percentuale Attività Checklist in Ritardo",
            "Calcola il tasso di ritardo operativo delle attività di checklist per tipologia di cerimonia e fase organizzativa.",
            """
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
            """
        ));

        QUERIES.put("STAT-08", new StatQueryInfo(
            "STAT-08",
            "Tracciamento Ospiti Ricorrenti (> 1 Evento) e Totale Quote Donate",
            "Individua gli invitati presenti a più matrimoni dell'agenzia con il totale complessivo delle quote regalo versate.",
            """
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
            """
        ));

        QUERIES.put("SEL-01", new StatQueryInfo(
            "SEL-01",
            "Elenco Matrimoni con Wedding Planner Assegnato",
            "Consultazione operativa dei matrimoni registrati con stato, budget, invitati previsti/confermati e Lead Planner attualmente assegnato.",
            """
            SELECT e.username_coppia, e.data, e.stato, e.budget_approvato,
                   e.n_invitati_previsti, e.n_invitati_confermati,
                   CONCAT(p.nome, ' ', p.cognome) AS LeadPlanner
            FROM EVENTO e
            LEFT JOIN ASSEGNAZIONE a ON e.username_coppia = a.username_coppia
                AND e.data = a.data_evento AND a.data_fine IS NULL
                AND a.nome_ruolo = 'Lead Planner'
            LEFT JOIN PERSONA p ON a.dipendente_cf = p.codice_fiscale
            ORDER BY e.data ASC;
            """
        ));

        QUERIES.put("SEL-02", new StatQueryInfo(
            "SEL-02",
            "Elenco Invitati con Stato RSVP, Menù, Allergie e Tavolo (marco_elena)",
            "Elenco completo degli invitati per l'evento marco_elena (2025-06-14) con stato di partecipazione, tavolo assegnato, menù e allergie.",
            """
            SELECT pa.codice_fiscale, p.cognome, p.nome, pa.stato,
                   pa.tavolo_nome, pa.preferenza_menu, pa.allergie
            FROM PARTECIPAZIONE pa
            JOIN PERSONA p ON pa.codice_fiscale = p.codice_fiscale
            WHERE pa.username_coppia = 'marco_elena' AND pa.data_evento = '2025-06-14'
            ORDER BY p.cognome, p.nome;
            """
        ));

        QUERIES.put("SEL-03", new StatQueryInfo(
            "SEL-03",
            "Tavoli della Sala e Calcolo Posti Occupati / Liberi (marco_elena)",
            "Situazione dei tavoli della sala per l'evento marco_elena (2025-06-14) con capienza, posti occupati e posti ancora disponibili.",
            """
            SELECT t.nome, t.capienza, COUNT(pa.codice_fiscale) AS PostiOccupati,
                   (t.capienza - COUNT(pa.codice_fiscale)) AS PostiLiberi
            FROM TAVOLO t
            LEFT JOIN PARTECIPAZIONE pa ON t.username_coppia = pa.username_coppia
                AND t.data_evento = pa.data_evento AND t.nome = pa.tavolo_nome
            WHERE t.username_coppia = 'marco_elena' AND t.data_evento = '2025-06-14'
            GROUP BY t.nome, t.capienza
            ORDER BY t.nome;
            """
        ));

        QUERIES.put("SEL-04", new StatQueryInfo(
            "SEL-04",
            "Catalogo Fornitori Filtrato per Categoria Merceologica",
            "Elenco dei fornitori appartenenti alla categoria 'Catering & Banqueting' con recapiti e zona operativa.",
            """
            SELECT partita_iva, ragione_sociale, nome_categoria,
                   telefono, email, zona_operativa
            FROM FORNITORE
            WHERE nome_categoria = 'Catering & Banqueting'
            ORDER BY ragione_sociale;
            """
        ));

        QUERIES.put("SEL-05", new StatQueryInfo(
            "SEL-05",
            "Attività Checklist e Scadenze per Evento",
            "Elenco ordinato per scadenza delle attività operative della checklist con fase, priorità ed eventuale data di completamento.",
            """
            SELECT username_coppia, data_evento, titolo, fase, priorita, scadenza, data_completamento
            FROM ATTIVITA_CHECKLIST
            ORDER BY scadenza ASC;
            """
        ));

        QUERIES.put("SEL-06", new StatQueryInfo(
            "SEL-06",
            "Timeline Oraria della Giornata dell'Evento",
            "Scaletta cronologica delle attività pianificate nella timeline dei matrimoni con orario previsto, durata, luogo e stato.",
            """
            SELECT username_coppia, data_evento, orario_previsto, titolo, durata_minuti, luogo, stato
            FROM ATTIVITA_TIMELINE
            ORDER BY data_evento, orario_previsto ASC;
            """
        ));
    }

    public static QueryResult executeStat(Connection conn, String statId) {
        StatQueryInfo info = QUERIES.get(statId);
        if (info == null) {
            throw new IllegalArgumentException("Query non trovata: " + statId);
        }
        return DAOUtils.executeGenericQuery(conn, info.sql());
    }
}
