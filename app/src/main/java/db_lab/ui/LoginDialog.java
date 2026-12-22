package db_lab.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

public final class LoginDialog extends JDialog {

    public record UserSession(boolean isAdmin, String codiceFiscale, String displayName, String roleLabel) {}

    public record DipendenteOption(String cf, String nomeCompleto, String ruoli) {
        @Override
        public String toString() {
            return nomeCompleto + " (" + cf + ") — " + ruoli;
        }
    }

    private UserSession authenticatedSession;

    private LoginDialog(Frame owner, Connection connection) {
        super(owner, "Accesso — Wedding Planner Studio", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Header banner
        JPanel banner = new JPanel();
        banner.setBackground(new Color(24, 38, 59));
        banner.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("💍 WEDDING PLANNER STUDIO");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Seleziona il profilo di accesso al sistema informativo");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(200, 215, 235));
        banner.add(title);
        banner.add(Box.createVerticalStrut(3));
        banner.add(sub);
        add(banner, BorderLayout.NORTH);

        // Center mode selector + card panel
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBorder(BorderFactory.createEmptyBorder(10, 16, 6, 16));

        JRadioButton adminRadio = new JRadioButton("Amministratore (Accesso completo)", true);
        adminRadio.setFont(new Font("SansSerif", Font.BOLD, 12));
        JRadioButton staffRadio = new JRadioButton("Operatore / Wedding Planner (Dipendente)");
        staffRadio.setFont(new Font("SansSerif", Font.BOLD, 12));
        ButtonGroup bg = new ButtonGroup();
        bg.add(adminRadio);
        bg.add(staffRadio);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        radioPanel.add(adminRadio);
        radioPanel.add(staffRadio);
        center.add(radioPanel, BorderLayout.NORTH);

        CardLayout cardLayout = new CardLayout();
        JPanel cardPanel = new JPanel(cardLayout);
        cardPanel.setBorder(BorderFactory.createTitledBorder("Credenziali di Accesso"));

        // Card 1: Admin
        JPanel adminCard = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        adminCard.add(new JLabel("Password Amministratore:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JPasswordField adminPass = new JPasswordField("admin", 18);
        adminCard.add(adminPass, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        JLabel hint = new JLabel("<html><i>Password predefinita: <b>admin</b> • Abilita Console SQL e Gestione Dati CRUD/Reset.</i></html>");
        hint.setForeground(new Color(90, 100, 115));
        adminCard.add(hint, gbc);

        // Card 2: Staff
        JPanel staffCard = new JPanel(new GridBagLayout());
        GridBagConstraints sgbc = new GridBagConstraints();
        sgbc.insets = new Insets(6, 8, 6, 8);
        sgbc.fill = GridBagConstraints.HORIZONTAL;
        sgbc.gridx = 0; sgbc.gridy = 0;
        staffCard.add(new JLabel("Seleziona Dipendente:"), sgbc);
        sgbc.gridx = 1; sgbc.weightx = 1.0;
        JComboBox<DipendenteOption> staffCombo = new JComboBox<>();
        List<DipendenteOption> staffList = loadDipendenti(connection);
        for (DipendenteOption d : staffList) {
            staffCombo.addItem(d);
        }
        staffCard.add(staffCombo, sgbc);

        sgbc.gridx = 0; sgbc.gridy = 1; sgbc.weightx = 0;
        staffCard.add(new JLabel("Oppure Codice Fiscale:"), sgbc);
        sgbc.gridx = 1; sgbc.weightx = 1.0;
        JTextField cfField = new JTextField(18);
        if (!staffList.isEmpty()) {
            cfField.setText(staffList.get(0).cf());
        }
        staffCombo.addActionListener(e -> {
            DipendenteOption sel = (DipendenteOption) staffCombo.getSelectedItem();
            if (sel != null) cfField.setText(sel.cf());
        });
        staffCard.add(cfField, sgbc);

        sgbc.gridx = 0; sgbc.gridy = 2; sgbc.gridwidth = 2;
        JLabel staffHint = new JLabel("<html><i>Accesso operativo: nasconde Console SQL libera e Reset completo DB.</i></html>");
        staffHint.setForeground(new Color(90, 100, 115));
        staffCard.add(staffHint, sgbc);

        cardPanel.add(adminCard, "ADMIN");
        cardPanel.add(staffCard, "STAFF");
        center.add(cardPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        adminRadio.addActionListener(e -> cardLayout.show(cardPanel, "ADMIN"));
        staffRadio.addActionListener(e -> cardLayout.show(cardPanel, "STAFF"));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton cancelBtn = new JButton("Annulla");
        cancelBtn.addActionListener(e -> dispose());
        JButton loginBtn = new JButton("🔓 Accedi");
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        loginBtn.addActionListener(e -> {
            if (adminRadio.isSelected()) {
                String pwd = new String(adminPass.getPassword());
                if (!"admin".equals(pwd)) {
                    JOptionPane.showMessageDialog(this, "Password amministratore non valida (demo: admin).",
                        "Accesso Negato", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                authenticatedSession = new UserSession(true, null, "Amministratore", "Accesso Completo");
                dispose();
            } else {
                String cf = cfField.getText().trim().toUpperCase();
                if (cf.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Inserisci o seleziona un Codice Fiscale dipendente.",
                        "Campo Mancante", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                DipendenteOption verified = verifyDipendente(connection, cf);
                if (verified == null) {
                    JOptionPane.showMessageDialog(this, "Nessun dipendente attivo trovato con CF: " + cf,
                        "Accesso Negato", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                authenticatedSession = new UserSession(false, verified.cf(), verified.nomeCompleto(), verified.ruoli());
                dispose();
            }
        });

        btnPanel.add(cancelBtn);
        btnPanel.add(loginBtn);
        add(btnPanel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(loginBtn);

        pack();
        setMinimumSize(new java.awt.Dimension(540, 290));
        setLocationRelativeTo(owner);
    }

    public static UserSession showLogin(Frame owner, Connection connection) {
        LoginDialog dlg = new LoginDialog(owner, connection);
        dlg.setVisible(true);
        return dlg.authenticatedSession;
    }

    public static List<DipendenteOption> loadDipendenti(Connection conn) {
        List<DipendenteOption> list = new ArrayList<>();
        String sql = """
            SELECT d.codice_fiscale,
                   CONCAT(p.nome, ' ', p.cognome) AS nominativo,
                   COALESCE(GROUP_CONCAT(r.nome ORDER BY r.nome SEPARATOR ', '), 'Staff') AS ruoli
            FROM DIPENDENTE d
            JOIN PERSONA p ON d.codice_fiscale = p.codice_fiscale
            LEFT JOIN RICOPRE r2 ON d.codice_fiscale = r2.dipendente_cf
            LEFT JOIN RUOLO r ON r2.nome_ruolo = r.nome
            WHERE d.data_fine_rapporto IS NULL
            GROUP BY d.codice_fiscale, p.nome, p.cognome
            ORDER BY p.cognome, p.nome
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new DipendenteOption(
                    rs.getString("codice_fiscale"),
                    rs.getString("nominativo"),
                    rs.getString("ruoli")
                ));
            }
        } catch (SQLException ignored) {
        }
        return list;
    }

    public static DipendenteOption verifyDipendente(Connection conn, String cf) {
        String sql = """
            SELECT d.codice_fiscale,
                   CONCAT(p.nome, ' ', p.cognome) AS nominativo,
                   COALESCE(GROUP_CONCAT(r.nome ORDER BY r.nome SEPARATOR ', '), 'Staff') AS ruoli
            FROM DIPENDENTE d
            JOIN PERSONA p ON d.codice_fiscale = p.codice_fiscale
            LEFT JOIN RICOPRE r2 ON d.codice_fiscale = r2.dipendente_cf
            LEFT JOIN RUOLO r ON r2.nome_ruolo = r.nome
            WHERE d.codice_fiscale = ? AND d.data_fine_rapporto IS NULL
            GROUP BY d.codice_fiscale, p.nome, p.cognome
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cf);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new DipendenteOption(
                        rs.getString("codice_fiscale"),
                        rs.getString("nominativo"),
                        rs.getString("ruoli")
                    );
                }
            }
        } catch (SQLException ignored) {
        }
        return null;
    }
}
