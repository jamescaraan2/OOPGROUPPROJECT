import javax.swing.*;
import java.awt.*;

public class mainframe extends JFrame {

    private JPanel content;

    public mainframe(user u) {

        setTitle("Mental Wellness App");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(17, 24, 39));
        sidebar.setLayout(null);

        JLabel logo = new JLabel("WELLNESS");
        logo.setForeground(Color.WHITE);
        logo.setBounds(20, 20, 200, 30);
        logo.setFont(new Font("SansSerif", Font.BOLD, 18));
        sidebar.add(logo);

        JButton dashBtn = navBtn("Dashboard", 20, 80);
        JButton moodBtn = navBtn("Mood", 20, 130);
        JButton journalBtn = navBtn("Journal", 20, 180);
        JButton calendarBtn = navBtn("Mood Calendar", 20, 230);

        sidebar.add(dashBtn);
        sidebar.add(moodBtn);
        sidebar.add(journalBtn);
        sidebar.add(calendarBtn);

        add(sidebar, BorderLayout.WEST);

        // ================= CONTENT AREA =================
        content = new BackgroundPanel();
        content.setLayout(new BorderLayout());

        add(content, BorderLayout.CENTER);

        // ================= DEFAULT SCREEN =================
        setPanel(new DashboardPanel(u));

        // ================= NAVIGATION =================
        dashBtn.addActionListener(e -> setPanel(new DashboardPanel(u)));
        moodBtn.addActionListener(e -> setPanel(new UserMood()));
        journalBtn.addActionListener(e -> setPanel(new JournalPanel()));
        calendarBtn.addActionListener(e -> setPanel(new MoodCalendarUI()));

        setVisible(true);
    }

    // ================= SWITCH PANEL =================
    private void setPanel(JPanel panel) {

        content.removeAll();

        content.setLayout(new BorderLayout());

        content.add(panel, BorderLayout.CENTER);

        content.revalidate();

        content.repaint();
    }

    // ================= NAV BUTTON =================
    private JButton navBtn(String text, int x, int y) {

        JButton b = new JButton(text);

        b.setBounds(x, y, 180, 40);

        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBackground(new Color(31, 41, 55));
        b.setForeground(Color.WHITE);

        b.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(55, 65, 81));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(31, 41, 55));
            }
        });

        return b;
    }

    // ================= BACKGROUND PANEL =================
    class BackgroundPanel extends JPanel {

        Image bg = new ImageIcon("mentalwellnesspic.png").getImage();

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);

            g.setColor(new Color(0, 0, 0, 140));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
