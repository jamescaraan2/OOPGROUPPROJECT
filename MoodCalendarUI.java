import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import javax.swing.*;

public class MoodCalendarUI extends JPanel {

    private HashMap<String, String> moodMap = new HashMap<>();

    String[] moods = {"😊", "😐", "😭", "😡", "😍"};

    JComboBox<String> monthBox;
    JComboBox<Integer> yearBox;

    JPanel calendarPanel;
    JPanel graphPanel;

    JLabel title;
    JLabel graphTitle;

    private transient Image backgroundImage;

    public MoodCalendarUI() {

        setLayout(new BorderLayout());

        
        backgroundImage = Toolkit.getDefaultToolkit()
                .getImage("application idea.png");

        
        JPanel mainPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR
                );

                g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);

                g2.setColor(new Color(0, 0, 0, 100));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        mainPanel.setLayout(null);

        // ================= TITLE =================
        title = new JLabel("Mood Calendar");
        title.setFont(new Font("Comic Sans MS", Font.BOLD, 38));
        title.setForeground(Color.WHITE);
        mainPanel.add(title);

        // ================= MONTHS =================
        String[] months = {
                "January","February","March","April","May","June",
                "July","August","September","October","November","December"
        };

        monthBox = new JComboBox<>(months);
        monthBox.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(monthBox);

        // ================= YEARS =================
        Integer[] years = {2024, 2025, 2026, 2027, 2028};

        yearBox = new JComboBox<>(years);
        yearBox.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(yearBox);

        LocalDate now = LocalDate.now();
        monthBox.setSelectedIndex(now.getMonthValue() - 1);
        yearBox.setSelectedItem(now.getYear());

        // ================= CALENDAR =================
        calendarPanel = new JPanel(new GridLayout(0, 7, 5, 5));
        calendarPanel.setOpaque(false);
        mainPanel.add(calendarPanel);

        // ================= GRAPH TITLE =================
        graphTitle = new JLabel("Monthly Graph");
        graphTitle.setFont(new Font("Comic Sans MS", Font.BOLD, 28));
        graphTitle.setForeground(Color.WHITE);
        mainPanel.add(graphTitle);

        // ================= GRAPH PANEL =================
        graphPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(255,255,255,180));
                g2.fillRoundRect(15, 15, getWidth()-30, getHeight()-30, 40, 30);

                g2.setColor(new Color(140, 100, 180));
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(15, 15, getWidth()-30, getHeight()-30, 40, 30);

                int happy=0, neutral=0, sad=0, angry=0, love=0;

                for (String mood : moodMap.values()) {
                    switch (mood) {
                        case "😊": happy++; break;
                        case "😐": neutral++; break;
                        case "😭": sad++; break;
                        case "😡": angry++; break;
                        case "😍": love++; break;
                    }
                }

                int[] values = {happy, neutral, sad, angry, love};

                Color[] colors = {
                        new Color(255,223,0),
                        new Color(100,149,237),
                        new Color(255,99,71),
                        new Color(255,140,0),
                        new Color(255,105,180)
                };

                String[] emojis = {"😊","😐","😭","😡","😍"};

                int maxValue = 0;
                for (int v : values) {
                    if (v > maxValue) maxValue = v;
                }

                int chartHeight = getHeight() - 120;
                int baseY = getHeight() - 40;

                int x = 80;

                for (int i = 0; i < values.length; i++) {

                    int barHeight = 0;

                    if (maxValue != 0) {
                        barHeight = (int) ((values[i] / (double) maxValue) * chartHeight);
                    }

                    g2.setColor(colors[i]);
                    g2.fillRoundRect(x, baseY - barHeight, 40, barHeight, 20, 20);

                    g2.setColor(Color.BLACK);
                    g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 25));
                    g2.drawString(emojis[i], x + 5, baseY);

                    x += 60;
                }
            }
        };

        graphPanel.setOpaque(false);
        mainPanel.add(graphPanel);

        add(mainPanel, BorderLayout.CENTER);

        // ================= DATA =================
        generateCalendar(graphPanel);

        ActionListener refresh = e -> generateCalendar(graphPanel);
        monthBox.addActionListener(refresh);
        yearBox.addActionListener(refresh);

        // ================= RESIZE FIX =================
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateLayout();
            }
        });

        updateLayout();
    }

    // ================= LAYOUT =================
    private void updateLayout() {

        int w = getWidth();
        int h = getHeight();

        title.setBounds(w / 2 - 120, 20, 400, 50);

        monthBox.setBounds((int)(w * 0.05), 100, 180, 35);
        yearBox.setBounds((int)(w * 0.22), 100, 120, 35);

        calendarPanel.setBounds(
                (int)(w * 0.05),
                170,
                (int)(w * 0.6),
                h - 250
        );

        graphTitle.setBounds(
                (int)(w * 0.7),
                150,
                250,
                40
        );

        graphPanel.setBounds(
                (int)(w * 0.7),
                200,
                (int)(w * 0.25),
                (int)(h * 0.5)
        );
    }

    // ================= CALENDAR =================
    private void generateCalendar(JPanel graphPanel) {

        calendarPanel.removeAll();

        int month = monthBox.getSelectedIndex() + 1;
        int year = (Integer) yearBox.getSelectedItem();

        YearMonth ym = YearMonth.of(year, month);
        int days = ym.lengthOfMonth();

        LocalDate first = LocalDate.of(year, month, 1);
        int start = first.getDayOfWeek().getValue();

        String[] daysName = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};

        for (String d : daysName) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setForeground(Color.WHITE);
            calendarPanel.add(l);
        }

        for (int i = 1; i < start; i++) {
            calendarPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= days; day++) {

            int currentDay = day;

            JPanel box = new JPanel(new BorderLayout());
            box.setBackground(new Color(255,255,255,210));

            JLabel moodLabel = new JLabel("", SwingConstants.CENTER);
            moodLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

            JLabel dayLabel = new JLabel(String.valueOf(day), SwingConstants.RIGHT);

            String key = year + "-" + month + "-" + day;

            if (moodMap.containsKey(key)) {
                moodLabel.setText(moodMap.get(key));
            }

            box.add(moodLabel, BorderLayout.CENTER);
            box.add(dayLabel, BorderLayout.SOUTH);

            box.addMouseListener(new MouseAdapter() {

                public void mouseClicked(MouseEvent e) {

                    String mood = (String) JOptionPane.showInputDialog(
                            null,
                            "Select mood for Day " + currentDay,
                            "Mood",
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            moods,
                            moods[0]
                    );

                    if (mood != null) {
                        moodLabel.setText(mood);
                        moodMap.put(key, mood);
                        graphPanel.repaint();
                    }
                }
            });

            calendarPanel.add(box);
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }
}
