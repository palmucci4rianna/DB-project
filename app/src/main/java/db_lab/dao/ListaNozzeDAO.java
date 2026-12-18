package db_lab.dao;

import db_lab.data.DAOException;
import db_lab.data.DAOUtils;
import db_lab.data.QueryResult;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class ListaNozzeDAO {

    private ListaNozzeDAO() {}

    public record ListaHeader(double totaleDesiderato, double totaleRaccolto, String note) {}

    public static ListaHeader getListaHeader(Connection conn, String coppia, String dataEvento) {
        String sql = """
            SELECT totale_desiderato, totale_raccolto, COALESCE(note, '') AS note
            FROM LISTA_NOZZE
            WHERE username_coppia = ? AND data_evento = ?;
            """;
        try (var stmt = DAOUtils.prepare(conn, sql, coppia, dataEvento);
             var rs = stmt.executeQuery()) {
            if (rs.next()) {
                return new ListaHeader(
                    rs.getDouble("totale_desiderato"),
                    rs.getDouble("totale_raccolto"),
                    rs.getString("note")
                );
            }
        } catch (SQLException e) {
            throw new DAOException(e);
        }
        return new ListaHeader(0.0, 0.0, "");
    }

    public static QueryResult listRegali(Connection conn, String coppia, String dataEvento) {
        String sql = """
            SELECT 
                r.nome AS Regalo,
                r.prezzo AS PrezzoRichiesto,
                r.tipologia AS Frazionamento,
                r.stato AS Stato,
                COALESCE(SUM(qr.quota), 0.00) AS TotaleRaccoltoPerArticolo,
                ROUND(
                    CASE 
                        WHEN r.prezzo > 0 THEN (COALESCE(SUM(qr.quota), 0.00) / r.prezzo) * 100 
                        ELSE 0.00 
                    END, 
                    1
                ) AS PercentualeRaggiunta
            FROM REGALO r
            LEFT JOIN QUOTA_REGALO qr 
                ON r.username_coppia = qr.username_coppia 
               AND r.data_evento = qr.data_evento 
               AND r.nome = qr.nome_regalo
               AND qr.stato = 'confermato'
            WHERE r.username_coppia = ? AND r.data_evento = ?
            GROUP BY r.nome, r.prezzo, r.tipologia, r.stato
            ORDER BY r.prezzo DESC;
            """;
        return DAOUtils.executeGenericQuery(conn, sql, coppia, dataEvento);
    }

    public static QueryResult listQuote(Connection conn, String coppia, String dataEvento) {
        String sql = """
            SELECT 
                qr.data_prenotazione AS DataEOra,
                CONCAT(p.cognome, ' ', p.nome) AS Donatore,
                qr.quota AS Importo,
                COALESCE(qr.nome_regalo, 'Quota Libera') AS Destinazione,
                COALESCE(qr.messaggio_auguri, '') AS MessaggioAuguri,
                qr.stato AS StatoTransazione
            FROM QUOTA_REGALO qr
            JOIN PERSONA p 
                ON qr.codice_fiscale = p.codice_fiscale
            WHERE qr.username_coppia = ? AND qr.data_evento = ?
            ORDER BY qr.data_prenotazione DESC;
            """;
        return DAOUtils.executeGenericQuery(conn, sql, coppia, dataEvento);
    }

    public record DonorOption(String cf, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    public static List<DonorOption> listInvitatiDonatori(Connection conn, String coppia, String dataEvento) {
        String sql = """
            SELECT part.codice_fiscale, CONCAT(pers.cognome, ' ', pers.nome, ' (', part.codice_fiscale, ')') AS label
            FROM PARTECIPAZIONE part
            JOIN PERSONA pers ON part.codice_fiscale = pers.codice_fiscale
            WHERE part.username_coppia = ? AND part.data_evento = ?
            ORDER BY pers.cognome ASC;
            """;
        List<DonorOption> list = new ArrayList<>();
        try (var stmt = DAOUtils.prepare(conn, sql, coppia, dataEvento);
             var rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new DonorOption(rs.getString("codice_fiscale"), rs.getString("label")));
            }
        } catch (SQLException e) {
            throw new DAOException(e);
        }
        return list;
    }

    public static List<String> listRegaliNomi(Connection conn, String coppia, String dataEvento) {
        String sql = "SELECT nome FROM REGALO WHERE username_coppia = ? AND data_evento = ? ORDER BY nome ASC;";
        List<String> list = new ArrayList<>();
        list.add("-- Quota Libera (Nessun regalo specifico) --");
        try (var stmt = DAOUtils.prepare(conn, sql, coppia, dataEvento);
             var rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("nome"));
            }
        } catch (SQLException e) {
            throw new DAOException(e);
        }
        return list;
    }

    public static void inserisciQuota(Connection conn, String coppia, String dataEvento, String cf, double importo, String regaloNome, String messaggio) {
        String reg = (regaloNome == null || regaloNome.startsWith("--")) ? null : regaloNome;
        String sql = """
            INSERT INTO QUOTA_REGALO 
                (codice_fiscale, username_coppia, data_evento, data_prenotazione, quota, messaggio_auguri, stato, nome_regalo)
            VALUES (?, ?, ?, NOW(), ?, ?, 'confermato', ?);
            """;
        try (var stmt = DAOUtils.prepare(conn, sql, cf, coppia, dataEvento, importo, messaggio, reg)) {
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Errore durante l'inserimento della quota regalo: " + e.getMessage(), e);
        }
    }
}
