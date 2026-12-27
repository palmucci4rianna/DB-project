package db_lab;

import static org.assertj.core.api.Assertions.assertThat;

import db_lab.dao.EventoDAO;
import db_lab.dao.FornitoreDAO;
import db_lab.dao.GestioneDatiDAO;
import db_lab.dao.ListaNozzeDAO;
import db_lab.dao.OperazioniDAO;
import db_lab.dao.StatisticheDAO;
import db_lab.dao.TavoliDAO;
import db_lab.data.DAOUtils;
import db_lab.data.QueryResult;
import db_lab.ui.LoginDialog;
import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class WeddingPlannerTest {

    private static Connection conn;

    @BeforeAll
    public static void setUp() {
        try {
            conn = DAOUtils.getWeddingPlannerConnection();
        } catch (Exception e) {
            System.out.println("Salto test se MySQL 'wedding_planner' non è raggiungibile: " + e.getMessage());
        }
    }

    @AfterAll
    public static void tearDown() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }

    @Test
    @DisplayName("Verifica connessione attiva a wedding_planner")
    public void testDatabaseConnection() throws SQLException {
        if (conn == null) return;
        assertThat(conn.isClosed()).isFalse();
        assertThat(conn.getCatalog()).isEqualTo("wedding_planner");
    }

    @ParameterizedTest(name = "Esecuzione query {0}")
    @ValueSource(strings = {
        "STAT-01", "STAT-02", "STAT-03", "STAT-04",
        "STAT-05", "STAT-06", "STAT-07", "STAT-08",
        "SEL-01", "SEL-02", "SEL-03", "SEL-04",
        "SEL-05", "SEL-06"
    })
    @DisplayName("Verifica esecuzione con esito positivo delle query STAT-01..08 e SEL-01..06")
    public void testAllAnalyticalQueries(String statId) {
        if (conn == null) return;
        QueryResult qr = StatisticheDAO.executeStat(conn, statId);
        assertThat(qr).isNotNull();
        assertThat(qr.columnNames()).isNotEmpty();
        assertThat(qr.rowCount()).isGreaterThan(0);
        assertThat(qr.executionTimeMs()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Verifica EventoDAO: listAllEventi")
    public void testEventoDAO() {
        if (conn == null) return;
        QueryResult qr = EventoDAO.listAllEventi(conn);
        assertThat(qr).isNotNull();
        assertThat(qr.rowCount()).isGreaterThanOrEqualTo(4);
    }

    @Test
    @DisplayName("Verifica TavoliDAO: listEventKeys e listTavoli")
    public void testTavoliDAO() {
        if (conn == null) return;
        var keys = TavoliDAO.listEventKeys(conn);
        assertThat(keys).isNotEmpty();

        var first = keys.get(0);
        QueryResult qrTavoli = TavoliDAO.listTavoli(conn, first.coppia(), first.dataEvento());
        assertThat(qrTavoli).isNotNull();
        assertThat(qrTavoli.rowCount()).isGreaterThan(0);

        QueryResult qrInvitati = TavoliDAO.listInvitati(conn, first.coppia(), first.dataEvento());
        assertThat(qrInvitati).isNotNull();
        assertThat(qrInvitati.rowCount()).isGreaterThan(0);
    }

    @Test
    @DisplayName("Verifica FornitoreDAO: listFornitori e listContratti")
    public void testFornitoreDAO() {
        if (conn == null) return;
        QueryResult qrForn = FornitoreDAO.listFornitori(conn, "TUTTE");
        assertThat(qrForn).isNotNull();
        assertThat(qrForn.rowCount()).isGreaterThan(0);

        var cats = FornitoreDAO.listCategorie(conn);
        assertThat(cats).contains("TUTTE", "Catering & Banqueting", "Foto & Video");
    }

    @Test
    @DisplayName("Verifica ListaNozzeDAO: getListaHeader e listRegali")
    public void testListaNozzeDAO() {
        if (conn == null) return;
        var keys = TavoliDAO.listEventKeys(conn);
        assertThat(keys).isNotEmpty();

        var first = keys.get(0);
        var header = ListaNozzeDAO.getListaHeader(conn, first.coppia(), first.dataEvento());
        assertThat(header).isNotNull();
        assertThat(header.totaleDesiderato()).isGreaterThan(0);

        QueryResult qrRegali = ListaNozzeDAO.listRegali(conn, first.coppia(), first.dataEvento());
        assertThat(qrRegali).isNotNull();
    }

    @Test
    @DisplayName("Verifica OperazioniDAO: catalogo completo delle 13 operazioni OP-01..13")
    public void testOperazioniCatalog() {
        assertThat(OperazioniDAO.OPERATIONS).hasSize(13);
        for (int i = 1; i <= 13; i++) {
            String id = String.format("OP-%02d", i);
            assertThat(OperazioniDAO.OPERATIONS).containsKey(id);
            var op = OperazioniDAO.OPERATIONS.get(id);
            assertThat(op.params()).isNotEmpty();
            assertThat(op.sql()).isNotBlank();
        }
    }

    @Test
    @DisplayName("Verifica OP-01: un coniuge già presente in PERSONA non blocca la registrazione")
    public void testRegistraCoppiaConPersonaEsistente() throws SQLException {
        if (conn == null) return;
        var values = new java.util.HashMap<String, String>();
        values.put("cf1", "INVMRT80A01F205X"); // Matteo Rinaldi, già invitato ad altri matrimoni
        values.put("nome1", "Matteo");
        values.put("cognome1", "Rinaldi");
        values.put("cf2", "TSTCNG90A41F205Z");
        values.put("nome2", "Coniuge");
        values.put("cognome2", "Di Prova");
        values.put("username", "test_op01");
        try {
            var result = OperazioniDAO.executeOperation(conn, "OP-01", values);
            assertThat(result.verificationResult().rowCount()).isEqualTo(1);
            var matteo = DAOUtils.executeGenericQuery(conn,
                "SELECT email FROM PERSONA WHERE codice_fiscale = ?", "INVMRT80A01F205X");
            assertThat(matteo.rows().get(0)[0]).isEqualTo("matteo.rinaldi@email.it");
        } finally {
            try (var st = conn.createStatement()) {
                st.executeUpdate("DELETE FROM COPPIA WHERE username = 'test_op01'");
                st.executeUpdate("DELETE FROM PERSONA WHERE codice_fiscale = 'TSTCNG90A41F205Z'");
            }
        }
    }

    @Test
    @DisplayName("Verifica GestioneDatiDAO: metadati tabelle e CRUD nel rispetto dei vincoli")
    public void testGestioneDatiDAO() {
        if (conn == null) return;
        var tables = GestioneDatiDAO.listTables(conn);
        assertThat(tables).hasSize(36);
        assertThat(tables).contains("EVENTO", "COPPIA", "FORNITORE", "PARTECIPAZIONE");

        var cols = GestioneDatiDAO.getTableMetadata(conn, "TIPO_CERIMONIA");
        assertThat(cols).isNotEmpty();

        var values = new java.util.LinkedHashMap<String, String>();
        values.put("nome", "Test_CRUD_Cerimonia");
        values.put("descrizione", "Descrizione test");
        assertThat(GestioneDatiDAO.insertRow(conn, "TIPO_CERIMONIA", cols, values)).isEqualTo(1);

        var newValues = new java.util.LinkedHashMap<String, String>();
        newValues.put("nome", "Test_CRUD_Cerimonia");
        newValues.put("descrizione", "Descrizione aggiornata");
        var pk = java.util.Map.<String, Object>of("nome", "Test_CRUD_Cerimonia");
        assertThat(GestioneDatiDAO.updateRow(conn, "TIPO_CERIMONIA", cols, newValues, pk)).isEqualTo(1);
        assertThat(GestioneDatiDAO.deleteRow(conn, "TIPO_CERIMONIA", cols, pk)).isEqualTo(1);
    }

    @Test
    @DisplayName("Verifica LoginDialog: caricamento e verifica dipendenti attivi")
    public void testLoginStaffVerification() {
        if (conn == null) return;
        var staff = LoginDialog.loadDipendenti(conn);
        assertThat(staff).hasSizeGreaterThanOrEqualTo(4);
        var marco = LoginDialog.verifyDipendente(conn, "PLMMRC85A01H501Z");
        assertThat(marco).isNotNull();
        assertThat(marco.nomeCompleto()).contains("Marco");
        assertThat(LoginDialog.verifyDipendente(conn, "CF_INESISTENTE")).isNull();
    }

    @Test
    @DisplayName("Verifica CustomQueryDAO: salvataggio, lettura ed esecuzione CUST-01")
    public void testCustomQueryPersistence() throws Exception {
        java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("custom-queries-test", ".properties");
        try {
            var saved = db_lab.dao.CustomQueryDAO.saveCustomQuery(
                tempFile,
                "Eventi Confermati",
                "Elenco rapido degli eventi confermati",
                "SELECT username_coppia, data FROM EVENTO WHERE stato = 'confermato';"
            );
            assertThat(saved.id()).isEqualTo("CUST-01");
            var loaded = db_lab.dao.CustomQueryDAO.loadAll(tempFile);
            assertThat(loaded).containsKey("CUST-01");
            assertThat(loaded.get("CUST-01").title()).isEqualTo("Eventi Confermati");
            if (conn != null) {
                QueryResult qr = db_lab.data.DAOUtils.executeGenericQuery(conn, loaded.get("CUST-01").sql());
                assertThat(qr.columnNames()).containsExactly("username_coppia", "data");
            }
            assertThat(db_lab.dao.CustomQueryDAO.deleteCustomQuery(tempFile, "CUST-01")).isTrue();
            assertThat(db_lab.dao.CustomQueryDAO.loadAll(tempFile)).isEmpty();
        } finally {
            java.nio.file.Files.deleteIfExists(tempFile);
        }
    }
}
