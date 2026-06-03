import javax.swing.*;
import java.awt.*;

public class MoodPanel extends JPanel {

    public MoodPanel() {

        setLayout(null);
        setBackground(new Color(10, 14, 25));

        JLabel title = new JLabel("Mood Tracker");
        title.setBounds(30, 30, 300, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JButton happy = new JButton("Happy");
        happy.setBounds(30, 100, 120, 40);

        JButton sad = new JButton("Sad");
        sad.setBounds(160, 100, 120, 40);

        add(title);
        add(happy);
        add(sad);
    }
}
