package db_lab.dao;

import db_lab.dao.StatisticheDAO.StatQueryInfo;
import db_lab.data.DAOUtils;
import db_lab.data.QueryResult;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Gestisce il salvataggio e il caricamento delle query personalizzate (CUST-01, CUST-02, ...)
 * create dall'amministratore nella Console SQL e rese disponibili nella Scheda 1.
 */
public final class CustomQueryDAO {

    private CustomQueryDAO() {}

    public static Path getStoragePath() {
        Path p1 = Path.of("sql", "custom-queries.properties");
        if (Files.isDirectory(p1.getParent())) {
            return p1;
        }
        Path p2 = Path.of("..", "sql", "custom-queries.properties");
        if (Files.isDirectory(p2.getParent())) {
            return p2;
        }
        return Path.of(System.getProperty("user.home"), ".wedding_planner_custom_queries.properties");
    }

    public static Map<String, StatQueryInfo> loadAll() {
        return loadAll(getStoragePath());
    }

    public static Map<String, StatQueryInfo> loadAll(Path file) {
        Map<String, StatQueryInfo> result = new LinkedHashMap<>();
        if (file == null || !Files.exists(file)) {
            return result;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            props.load(in);
        } catch (IOException e) {
            return result;
        }
        List<String> ids = new ArrayList<>();
        for (String key : props.stringPropertyNames()) {
            if (key.endsWith(".title")) {
                ids.add(key.substring(0, key.length() - ".title".length()));
            }
        }
        ids.sort(Comparator.naturalOrder());
        for (String id : ids) {
            String title = props.getProperty(id + ".title", "").trim();
            String desc = props.getProperty(id + ".description", "").trim();
            String sql = props.getProperty(id + ".sql", "").trim();
            if (!title.isEmpty() && !sql.isEmpty()) {
                result.put(id, new StatQueryInfo(id, title, desc, sql));
            }
        }
        return result;
    }

    public static StatQueryInfo saveCustomQuery(String title, String description, String sql) throws IOException {
        return saveCustomQuery(getStoragePath(), title, description, sql);
    }

    public static StatQueryInfo saveCustomQuery(Path file, String title, String description, String sql) throws IOException {
        String cleanTitle = title == null ? "" : title.trim();
        String cleanDesc = description == null ? "" : description.trim();
        String cleanSql = sql == null ? "" : sql.trim();

        if (cleanTitle.isEmpty()) {
            throw new IllegalArgumentException("Inserire un titolo per la query personalizzata.");
        }
        String upper = cleanSql.toUpperCase();
        if (!upper.startsWith("SELECT") && !upper.startsWith("WITH")) {
            throw new IllegalArgumentException("È possibile salvare solo interrogazioni SELECT (o WITH ... SELECT).");
        }
        if (cleanDesc.isEmpty()) {
            cleanDesc = "Query personalizzata salvata dalla Console SQL Interattiva.";
        }

        Properties props = new Properties();
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
            }
        } else if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }

        int maxNum = 0;
        for (String key : props.stringPropertyNames()) {
            if (key.startsWith("CUST-") && key.endsWith(".title")) {
                String numPart = key.substring(5, key.length() - ".title".length());
                try {
                    maxNum = Math.max(maxNum, Integer.parseInt(numPart));
                } catch (NumberFormatException ignored) {}
            }
        }
        String newId = String.format("CUST-%02d", maxNum + 1);
        props.setProperty(newId + ".title", cleanTitle);
        props.setProperty(newId + ".description", cleanDesc);
        props.setProperty(newId + ".sql", cleanSql);

        try (OutputStream out = Files.newOutputStream(file)) {
            props.store(out, "Wedding Planner Studio - Query Personalizzate (CUST-XX)");
        }
        return new StatQueryInfo(newId, cleanTitle, cleanDesc, cleanSql);
    }

    public static QueryResult executeCustom(Connection conn, String custId) {
        StatQueryInfo info = loadAll().get(custId);
        if (info == null) {
            throw new IllegalArgumentException("Query personalizzata non trovata: " + custId);
        }
        return DAOUtils.executeGenericQuery(conn, info.sql());
    }

    public static boolean deleteCustomQuery(String custId) throws IOException {
        return deleteCustomQuery(getStoragePath(), custId);
    }

    public static boolean deleteCustomQuery(Path file, String custId) throws IOException {
        if (file == null || !Files.exists(file) || custId == null || custId.isBlank()) {
            return false;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            props.load(in);
        }
        boolean removed = props.remove(custId + ".title") != null
            | props.remove(custId + ".description") != null
            | props.remove(custId + ".sql") != null;
        if (removed) {
            try (OutputStream out = Files.newOutputStream(file)) {
                props.store(out, "Wedding Planner Studio - Query Personalizzate (CUST-XX)");
            }
        }
        return removed;
    }
}
