import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class Mood {
    public String showResponse() {
        return "Thank you for sharing your feelings.";
    }
}

class HappyMood extends Mood {
    @Override
    public String showResponse() {
        return "That's wonderful! Keep spreading positivity! 😊";
    }
}

class SadMood extends Mood {
    @Override
    public String showResponse() {
        return "I'm sorry you're feeling sad. Take care of yourself ❤️";
    }
}

class OkayMood extends Mood {
    @Override
    public String showResponse() {
        return "Glad you're doing okay 🙂";
    }
}


public class UserMood extends JPanel implements ActionListener {
    
    private JLabel titleLabel, questionLabel;
    private JButton happyBtn, sadBtn, okayBtn;
    private JTextArea resultArea;
    private JPanel moodCard;
    
    public UserMood() {
        
        setLayout(null);
        setBackground(new Color(10, 14, 25));

        // ================= TITLE =================
        titleLabel = new JLabel("Mood Tracker");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel);

        // ================= SUBTITLE =================
        questionLabel = new JLabel("How are you feeling today?");
        questionLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        questionLabel.setForeground(new Color(148, 163, 184));
        add(questionLabel);

        // ================= MOOD CARD =================
        moodCard = new JPanel(null);
        moodCard.setBackground(new Color(17, 24, 39));
        moodCard.setBorder(BorderFactory.createLineBorder(new Color(30, 41, 59)));
        add(moodCard);

        // ================= MOOD BUTTONS =================
        happyBtn = moodButton("Happy 😊", new Color(34, 197, 94));
        sadBtn = moodButton("Sad 😢", new Color(239, 68, 68));
        okayBtn = moodButton("Okay 🙂", new Color(56, 189, 248));

        happyBtn.addActionListener(this);
        sadBtn.addActionListener(this);
        okayBtn.addActionListener(this);

        moodCard.add(happyBtn);
        moodCard.add(sadBtn);
        moodCard.add(okayBtn);

        // ================= RESULT AREA =================
        JLabel responseLabel = new JLabel("Your Response:");
        responseLabel.setForeground(Color.WHITE);
        responseLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        moodCard.add(responseLabel);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resultArea.setForeground(Color.WHITE);
        resultArea.setBackground(new Color(31, 41, 55));
        resultArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(null);
        moodCard.add(scrollPane);

        // ================= RESIZE HANDLER =================
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateLayout();
            }
        });

        updateLayout();
    }

    private void updateLayout() {
        int w = getWidth();
        int h = getHeight();

        // TITLE (top left)
        titleLabel.setBounds(40, 20, 400, 40);

        // SUBTITLE
        questionLabel.setBounds(40, 60, 400, 25);

        // MOOD CARD (responsive size)
        int cardW = (int)(w * 0.85);
        int cardH = (int)(h * 0.75);
        int cardX = (w - cardW) / 2;
        int cardY = (int)(h * 0.12);
        
        moodCard.setBounds(cardX, cardY, cardW, cardH);

        // MOOD BUTTONS (responsive positioning)
        int btnW = (int)((cardW - 90) / 3);
        int btnH = (int)(cardH * 0.25);
        int btnY = (int)(cardH * 0.05);
        int spacing = 30;

        happyBtn.setBounds(30, btnY, btnW, btnH);
        sadBtn.setBounds(30 + btnW + spacing, btnY, btnW, btnH);
        okayBtn.setBounds(30 + (btnW + spacing) * 2, btnY, btnW, btnH);

        // RESPONSE LABEL
        JLabel responseLabel = null;
        for (Component comp : moodCard.getComponents()) {
            if (comp instanceof JLabel && ((JLabel) comp).getText().equals("Your Response:")) {
                responseLabel = (JLabel) comp;
                break;
            }
        }
        if (responseLabel != null) {
            responseLabel.setBounds(30, btnY + btnH + 20, 200, 20);
        }

        // RESULT AREA (responsive)
        JScrollPane scrollPane = null;
        for (Component comp : moodCard.getComponents()) {
            if (comp instanceof JScrollPane) {
                scrollPane = (JScrollPane) comp;
                break;
            }
        }
        if (scrollPane != null) {
            int textAreaY = btnY + btnH + 50;
            int textAreaH = cardH - textAreaY - 30;
            scrollPane.setBounds(30, textAreaY, cardW - 60, textAreaH);
        }
    }

    private JButton moodButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(color.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(color);
            }
        });

        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Mood mood;

        if (e.getSource() == happyBtn) {
            mood = new HappyMood();
        } else if (e.getSource() == sadBtn) {
            mood = new SadMood();
        } else if (e.getSource() == okayBtn) {
            mood = new OkayMood();
        } else {
            mood = new Mood();
        }

        resultArea.setText(mood.showResponse());
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Mental Wellness Tracker");
        frame.setSize(650, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.add(new UserMood());
        frame.setVisible(true);
    }
}