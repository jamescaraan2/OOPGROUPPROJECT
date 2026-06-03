import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class JournalPanel extends JPanel {

    private Image backgroundImage;

    JLabel title;
    JPanel journalCard;
    JTextArea area;
    JButton save, load, clear;
    JScrollPane scroll;

    public JournalPanel() {

        // ================= BACKGROUND =================
        backgroundImage = Toolkit.getDefaultToolkit()
                .getImage("Journalbackground.png");

        setLayout(null);

        // ================= TITLE =================
        title = new JLabel("Daily Journal");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        add(title);

        // ================= JOURNAL CONTAINER =================
        journalCard = new JPanel();
        journalCard.setLayout(null);
        journalCard.setBackground(new Color(17, 24, 39, 210));
        add(journalCard);

        // ================= TEXT AREA =================
        area = new JTextArea();
        area.setFont(new Font("SansSerif", Font.PLAIN, 18));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setForeground(Color.WHITE);
        area.setCaretColor(Color.WHITE);
        area.setBackground(new Color(31, 41, 55));
        area.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ================= SCROLL =================
        scroll = new JScrollPane(area);
        scroll.setBorder(null);
        journalCard.add(scroll);

        // ================= SAVE BUTTON =================
        save = new JButton("Save Journal");
        save.setFocusPainted(false);
        save.setBackground(new Color(34, 197, 94));
        save.setForeground(Color.WHITE);
        save.setFont(new Font("SansSerif", Font.BOLD, 14));

        save.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                save.setBackground(new Color(22, 163, 74));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                save.setBackground(new Color(34, 197, 94));
            }
        });

        save.addActionListener(e -> saveJournal());
        journalCard.add(save);

        // ================= LOAD BUTTON =================
        load = new JButton("Load Journal");
        load.setFocusPainted(false);
        load.setBackground(new Color(56, 189, 248));
        load.setForeground(Color.WHITE);
        load.setFont(new Font("SansSerif", Font.BOLD, 14));

        load.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                load.setBackground(new Color(14, 165, 233));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                load.setBackground(new Color(56, 189, 248));
            }
        });

        load.addActionListener(e -> loadJournal());
        journalCard.add(load);

        // ================= CLEAR BUTTON =================
        clear = new JButton("Clear");
        clear.setFocusPainted(false);
        clear.setBackground(new Color(239, 68, 68));
        clear.setForeground(Color.WHITE);
        clear.setFont(new Font("SansSerif", Font.BOLD, 14));

        clear.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                clear.setBackground(new Color(220, 38, 38));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                clear.setBackground(new Color(239, 68, 68));
            }
        });

        clear.addActionListener(e -> area.setText(""));
        journalCard.add(clear);

        // ================= LOAD EXISTING ENTRIES ON STARTUP =================
        loadJournal();

        // ================= RESIZE HANDLER =================
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateLayout();
            }
        });

        updateLayout();
    }

    // ================= SAVE JOURNAL TO FILE =================
    private void saveJournal() {
        String content = area.getText();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Journal is empty!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String entry = "[" + timestamp + "]\n" + content + "\n---\n";

        journaldata.saveEntry(entry);
        DashboardPanel.logJournalUse();
        JOptionPane.showMessageDialog(this, "Journal saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        area.setText("");
    }

    // ================= LOAD JOURNAL FROM FILE =================
    private void loadJournal() {
        String entries = journaldata.loadEntries();
        area.setText(entries);
        area.setCaretPosition(0);
    }

    // ================= ALIGNMENT HANDLER =================
    private void updateLayout() {

        int w = getWidth();
        int h = getHeight();

        // TITLE (center top)
        title.setBounds(w / 2 - 120, 40, 400, 40);

        // CARD (centered)
        int cardW = (int)(w * 0.8);
        int cardH = (int)(h * 0.7);

        int cardX = (w - cardW) / 2;
        int cardY = (h - cardH) / 2;

        journalCard.setBounds(cardX, cardY, cardW, cardH);

        // TEXT AREA (inside card)
        scroll.setBounds(
                25,
                25,
                cardW - 50,
                cardH - 130
        );

        // BUTTONS (bottom inside card)
        int btnWidth = 140;
        int btnHeight = 40;
        int btnY = cardH - 80;
        int spacing = 15;

        save.setBounds(
                25,
                btnY,
                btnWidth,
                btnHeight
        );

        load.setBounds(
                25 + btnWidth + spacing,
                btnY,
                btnWidth,
                btnHeight
        );

        clear.setBounds(
                25 + (btnWidth + spacing) * 2,
                btnY,
                btnWidth,
                btnHeight
        );
    }

    // ================= BACKGROUND DRAW =================
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        if (backgroundImage != null) {

            g.drawImage(
                    backgroundImage,
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    this
            );

            g.setColor(new Color(0, 0, 0, 120));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
