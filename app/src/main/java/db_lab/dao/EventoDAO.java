package db_lab.dao;

import db_lab.data.DAOUtils;
import db_lab.data.QueryResult;
import java.sql.Connection;

public final class EventoDAO {

    private EventoDAO() {}

    public static QueryResult listAllEventi(Connection conn) {
        String sql = """
            SELECT 
                e.username_coppia AS Coppia,
                e.data AS DataEvento,
                e.stato AS Stato,
                e.budget_approvato AS BudgetApprovato,
                e.n_invitati_previsti AS InvitatiPrevisti,
                e.n_invitati_confermati AS InvitatiConfermati,
                e.tipo_cerimonia AS TipoCerimonia,
                e.tipologia AS Tipologia,
                CONCAT(p.nome, ' ', p.cognome) AS LeadPlanner,
                COALESCE(contratti.TotaleContratti, 0.00) AS TotaleImpegniFornitori
            FROM EVENTO e
            LEFT JOIN ASSEGNAZIONE a 
                ON e.username_coppia = a.username_coppia 
               AND e.data = a.data_evento
               AND a.data_fine IS NULL
               AND a.nome_ruolo = 'Lead Planner'
            LEFT JOIN PERSONA p 
                ON a.dipendente_cf = p.codice_fiscale
            LEFT JOIN (
                SELECT 
                    prev.username_coppia,
                    prev.data_evento,
                    SUM(c.importo_definitivo) AS TotaleContratti
                FROM PREVENTIVO prev
                JOIN CONTRATTO c 
                    ON prev.numero = c.numero_preventivo 
                   AND prev.fornitore_piva = c.fornitore_piva
                GROUP BY prev.username_coppia, prev.data_evento
            ) contratti 
                ON e.username_coppia = contratti.username_coppia 
               AND e.data = contratti.data_evento
            ORDER BY e.data ASC;
            """;
        return DAOUtils.executeGenericQuery(conn, sql);
    }
}
