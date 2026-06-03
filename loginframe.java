import javax.swing.*;
import java.awt.*;
 
public class loginframe extends JFrame {
 
    private JPanel card;
 
    public loginframe() {
 
        setTitle("Mental Wellness Tracker");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
 
        
        BackgroundPanel bg = new BackgroundPanel();
        bg.setLayout(null);
        setContentPane(bg);
 
        
        card = new JPanel();
        card.setLayout(null);
        card.setBackground(new Color(17, 24, 39, 220));
        bg.add(card);
 
        
        JLabel title = new JLabel("Create Your Profile");
        title.setBounds(80, 20, 300, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        card.add(title);
 
        JLabel subtitle = new JLabel("Start your mental wellness journey today");
        subtitle.setBounds(55, 52, 320, 20);
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        card.add(subtitle);
 
        // ================= INPUTS =================
        JTextField nameField = field("Name");
        nameField.setBounds(60, 90, 280, 38);
        card.add(nameField);
 
        JTextField ageField = field("Age");
        ageField.setBounds(60, 140, 280, 38);
        card.add(ageField);
 
        JTextField emailField = field("Email");
        emailField.setBounds(60, 190, 280, 38);
        card.add(emailField);
 
        // ================= PASSWORD FIELD =================
        JPasswordField passwordField = new JPasswordField("Password");
        passwordField.setEchoChar((char) 0); // show placeholder text first
        passwordField.setForeground(new Color(148, 163, 184));
        passwordField.setBackground(new Color(31, 41, 55));
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(55, 65, 81), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        passwordField.setBounds(60, 240, 280, 38);
        card.add(passwordField);
 
        // Password placeholder behavior
        passwordField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (String.valueOf(passwordField.getPassword()).equals("Password")) {
                    passwordField.setText("");
                    passwordField.setEchoChar('●'); // hide characters when typing
                    passwordField.setForeground(Color.WHITE);
                }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (String.valueOf(passwordField.getPassword()).isEmpty()) {
                    passwordField.setEchoChar((char) 0); // show placeholder text
                    passwordField.setText("Password");
                    passwordField.setForeground(new Color(148, 163, 184));
                }
            }
        });
 
        // (show/hide password removed)
 
        // ================= BUTTON =================
        JButton startBtn = new JButton("Get Started");
        startBtn.setBounds(60, 318, 280, 42);
        startBtn.setFocusPainted(false);
        startBtn.setBackground(new Color(34, 197, 94));
        startBtn.setForeground(Color.WHITE);
        startBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(startBtn);
 
        // Hover effect
        startBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                startBtn.setBackground(new Color(22, 163, 74));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                startBtn.setBackground(new Color(34, 197, 94));
            }
        });
 
        // ================= ACTION WITH VALIDATION =================
        startBtn.addActionListener(e -> {
 
            String nameVal     = nameField.getText().trim();
            String ageVal      = ageField.getText().trim();
            String emailVal    = emailField.getText().trim();
            String passwordVal = String.valueOf(passwordField.getPassword()).trim();
 
            // --- Validate Name ---
            if (nameVal.isEmpty() || nameVal.equals("Name")) {
                JOptionPane.showMessageDialog(this,
                    "Please enter your name.",
                    "Missing Name", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
            // --- Validate Age ---
            if (ageVal.isEmpty() || ageVal.equals("Age")) {
                JOptionPane.showMessageDialog(this,
                    "Please enter your age.",
                    "Missing Age", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int ageInt = Integer.parseInt(ageVal);
                if (ageInt < 1 || ageInt > 120) {
                    JOptionPane.showMessageDialog(this,
                        "Please enter a valid age (1–120).",
                        "Invalid Age", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Age must be a number (e.g. 20).",
                    "Invalid Age", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
            // --- Validate Email ---
            if (emailVal.isEmpty() || emailVal.equals("Email") || !emailVal.contains("@")) {
                JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.",
                    "Invalid Email", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
            // --- Validate Password ---
            if (passwordVal.isEmpty() || passwordVal.equals("Password")) {
                JOptionPane.showMessageDialog(this,
                    "Please enter a password.",
                    "Missing Password", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (passwordVal.length() < 6) {
                JOptionPane.showMessageDialog(this,
                    "Password must be at least 6 characters.",
                    "Weak Password", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
            // --- All valid, proceed ---
            try {
                user u = logincontroller.login(nameVal, ageVal, emailVal);
                // Persist user data (append to user_data.txt)
                userdata.saveUser(u, passwordVal);
                new mainframe(u);
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
 
        // ================= CENTER CARD ON RESIZE =================
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = getWidth();
                int h = getHeight();
                card.setBounds((w - 400) / 2, (h - 400) / 2, 400, 400);
            }
        });
 
        // Center card on initial load
        card.setBounds((900 - 400) / 2, (620 - 400) / 2, 400, 400);
 
        setVisible(true);
    }
 
    // ================= FIELD HELPER =================
    private JTextField field(String placeholder) {
        JTextField f = new JTextField(placeholder);
        f.setForeground(new Color(148, 163, 184));
        f.setBackground(new Color(31, 41, 55));
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(55, 65, 81), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
 
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (f.getText().equals(placeholder)) {
                    f.setText("");
                    f.setForeground(Color.WHITE);
                }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (f.getText().isEmpty()) {
                    f.setText(placeholder);
                    f.setForeground(new Color(148, 163, 184));
                }
            }
        });
 
        return f;
    }
 
    // ================= BACKGROUND PANEL =================
    class BackgroundPanel extends JPanel {
        Image bg = new ImageIcon("mentalwellnesspic.png").getImage();
 
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
 
    public static void main(String[] args) {
        new loginframe();
    }
}
