package db_lab.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public final class DesignPreviewPanel extends JPanel {

    private static final Map<String, String> ER_AREAS = new LinkedHashMap<>();
    static {
        ER_AREAS.put("Schema completo (34 entità, 45 associazioni)", "er-completo.png");
        ER_AREAS.put("Area 1 — Staff, Assegnazioni, Assenze e Coppie", "er_area1_staff_coppia.png");
        ER_AREAS.put("Area 2 — Invitati, Partecipazioni, Tavoli e Lista Nozze", "er_area2_invitati_nozze.png");
        ER_AREAS.put("Area 3 — Fornitori, Categorie, Preventivi e Contratti", "er_area3_fornitori_preventivi.png");
        ER_AREAS.put("Area 4 — Evento, Location, Foto e Recensioni", "er_area4_evento_location.png");
        ER_AREAS.put("Area 5 — Pacchetti, Incarichi, Pagamenti e Checklist", "er_area5_pacchetti_checklist.png");
        ER_AREAS.put("Area 6 — Timeline di Regia e Tipologie di Cerimonia", "er_area6_timeline_cerimonia.png");
    }

    private BufferedImage currentImage;
    private double zoomFactor = 0.65;
    private JLabel zoomLabel;
    private JLabel imageInfoLabel;
    private ErCanvasPanel canvasPanel;
    private JScrollPane canvasScrollPane;

    public DesignPreviewPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setFont(new Font("SansSerif", Font.BOLD, 12));

        subTabs.addTab("📐 Schema E/R (Anteprima DB-MAIN)", createErViewerTab());
        subTabs.addTab("🔒 Vincoli (V-01..18)", createMarkdownTableTab(
            "vincoli-progettazione.md", "## 3. Matrice Sinottica di Mappatura dei Vincoli",
            "Dove è controllato ciascuno dei 18 vincoli (numerazione del capitolo 2 della relazione)."
        ));
        subTabs.addTab("📊 Stima Volumi", createMarkdownTableTab(
            "progettazione-logica.md", "### Tabella 1: Volume Stimato per le Entità",
            "Stima dei volumi delle entità su un orizzonte operativo di 5 anni (200 eventi)."
        ));
        subTabs.addTab("⚡ Frequenze Operazioni", createMarkdownTableTab(
            "progettazione-logica.md", "# 3. Tabella delle Operazioni e Stima delle Frequenze",
            "Operazioni interattive (OP-01..13) e batch/direzionali (STAT-01..08) con frequenze stimate."
        ));
        subTabs.addTab("📈 Ridondanze & Costi", createRedundanciesTab());

        add(subTabs, BorderLayout.CENTER);
    }

    private JPanel createErViewerTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.add(new JLabel("Vista Area E/R:"));
        JComboBox<String> areaSelector = new JComboBox<>();
        for (String key : ER_AREAS.keySet()) {
            areaSelector.addItem(key);
        }
        areaSelector.setPreferredSize(new Dimension(380, 26));
        toolbar.add(areaSelector);

        JButton zoomOutBtn = new JButton("🔍 -");
        zoomOutBtn.addActionListener(e -> setZoom(zoomFactor * 0.8));
        JButton zoomInBtn = new JButton("🔍 +");
        zoomInBtn.addActionListener(e -> setZoom(zoomFactor * 1.25));
        JButton zoom100Btn = new JButton("100%");
        zoom100Btn.addActionListener(e -> setZoom(1.0));
        JButton fitBtn = new JButton("Adatta");
        fitBtn.addActionListener(e -> fitToViewport());

        zoomLabel = new JLabel("65%");
        zoomLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        toolbar.add(zoomOutBtn);
        toolbar.add(zoomLabel);
        toolbar.add(zoomInBtn);
        toolbar.add(zoom100Btn);
        toolbar.add(fitBtn);

        panel.add(toolbar, BorderLayout.NORTH);

        canvasPanel = new ErCanvasPanel();
        canvasScrollPane = new JScrollPane(canvasPanel);
        canvasScrollPane.getVerticalScrollBar().setUnitIncrement(20);
        canvasScrollPane.getHorizontalScrollBar().setUnitIncrement(20);

        MouseAdapter panAndZoom = new MouseAdapter() {
            private Point dragStart;

            @Override
            public void mousePressed(MouseEvent e) {
                dragStart = SwingUtilities.convertPoint(canvasPanel, e.getPoint(), canvasScrollPane.getViewport());
                canvasPanel.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                canvasPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragStart == null) return;
                JViewport vp = canvasScrollPane.getViewport();
                Point current = SwingUtilities.convertPoint(canvasPanel, e.getPoint(), vp);
                int dx = dragStart.x - current.x;
                int dy = dragStart.y - current.y;
                Point viewPos = vp.getViewPosition();
                int maxX = Math.max(0, canvasPanel.getWidth() - vp.getWidth());
                int maxY = Math.max(0, canvasPanel.getHeight() - vp.getHeight());
                int nx = Math.max(0, Math.min(maxX, viewPos.x + dx));
                int ny = Math.max(0, Math.min(maxY, viewPos.y + dy));
                vp.setViewPosition(new Point(nx, ny));
                dragStart = current;
            }
        };
        canvasPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        canvasPanel.addMouseListener(panAndZoom);
        canvasPanel.addMouseMotionListener(panAndZoom);
        canvasPanel.addMouseWheelListener(e -> {
            if (e.getWheelRotation() < 0) {
                setZoom(zoomFactor * 1.1);
            } else {
                setZoom(zoomFactor * 0.9);
            }
        });

        panel.add(canvasScrollPane, BorderLayout.CENTER);

        imageInfoLabel = new JLabel("Trascina con il mouse per scorrere lo schema • Rotellina per zoom.");
        imageInfoLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        panel.add(imageInfoLabel, BorderLayout.SOUTH);

        areaSelector.addActionListener(e -> {
            String key = (String) areaSelector.getSelectedItem();
            if (key != null) {
                loadErImage(ER_AREAS.get(key));
            }
        });

        String first = (String) areaSelector.getSelectedItem();
        if (first != null) {
            loadErImage(ER_AREAS.get(first));
        }

        return panel;
    }

    private void loadErImage(String fileName) {
        Path imgPath = resolveRepoFile(Path.of("relazione", "img", fileName));
        if (imgPath == null || !Files.exists(imgPath)) {
            currentImage = null;
            imageInfoLabel.setText("Immagine non trovata: " + fileName);
            canvasPanel.revalidate();
            canvasPanel.repaint();
            return;
        }
        try {
            currentImage = ImageIO.read(imgPath.toFile());
            imageInfoLabel.setText(String.format(
                "File: %s (%dx%d px) • Sola visualizzazione — trascina con il mouse o usa la rotellina per zoom.",
                fileName, currentImage.getWidth(), currentImage.getHeight()
            ));
            setZoom(zoomFactor);
        } catch (IOException ex) {
            currentImage = null;
            imageInfoLabel.setText("Errore lettura immagine: " + ex.getMessage());
        }
    }

    private void setZoom(double newZoom) {
        zoomFactor = Math.max(0.15, Math.min(2.5, newZoom));
        if (zoomLabel != null) {
            zoomLabel.setText(Math.round(zoomFactor * 100) + "%");
        }
        canvasPanel.revalidate();
        canvasPanel.repaint();
    }

    private void fitToViewport() {
        if (currentImage == null || canvasScrollPane == null) return;
        Dimension vpSize = canvasScrollPane.getViewport().getExtentSize();
        if (vpSize.width <= 0 || vpSize.height <= 0) return;
        double zx = (double) (vpSize.width - 20) / currentImage.getWidth();
        double zy = (double) (vpSize.height - 20) / currentImage.getHeight();
        setZoom(Math.min(zx, zy));
    }

    private final class ErCanvasPanel extends JPanel {
        ErCanvasPanel() {
            setBackground(new Color(224, 224, 224));
        }

        @Override
        public Dimension getPreferredSize() {
            if (currentImage == null) {
                return new Dimension(600, 400);
            }
            return new Dimension(
                (int) Math.round(currentImage.getWidth() * zoomFactor),
                (int) Math.round(currentImage.getHeight() * zoomFactor)
            );
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (currentImage == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = (int) Math.round(currentImage.getWidth() * zoomFactor);
            int h = (int) Math.round(currentImage.getHeight() * zoomFactor);
            g2.drawImage(currentImage, 0, 0, w, h, null);
            g2.dispose();
        }
    }

    private JPanel createMarkdownTableTab(String mdFileName, String headingMarker, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel info = new JLabel(subtitle);
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(info, BorderLayout.NORTH);

        DefaultTableModel model = parseMarkdownTable(mdFileName, headingMarker);
        JTable table = new JTable(model);
        styleDesignTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel footer = new JLabel("Fonte: docs/md/" + mdFileName + " • Totale righe: " + model.getRowCount());
        footer.setFont(new Font("SansSerif", Font.ITALIC, 11));
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createRedundanciesTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel info = new JLabel("Analisi comparativa dei costi (accessi/anno) e decisioni progettuali sulle ridondanze (docs/md/progettazione-logica.md).");
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(info, BorderLayout.NORTH);

        Vector<String> cols = new Vector<>(List.of(
            "ID", "Attributo / Entità Ridondante", "Operazioni Impattate",
            "Costo Senza (S1)", "Costo Con (S2)", "Accessi Risparmiati/Anno", "Decisione"
        ));
        Vector<Vector<Object>> rows = new Vector<>();
        rows.add(new Vector<>(List.of(
            "R1", "LISTA_NOZZE.totale_raccolto", "OP-10 (1.800/anno) vs riepilogo lista (5.400/anno)",
            "273.600", "14.400", "+259.200 (-94,7%)", "ACCETTATA (Trigger)"
        )));
        rows.add(new Vector<>(List.of(
            "R2", "EVENTO.n_invitati_confermati", "OP-08 (4.000/anno) vs scheda evento (2.400/anno)",
            "312.800", "22.400", "+290.400 (-92,8%)", "ACCETTATA (Trigger)"
        )));
        rows.add(new Vector<>(List.of(
            "R3", "INCARICO.totale_versato", "Registrazione rata (100/anno) vs verifica saldo (400/anno)",
            "1.400", "900", "+500 (trascurabile)", "SCARTATA"
        )));
        rows.add(new Vector<>(List.of(
            "R4", "TAVOLO.posti_occupati", "OP-08 (4.000/anno) vs mappa tavoli (4.000/anno)",
            "48.000", "36.000", "+12.000 (blocchi sui tavoli)", "SCARTATA"
        )));

        DefaultTableModel model = new DefaultTableModel(rows, cols) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        styleDesignTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel footer = new JLabel("Le 2 ridondanze accettate (R1, R2) sono mantenute automaticamente dai trigger SQL in sql/ddl.sql.");
        footer.setFont(new Font("SansSerif", Font.ITALIC, 11));
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private DefaultTableModel parseMarkdownTable(String mdFileName, String headingMarker) {
        DefaultTableModel empty = new DefaultTableModel(new String[]{"Info"}, 0);
        Path mdPath = resolveRepoFile(Path.of("docs", "md", mdFileName));
        if (mdPath == null || !Files.exists(mdPath)) {
            empty.addRow(new Object[]{"File non trovato: docs/md/" + mdFileName});
            return empty;
        }
        try {
            List<String> lines = Files.readAllLines(mdPath, StandardCharsets.UTF_8);
            boolean afterHeading = false;
            List<String> tableLines = new ArrayList<>();
            for (String line : lines) {
                if (!afterHeading) {
                    if (line.trim().startsWith(headingMarker)) {
                        afterHeading = true;
                    }
                    continue;
                }
                String trimmed = line.trim();
                if (trimmed.startsWith("|")) {
                    tableLines.add(trimmed);
                } else if (!tableLines.isEmpty()) {
                    break;
                }
            }
            if (tableLines.size() < 3) {
                empty.addRow(new Object[]{"Tabella non trovata sotto: " + headingMarker});
                return empty;
            }
            Vector<String> headers = splitMarkdownRow(tableLines.get(0)).stream()
                .map(DesignPreviewPanel::cleanMarkdown).collect(Collectors.toCollection(Vector::new));
            Vector<Vector<Object>> data = new Vector<>();
            for (int i = 2; i < tableLines.size(); i++) {
                List<String> cells = splitMarkdownRow(tableLines.get(i));
                Vector<Object> row = new Vector<>();
                for (int c = 0; c < headers.size(); c++) {
                    String val = c < cells.size() ? cleanMarkdown(cells.get(c)) : "";
                    row.add(val);
                }
                data.add(row);
            }
            return new DefaultTableModel(data, headers) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
        } catch (IOException ex) {
            empty.addRow(new Object[]{"Errore lettura: " + ex.getMessage()});
            return empty;
        }
    }

    private static List<String> splitMarkdownRow(String row) {
        String s = row.trim();
        if (s.startsWith("|")) s = s.substring(1);
        if (s.endsWith("|")) s = s.substring(0, s.length() - 1);
        String[] parts = s.split("\\|", -1);
        List<String> out = new ArrayList<>(parts.length);
        for (String p : parts) {
            out.add(p.trim());
        }
        return out;
    }

    private static String cleanMarkdown(String s) {
        return s.replace("**", "").replace("`", "").replace("$", "");
    }

    private static void styleDesignTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(235, 240, 248));
        table.setShowGrid(true);
        table.setGridColor(new Color(225, 230, 238));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setRowSorter(new TableRowSorter<>(table.getModel()));
        adattaColonne(table);
    }

    // Larghezza delle colonne in proporzione al testo più lungo, così le descrizioni non vengono tagliate.
    private static void adattaColonne(JTable table) {
        var font = table.getFontMetrics(table.getTableHeader().getFont());
        for (int c = 0; c < table.getColumnCount(); c++) {
            int width = font.stringWidth(table.getColumnName(c));
            for (int r = 0; r < table.getRowCount(); r++) {
                width = Math.max(width, table.prepareRenderer(table.getCellRenderer(r, c), r, c).getPreferredSize().width);
            }
            table.getColumnModel().getColumn(c).setPreferredWidth(width + 16);
        }
    }

    private static Path resolveRepoFile(Path relative) {
        List<Path> candidates = List.of(relative, Path.of("..").resolve(relative));
        for (Path p : candidates) {
            if (Files.exists(p)) {
                return p.toAbsolutePath().normalize();
            }
        }
        return null;
    }
}
