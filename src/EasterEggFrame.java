import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL; // changed: remove File import

public class EasterEggFrame extends JFrame {

    public EasterEggFrame() {
        setTitle("Universal JIG");

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize);
        setLocationRelativeTo(null);

        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Use JTextPane (better than JEditorPane)
        JEditorPane editorPane = new JEditorPane();
        editorPane.setEditable(false);
        editorPane.setContentType("text/html");

        try {
            // Updated: load from resources inside JAR like help.html
            URL url = getClass().getResource("/resources/easteregg.html");
            if (url != null) {
                editorPane.setPage(url);
            } else {
                editorPane.setText("<h2 style='color:white'>File not found</h2>");
            }
        } catch (Exception e) {
            editorPane.setText("<h2 style='color:white'>Error loading page</h2>");
        }

        editorPane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);

        JScrollPane scrollPane = new JScrollPane(editorPane);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.BLACK);

        setContentPane(scrollPane);

        // ESC to close
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // Click anywhere to close
        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                dispose();
            }
        });

        setVisible(true);
    }
}