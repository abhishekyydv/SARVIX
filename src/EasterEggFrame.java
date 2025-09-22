import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.net.URL;

public class EasterEggFrame extends JFrame {
    public EasterEggFrame() {
        setTitle("Easter Egg 🎉");
        // Get screen dimensions
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize);
        setLocation(0, 0);

        setUndecorated(true); // Optional: remove window border for a clean look
        setAlwaysOnTop(true); // Keeps window above others
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JEditorPane editorPane = new JEditorPane();
        editorPane.setEditable(false);

        try {
            File file = new File("D:/Abhishekyydv/Basics/UniversalBuckConverter/src/resources/easteregg.html");
            if (file.exists()) {
                editorPane.setPage(file.toURI().toURL());
            } else {
                editorPane.setContentType("text/html");
                editorPane.setText("<html><body><h2>File not found!</h2></body></html>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            editorPane.setContentType("text/html");
            editorPane.setText("<html><body><h2>Error loading the Easter Egg</h2></body></html>");
        }

        JScrollPane scrollPane = new JScrollPane(editorPane);
        setContentPane(scrollPane);

        // 🛑 Mouse click outside = close this window
        addClickOutsideToClose();

        // Allow Esc key to close the Easter Egg window
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // ✅ NEW FEATURE: Ctrl + Shift + D opens deep secret frame
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK),
                "openDeepSecret"
        );

        getRootPane().getActionMap().put("openDeepSecret", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setAlwaysOnTop(false); // 👉 Temporarily remove always-on-top

new JFrame() {{
    setTitle("🔐 Engineering Secrets");
    setSize(900, 600);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    JEditorPane deepEditor = new JEditorPane();
    deepEditor.setEditable(false);

    try {
        File deepFile = new File("D:/Abhishekyydv/Basics/UniversalBuckConverter/src/resources/deep_secret.html");
        if (deepFile.exists()) {
            deepEditor.setPage(deepFile.toURI().toURL());
        } else {
            deepEditor.setContentType("text/html");
            deepEditor.setText("<html><body><h2>Deep secrets file not found.</h2></body></html>");
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        deepEditor.setContentType("text/html");
        deepEditor.setText("<html><body><h2>Error loading deep secret page.</h2></body></html>");
    }

    JScrollPane deepScrollPane = new JScrollPane(deepEditor);
    setContentPane(deepScrollPane);

    getRootPane().registerKeyboardAction(
            evt -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
    );

    setVisible(true);
    toFront();           // 👈 Force focus
    requestFocus();      // 👈 Optional: grab keyboard input
}};

            }
        });

        setVisible(true);
    }

    private void addClickOutsideToClose() {
        // Use AWT's global event listener
        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            public void eventDispatched(AWTEvent event) {
                if (event instanceof MouseEvent mouseEvent) {
                    if (mouseEvent.getID() == MouseEvent.MOUSE_PRESSED) {
                        Component source = SwingUtilities.getWindowAncestor(mouseEvent.getComponent());
                        if (source != EasterEggFrame.this) {
                            dispose(); // Close this window
                            Toolkit.getDefaultToolkit().removeAWTEventListener(this);
                        }
                    }
                }
            }
        }, AWTEvent.MOUSE_EVENT_MASK);
    }
}
