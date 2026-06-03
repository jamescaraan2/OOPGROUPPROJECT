import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DashboardPanel extends JPanel {

    private BarChart chart;

    private JPanel moodCard;
    private JPanel analyticsCard;
    private JPanel journalActivityCard;
    
    private JPanel kpiTotal;
    private JPanel kpiHappy;
    private JPanel kpiSad;
    private JPanel kpiStressed;

    
    public static java.util.List<String> journalLogs = new ArrayList<>();

    public static void logJournalUse() {

        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        journalLogs.add(time);
    }

    public DashboardPanel(user u) {

        setLayout(null);
        setBackground(new Color(10, 14, 25));

        
        JLabel title = new JLabel("Dashboard Overview");
        title.setBounds(40, 20, 600, 40);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        add(title);

        JLabel sub = new JLabel("Welcome back, " + u.getName());
        sub.setBounds(40, 60, 400, 20);
        sub.setForeground(new Color(148, 163, 184));
        add(sub);

        
        Map<String, Integer> stats = mooddata.getMoodStats();

        int happy = stats.getOrDefault("Happy", 0);
        int sad = stats.getOrDefault("Sad", 0);
        int neutral = stats.getOrDefault("Neutral", 0);
        int stressed = stats.getOrDefault("Stressed", 0);

        int total = happy + sad + neutral + stressed;

        kpiTotal = kpiCard("Total Moods", String.valueOf(total), 40);
        kpiHappy = kpiCard("Happy Days", String.valueOf(happy), 220);
        kpiSad = kpiCard("Sad Days", String.valueOf(sad), 400);
        kpiStressed = kpiCard("Stressed", String.valueOf(stressed), 580);
        
        add(kpiTotal);
        add(kpiHappy);
        add(kpiSad);
        add(kpiStressed);

        
        moodCard = card();
        moodCard.setLayout(null);
        moodCard.add(cardTitle("Mood Tracker"));

        JButton happyBtn = moodBtn("Happy");
        JButton neutralBtn = moodBtn("Neutral");
        JButton sadBtn = moodBtn("Sad");
        JButton stressBtn = moodBtn("Stress");

        happyBtn.setBounds(20, 60, 130, 40);
        neutralBtn.setBounds(180, 60, 130, 40);
        sadBtn.setBounds(20, 120, 130, 40);
        stressBtn.setBounds(180, 120, 130, 40);

        moodCard.add(happyBtn);
        moodCard.add(neutralBtn);
        moodCard.add(sadBtn);
        moodCard.add(stressBtn);

        happyBtn.addActionListener(e -> updateMood("Happy"));
        neutralBtn.addActionListener(e -> updateMood("Neutral"));
        sadBtn.addActionListener(e -> updateMood("Sad"));
        stressBtn.addActionListener(e -> updateMood("Stressed"));

        add(moodCard);

        
        journalActivityCard = card();
        journalActivityCard.setLayout(null);

        journalActivityCard.add(cardTitle("Journal Activity"));

        JList<String> list = new JList<>();
        DefaultListModel<String> model = new DefaultListModel<>();
        list.setModel(model);
        list.setBackground(new Color(31, 41, 55));
        list.setForeground(Color.WHITE);
        list.setFont(new Font("SansSerif", Font.PLAIN, 12));

        // Load initial journal dates
        refreshLogs(model);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBounds(20, 50, 360, 110);
        scroll.setBorder(null);
        journalActivityCard.add(scroll);

        JButton refresh = new JButton("Refresh Logs");
        refresh.setFocusPainted(false);
        refresh.setBackground(new Color(34, 197, 94));
        refresh.setForeground(Color.WHITE);
        refresh.setFont(new Font("SansSerif", Font.BOLD, 12));
        refresh.setBounds(20, 170, 150, 28);

        refresh.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                refresh.setBackground(new Color(22, 163, 74));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                refresh.setBackground(new Color(34, 197, 94));
            }
        });

        refresh.addActionListener(e -> refreshLogs(model));

        journalActivityCard.add(refresh);

        add(journalActivityCard);

        
        analyticsCard = card();
        analyticsCard.setLayout(null);

        analyticsCard.add(cardTitle("Mood Analytics"));

        chart = new BarChart();
        analyticsCard.add(chart);

        JButton refreshChart = new JButton("🔄 Refresh & Clear");
        refreshChart.setFocusPainted(false);
        refreshChart.setBackground(new Color(239, 68, 68));
        refreshChart.setForeground(Color.WHITE);
        refreshChart.setFont(new Font("SansSerif", Font.BOLD, 12));
        refreshChart.setBounds(20, 10, 130, 35);

        refreshChart.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                refreshChart.setBackground(new Color(220, 38, 38));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                refreshChart.setBackground(new Color(239, 68, 68));
            }
        });

        refreshChart.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(DashboardPanel.this, 
                "Clear all mood data? This cannot be undone.", 
                "Confirm Clear", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                mooddata.clearAllMoods();
                refreshDashboard(model);
                JOptionPane.showMessageDialog(DashboardPanel.this, "All mood data cleared!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        analyticsCard.add(refreshChart);

        add(analyticsCard);

        
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeUI();
            }
        });

        resizeUI();
    }

    
    private void refreshLogs(DefaultListModel<String> model) {

        model.clear();

        String entries = journaldata.loadEntries();
        
        if (entries.equals("No journal entries yet.")) {
            model.addElement("No journal entries yet.");
            return;
        }

        String[] parts = entries.split("---");
        for (String part : parts) {
            part = part.trim();
            if (part.isEmpty()) continue;
            
            // Extract date from entry (assumes format: [YYYY-MM-DD HH:MM:SS])
            if (part.startsWith("[")) {
                int endBracket = part.indexOf("]");
                if (endBracket != -1) {
                    String date = part.substring(1, endBracket);
                    model.addElement("📝 " + date);
                }
            }
        }
    }

    private void refreshDashboard(DefaultListModel<String> model) {
        // Refresh mood stats and update KPI cards
        Map<String, Integer> stats = mooddata.getMoodStats();
        
        int happy = stats.getOrDefault("Happy", 0);
        int sad = stats.getOrDefault("Sad", 0);
        int neutral = stats.getOrDefault("Neutral", 0);
        int stressed = stats.getOrDefault("Stressed", 0);
        int total = happy + sad + neutral + stressed;
        
        // Update KPI card values
        updateKPICard(kpiTotal, String.valueOf(total));
        updateKPICard(kpiHappy, String.valueOf(happy));
        updateKPICard(kpiSad, String.valueOf(sad));
        updateKPICard(kpiStressed, String.valueOf(stressed));
        
        // Refresh chart
        chart.repaint();
        
        // Refresh journal logs
        refreshLogs(model);
        
        // Repaint entire dashboard
        repaint();
    }

    private void updateKPICard(JPanel card, String value) {
        for (Component comp : card.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                if (label.getFont().getSize() == 24) {
                    label.setText(value);
                }
            }
        }
    }

    
    private void updateMood(String mood) {
        mooddata.saveMood(mood);
        repaint();
    }

    
    private void resizeUI() {

        int w = getWidth();
        int h = getHeight();

        int padding = 20;
        int cardSpacing = 20;
        int cardWidth = (w - (padding * 2) - cardSpacing) / 2;
        int topCardHeight = 200;

        // ================= TOP ROW: MOOD + JOURNAL =================
        moodCard.setBounds(padding, 170, cardWidth, topCardHeight);
        journalActivityCard.setBounds(padding + cardWidth + cardSpacing, 170, cardWidth, topCardHeight);

        // ================= BOTTOM: ANALYTICS =================
        int analyticsY = 170 + topCardHeight + cardSpacing + 20;
        int analyticsHeight = Math.max(h - analyticsY - padding, 250);
        analyticsCard.setBounds(padding, analyticsY, w - (padding * 2), analyticsHeight);

        // ================= CHART INSIDE ANALYTICS (MAXIMIZED) =================
        if (chart != null) {
            int chartY = 50;
            int chartHeight = analyticsHeight - 95;
            int chartWidth = analyticsCard.getWidth() - 40;
            chart.setBounds(20, chartY, chartWidth, chartHeight);
        }

        // ================= REFRESH BUTTON AT BOTTOM =================
        JButton refreshBtn = null;
        for (Component comp : analyticsCard.getComponents()) {
            if (comp instanceof JButton && ((JButton) comp).getText().contains("Refresh")) {
                refreshBtn = (JButton) comp;
                break;
            }
        }
        if (refreshBtn != null) {
            int btnY = analyticsHeight - 40;
            refreshBtn.setBounds(20, btnY, 130, 35);
        }
    }

    
    private JPanel card() {
        JPanel p = new JPanel(null);
        p.setBackground(new Color(17, 24, 39));
        p.setBorder(BorderFactory.createLineBorder(new Color(30, 41, 59)));
        return p;
    }

    private JLabel cardTitle(String text) {
        JLabel l = new JLabel(text);
        l.setBounds(20, 15, 200, 20);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 16));
        return l;
    }

    private JPanel kpiCard(String title, String value, int x) {
        JPanel card = new JPanel(null);
        card.setBackground(new Color(17, 24, 39));
        card.setBorder(BorderFactory.createLineBorder(new Color(30, 41, 59)));
        card.setBounds(x, 90, 160, 70);

        JLabel label = new JLabel(title);
        label.setBounds(10, 8, 140, 18);
        label.setForeground(new Color(148, 163, 184));
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        card.add(label);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setBounds(10, 28, 140, 30);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        card.add(valueLabel);

        return card;
    }

    private JButton moodBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(30, 41, 59));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    
    class BarChart extends JPanel {

        private int[] anim = new int[4];

        public BarChart() {
            javax.swing.Timer t = new javax.swing.Timer(15, e -> update());
            t.start();
        }

        private void update() {

            Map<String, Integer> data = mooddata.getMoodStats();
            String[] keys = {"Happy", "Neutral", "Sad", "Stressed"};

            for (int i = 0; i < keys.length; i++) {

                int value = data.getOrDefault(keys[i], 0);
                int target = value * 20;

                if (anim[i] < target) anim[i] += 4;
                else if (anim[i] > target) anim[i] -= 4;
            }

            repaint();
        }

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            String[] labels = {"Happy", "Neutral", "Sad", "Stressed"};

            Color[] colors = {
                    new Color(34, 197, 94),
                    new Color(56, 189, 248),
                    new Color(250, 204, 21),
                    new Color(239, 68, 68)
            };

            Color[] shadowColors = {
                    new Color(34, 197, 94, 80),
                    new Color(56, 189, 248, 80),
                    new Color(250, 204, 21, 80),
                    new Color(239, 68, 68, 80)
            };

            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;
            int spacing = 120;
            int baseY = centerY + 40;

            for (int i = 0; i < labels.length; i++) {

                int x = centerX - (spacing * 3 / 2) + (i * spacing);

                // ================= SHADOW =================
                g2.setColor(shadowColors[i]);
                g2.fillRoundRect(x - 35, baseY - 130, 70, 130, 15, 15);

                // ================= BAR =================
                g2.setColor(colors[i]);
                g2.fillRoundRect(x - 35, baseY - anim[i], 70, anim[i], 15, 15);

                // ================= BORDER =================
                g2.setStroke(new java.awt.BasicStroke(2));
                g2.setColor(new Color(255, 255, 255, 50));
                g2.drawRoundRect(x - 35, baseY - anim[i], 70, anim[i], 15, 15);

                // ================= LABEL =================
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int labelWidth = fm.stringWidth(labels[i]);
                g2.drawString(labels[i], x - labelWidth / 2, baseY + 25);

                // ================= VALUE =================
                int value = (int) Math.round(anim[i] / 20.0);
                String valueStr = String.valueOf(value);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                int valueWidth = fm.stringWidth(valueStr);
                g2.setColor(colors[i]);
                g2.drawString(valueStr, x - valueWidth / 2, baseY - anim[i] - 10);
            }
        }
    }
}
