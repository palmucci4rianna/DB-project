package db_lab.dao;

import db_lab.data.DAOUtils;
import db_lab.data.QueryResult;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GestioneDatiDAO {

    public record ColumnMeta(
        String name,
        String dataType,
        String columnType,
        boolean nullable,
        boolean isPrimaryKey,
        String defaultValue
    ) {}

    private GestioneDatiDAO() {}

    public static List<String> listTables(Connection conn) {
        List<String> tables = new ArrayList<>();
        String sql = """
            SELECT TABLE_NAME
            FROM INFORMATION_SCHEMA.TABLES
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'BASE TABLE'
            ORDER BY TABLE_NAME
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tables.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore lettura tabelle: " + e.getMessage(), e);
        }
        return tables;
    }

    public static List<ColumnMeta> getTableMetadata(Connection conn, String tableName) {
        String safeTable = validateTableName(conn, tableName);
        List<ColumnMeta> cols = new ArrayList<>();
        String sql = """
            SELECT COLUMN_NAME, DATA_TYPE, COLUMN_TYPE, IS_NULLABLE, COLUMN_KEY, COLUMN_DEFAULT
            FROM INFORMATION_SCHEMA.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?
            ORDER BY ORDINAL_POSITION
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, safeTable);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cols.add(new ColumnMeta(
                        rs.getString("COLUMN_NAME"),
                        rs.getString("DATA_TYPE"),
                        rs.getString("COLUMN_TYPE"),
                        "YES".equalsIgnoreCase(rs.getString("IS_NULLABLE")),
                        "PRI".equalsIgnoreCase(rs.getString("COLUMN_KEY")),
                        rs.getString("COLUMN_DEFAULT")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore lettura metadati colonna: " + e.getMessage(), e);
        }
        return cols;
    }

    public static QueryResult selectAllFromTable(Connection conn, String tableName) {
        String safeTable = validateTableName(conn, tableName);
        return DAOUtils.executeGenericQuery(conn, "SELECT * FROM `" + safeTable + "`");
    }

    public static int insertRow(Connection conn, String tableName, List<ColumnMeta> cols, Map<String, String> values) {
        String safeTable = validateTableName(conn, tableName);
        List<ColumnMeta> colsToInsert = new ArrayList<>();
        for (ColumnMeta c : cols) {
            String raw = values.get(c.name());
            boolean empty = raw == null || raw.trim().isEmpty();
            if (empty && !c.nullable() && c.defaultValue() != null) {
                continue; // usa il DEFAULT del DB
            }
            colsToInsert.add(c);
        }
        if (colsToInsert.isEmpty()) {
            throw new IllegalArgumentException("Nessun valore specificato per l'inserimento.");
        }

        StringBuilder colList = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < colsToInsert.size(); i++) {
            if (i > 0) {
                colList.append(", ");
                placeholders.append(", ");
            }
            colList.append('`').append(colsToInsert.get(i).name()).append('`');
            placeholders.append('?');
        }
        String sql = "INSERT INTO `" + safeTable + "` (" + colList + ") VALUES (" + placeholders + ")";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < colsToInsert.size(); i++) {
                ColumnMeta c = colsToInsert.get(i);
                bindValue(ps, i + 1, c, values.get(c.name()));
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public static int updateRow(
        Connection conn,
        String tableName,
        List<ColumnMeta> cols,
        Map<String, String> newValues,
        Map<String, Object> originalPkValues
    ) {
        String safeTable = validateTableName(conn, tableName);
        List<ColumnMeta> pkCols = cols.stream().filter(ColumnMeta::isPrimaryKey).toList();
        if (pkCols.isEmpty()) {
            throw new IllegalStateException("La tabella '" + safeTable + "' non ha chiave primaria.");
        }

        StringBuilder setClause = new StringBuilder();
        for (int i = 0; i < cols.size(); i++) {
            if (i > 0) setClause.append(", ");
            setClause.append('`').append(cols.get(i).name()).append("` = ?");
        }
        StringBuilder whereClause = new StringBuilder();
        for (int i = 0; i < pkCols.size(); i++) {
            if (i > 0) whereClause.append(" AND ");
            whereClause.append('`').append(pkCols.get(i).name()).append("` = ?");
        }

        String sql = "UPDATE `" + safeTable + "` SET " + setClause + " WHERE " + whereClause;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            for (ColumnMeta c : cols) {
                bindValue(ps, idx++, c, newValues.get(c.name()));
            }
            for (ColumnMeta pk : pkCols) {
                ps.setObject(idx++, originalPkValues.get(pk.name()));
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public static int deleteRow(Connection conn, String tableName, List<ColumnMeta> cols, Map<String, Object> pkValues) {
        String safeTable = validateTableName(conn, tableName);
        List<ColumnMeta> pkCols = cols.stream().filter(ColumnMeta::isPrimaryKey).toList();
        if (pkCols.isEmpty()) {
            throw new IllegalStateException("La tabella '" + safeTable + "' non ha chiave primaria.");
        }

        StringBuilder whereClause = new StringBuilder();
        for (int i = 0; i < pkCols.size(); i++) {
            if (i > 0) whereClause.append(" AND ");
            whereClause.append('`').append(pkCols.get(i).name()).append("` = ?");
        }

        String sql = "DELETE FROM `" + safeTable + "` WHERE " + whereClause;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < pkCols.size(); i++) {
                ps.setObject(i + 1, pkValues.get(pkCols.get(i).name()));
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public static void clearAllData(Connection conn) {
        List<String> tables = listTables(conn);
        try (Statement st = conn.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String table : tables) {
                st.execute("TRUNCATE TABLE `" + table + "`");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante lo svuotamento del database: " + e.getMessage(), e);
        } finally {
            try (Statement st = conn.createStatement()) {
                st.execute("SET FOREIGN_KEY_CHECKS = 1");
            } catch (SQLException ignored) {
            }
        }
    }

    public static int reloadDemoData(Connection conn) {
        Path dmlPath = resolveSqlFile("dml.sql");
        if (dmlPath == null || !Files.exists(dmlPath)) {
            throw new IllegalStateException("File sql/dml.sql non trovato.");
        }
        return loadSqlScript(conn, dmlPath);
    }

    public static Path getCustomSnapshotPath() {
        Path inSql = resolveSqlFile("custom-data.sql");
        if (inSql != null) {
            return inSql;
        }
        return Path.of(System.getProperty("user.home"), ".wedding_planner_custom.sql");
    }

    public static int saveCustomSnapshot(Connection conn) {
        Path target = getCustomSnapshotPath();
        List<String> orderedTables = getTopologicalTableOrder(conn);
        StringBuilder sb = new StringBuilder();
        sb.append("-- Snapshot Dati Personalizzati Wedding Planner\n");
        sb.append("USE wedding_planner;\n\n");

        int totalRows = 0;
        for (String table : orderedTables) {
            QueryResult qr = selectAllFromTable(conn, table);
            if (qr.rowCount() == 0) continue;

            sb.append("-- ").append(table).append(" (").append(qr.rowCount()).append(" righe)\n");
            for (Object[] row : qr.rows()) {
                sb.append("INSERT INTO `").append(table).append("` (");
                for (int c = 0; c < qr.columnNames().size(); c++) {
                    if (c > 0) sb.append(", ");
                    sb.append('`').append(qr.columnNames().get(c)).append('`');
                }
                sb.append(") VALUES (");
                for (int c = 0; c < row.length; c++) {
                    if (c > 0) sb.append(", ");
                    sb.append(formatSqlLiteral(row[c]));
                }
                sb.append(");\n");
                totalRows++;
            }
            sb.append('\n');
        }

        try {
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            Files.writeString(target, sb.toString(), StandardCharsets.UTF_8);
            return totalRows;
        } catch (IOException e) {
            throw new RuntimeException("Errore salvataggio snapshot personalizzato: " + e.getMessage(), e);
        }
    }

    public static int loadCustomSnapshot(Connection conn) {
        Path src = getCustomSnapshotPath();
        if (!Files.exists(src)) {
            throw new IllegalStateException("Nessuno snapshot personalizzato trovato in: " + src);
        }
        return loadSqlScript(conn, src);
    }

    private static int loadSqlScript(Connection conn, Path scriptPath) {
        String content;
        try {
            content = Files.readString(scriptPath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Impossibile leggere " + scriptPath + ": " + e.getMessage(), e);
        }

        List<String> statements = splitSqlStatements(content);
        clearAllData(conn);

        boolean prevAutoCommit = true;
        int executed = 0;
        try {
            prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (Statement st = conn.createStatement()) {
                for (String sql : statements) {
                    if (sql.isBlank()) continue;
                    st.execute(sql);
                    executed++;
                }
            }
            conn.commit();
            return executed;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            throw new RuntimeException("Errore caricamento script SQL: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(prevAutoCommit);
            } catch (SQLException ignored) {
            }
        }
    }

    private static List<String> getTopologicalTableOrder(Connection conn) {
        List<String> allTables = listTables(conn);
        Map<String, Set<String>> deps = new LinkedHashMap<>();
        for (String t : allTables) {
            deps.put(t, new LinkedHashSet<>());
        }
        String sql = """
            SELECT TABLE_NAME, REFERENCED_TABLE_NAME
            FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
            WHERE TABLE_SCHEMA = DATABASE()
              AND REFERENCED_TABLE_NAME IS NOT NULL
              AND TABLE_NAME <> REFERENCED_TABLE_NAME
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String child = rs.getString(1);
                String parent = rs.getString(2);
                if (deps.containsKey(child) && deps.containsKey(parent)) {
                    deps.get(child).add(parent);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore calcolo dipendenze FK: " + e.getMessage(), e);
        }

        List<String> ordered = new ArrayList<>();
        Set<String> visited = new LinkedHashSet<>();
        Set<String> visiting = new LinkedHashSet<>();
        for (String t : allTables) {
            dfsTopo(t, deps, visited, visiting, ordered);
        }
        return ordered;
    }

    private static void dfsTopo(
        String node,
        Map<String, Set<String>> deps,
        Set<String> visited,
        Set<String> visiting,
        List<String> ordered
    ) {
        if (visited.contains(node) || visiting.contains(node)) return;
        visiting.add(node);
        for (String parent : deps.getOrDefault(node, Set.of())) {
            dfsTopo(parent, deps, visited, visiting, ordered);
        }
        visiting.remove(node);
        visited.add(node);
        ordered.add(node);
    }

    private static String validateTableName(Connection conn, String tableName) {
        List<String> tables = listTables(conn);
        for (String t : tables) {
            if (t.equalsIgnoreCase(tableName)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tabella non valida: " + tableName);
    }

    private static void bindValue(PreparedStatement ps, int index, ColumnMeta col, String raw) throws SQLException {
        if (raw == null || raw.trim().isEmpty()) {
            if (col.nullable()) {
                ps.setNull(index, Types.NULL);
                return;
            }
            throw new IllegalArgumentException("Il campo '" + col.name() + "' è obbligatorio.");
        }
        ps.setObject(index, raw.trim());
    }

    private static Path resolveSqlFile(String fileName) {
        List<Path> candidates = List.of(
            Path.of("sql", fileName),
            Path.of("..", "sql", fileName)
        );
        for (Path p : candidates) {
            if (Files.exists(p) || (p.getParent() != null && Files.exists(p.getParent()))) {
                return p.toAbsolutePath().normalize();
            }
        }
        return null;
    }

    private static List<String> splitSqlStatements(String script) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        int len = script.length();

        for (int i = 0; i < len; i++) {
            char c = script.charAt(i);
            char next = (i + 1 < len) ? script.charAt(i + 1) : '\0';

            if (!inSingleQuote && !inDoubleQuote && c == '-' && next == '-') {
                while (i < len && script.charAt(i) != '\n') {
                    i++;
                }
                current.append('\n');
                continue;
            }

            if (c == '\'' && !inDoubleQuote) {
                if (inSingleQuote && next == '\'') {
                    current.append("''");
                    i++;
                    continue;
                }
                if (i > 0 && script.charAt(i - 1) == '\\') {
                    current.append(c);
                    continue;
                }
                inSingleQuote = !inSingleQuote;
            } else if (c == '"' && !inSingleQuote) {
                inDoubleQuote = !inDoubleQuote;
            }

            if (c == ';' && !inSingleQuote && !inDoubleQuote) {
                String stmt = current.toString().trim();
                if (!stmt.isEmpty()) {
                    result.add(stmt);
                }
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        String tail = current.toString().trim();
        if (!tail.isEmpty()) {
            result.add(tail);
        }
        return result;
    }

    private static String formatSqlLiteral(Object val) {
        if (val == null) return "NULL";
        if (val instanceof Number || val instanceof Boolean) {
            return val.toString();
        }
        String s = val.toString()
            .replace("\\", "\\\\")
            .replace("'", "''");
        return "'" + s + "'";
    }
}
