import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONObject;

public class MainUI extends JFrame {
    private JButton nextButton;
    private ButtonGroup projectGroup;
    private Map<JRadioButton, String> radioMap;
    private JPanel projectPanel;
    private long lastShortcutTime = 0;

    //  Cool Color Palette
    //private static final Color BG_COLOR     = new Color(11, 49, 56);          // Dark Teal / Deep Cyan
    private static final Color BG_COLOR     = new Color(12, 22, 24); 
    private static final Color CARD_BG     = new Color  (25,50,60);             // (11,37,69); //(141, 169, 196) 
    //private static final Color CARD_BG      = new Color(14, 138, 162);        // Medium Cyan / Teal Blue
    private static final Color HOVER        = new Color(180, 197, 228);         // Light Periwinkle / Soft Blue
    private static final Color TEXT_COLOR   = new Color(46, 46, 58);            // Charcoal / Dark Slate
    private static final Color TEXT_COLOR2  = new Color(242, 244, 243);         // Off-White / Light Gray


    public MainUI() {
       KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
    if (e.getID() == KeyEvent.KEY_PRESSED &&
        e.isControlDown() && e.isShiftDown() &&
        e.getKeyCode() == KeyEvent.VK_B) {

        long now = System.currentTimeMillis();
        if (now - lastShortcutTime > 1000) { // 1 second delay
            lastShortcutTime = now;

            SwingUtilities.invokeLater(() -> {
                new EasterEggFrame().setVisible(true);
            });
        }
    }
    return false;
});

        // Global font style
        UIManager.put("Label.font", new Font("Times New Roman", Font.PLAIN, 16));
        UIManager.put("Button.font", new Font("Times New Roman", Font.BOLD, 16));
        UIManager.put("RadioButton.font", new Font("Times New Roman", Font.PLAIN, 16));

        setTitle("Beam Infotech JIG");
        setSize(1600, 950);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
addWindowListener(new WindowAdapter() {
    @Override
    public void windowClosing(WindowEvent e) {
        int result = JOptionPane.showConfirmDialog(
            MainUI.this,
            "Are you sure you want to exit the application?",
            "Exit Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            System.exit(0);  // ⛔ Force quit all processes, loops, threads
        }
    }
});

        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        // 🔧 Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_COLOR);
        topBar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JButton refreshButton = new JButton("\u21BB");  // ↻
        JButton settingsButton = new JButton("\u2699"); // ⚙
        styleIconButton(refreshButton, "Refresh");
        styleIconButton(settingsButton, "Settings");

        refreshButton.addActionListener(e -> reloadProjectList());
        settingsButton.addActionListener(e -> showAdminLogin());

        JLabel heading = new JLabel("Beam Infotech JIG", JLabel.CENTER);
        heading.setFont(new Font("Times New Roman", Font.BOLD, 24));
        heading.setForeground(TEXT_COLOR2);
        heading.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        topBar.add(refreshButton, BorderLayout.WEST);
        topBar.add(heading, BorderLayout.CENTER);
        topBar.add(settingsButton, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);  

        // 📋 Project Panel
        projectPanel = new JPanel();
        projectPanel.setLayout(new BoxLayout(projectPanel, BoxLayout.Y_AXIS));
        projectPanel.setBackground(CARD_BG);
        projectPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BG_COLOR, 3),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        JScrollPane scrollPane = new JScrollPane(projectPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        scrollPane.getViewport().setBackground(BG_COLOR); // scroll bg

        add(scrollPane, BorderLayout.CENTER);

       // Bottom Panel
JPanel bottomPanel = new JPanel(new BorderLayout());
bottomPanel.setBackground(TEXT_COLOR2);
bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

// Next Button
nextButton = new JButton("Next \u2192");
nextButton.setToolTipText("Click here to proceed");// → arrow symbol
nextButton.setEnabled(false);
styleActionButton(nextButton);
nextButton.addActionListener(e -> openSelectedProject());
bottomPanel.add(nextButton, BorderLayout.EAST);
getRootPane().setDefaultButton(nextButton);


// Footer Label (Centered)
JLabel footerLabel = new JLabel("© Product of Beam Infotech | Made by R&D Team", JLabel.CENTER);
footerLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
footerLabel.setForeground(new Color(100, 100, 100)); // Gray color for the footer text

// Add footer label to the bottomPanel (centered)
bottomPanel.add(footerLabel, BorderLayout.CENTER);

// Add bottomPanel to the main panel (if needed)
add(bottomPanel, BorderLayout.SOUTH);


        loadProjects();
        setVisible(true);
    }
    

    private void styleIconButton(JButton button, String tooltip) {
        button.setFont(new Font("Segoe UI Symbol", Font.BOLD, 26));
        button.setPreferredSize(new Dimension(70, 40));
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setToolTipText(tooltip);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setForeground(TEXT_COLOR2);

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setForeground(HOVER);
            }
            public void mouseExited(MouseEvent e) {
                button.setForeground(TEXT_COLOR2);
            }
        });
    }
    
   private void styleActionButton(JButton button) {
    // Base button styles
    button.setBackground(BG_COLOR);  // Base background color (Primary accent color)
    button.setForeground(TEXT_COLOR2);  // Text color
    button.setFocusPainted(false);
    button.setFont(new Font("Segoe UI", Font.BOLD, 16));  // Bold font for prominence
    button.setPreferredSize(new Dimension(120, 50));  // Larger button for better visibility
    button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BG_COLOR.darker(), 2),  // Darker border for depth
            BorderFactory.createEmptyBorder(10, 20, 10, 20)  // Padding around the button
    ));

    // Shadow effect and smooth hover transition
    button.setBorderPainted(true);

    // Cursor effect
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    // Add smooth hover effect with gradient
    button.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            // On hover: lighter background and subtle shadow for depth
            button.setBackground(BG_COLOR.brighter());  // Brighter version of BG_COLOR on hover
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BG_COLOR.brighter(), 2),  // Lighter border
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
            ));
            button.setOpaque(true);
        }

        @Override
        public void mouseExited(MouseEvent e) {
            // On exit: revert back to the normal state
            button.setBackground(BG_COLOR);  // Reset to original background
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BG_COLOR.darker(), 2),  // Darker border
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
            ));
            button.setOpaque(true);
        }
    });

    // Adding subtle gradient for modern appearance
    button.setContentAreaFilled(true);
    button.setOpaque(true);
}


    private void showAdminLogin() {
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.add(new JLabel("Username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Admin Login", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());

            if ("".equals(username) && "".equals(password)) {
                new ProjectManagerUI();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!");
            }
        }
    }

    public void reloadProjectList() {
        projectPanel.removeAll();
        projectGroup = new ButtonGroup();
        radioMap = new LinkedHashMap<>();

        List<String> projects = ProjectManager.getProjects();
        for (String name : projects) {
            JRadioButton rb = new JRadioButton(name);
            rb.setFont(new Font("Times New Roman", Font.BOLD, 20));
            rb.setAlignmentX(Component.LEFT_ALIGNMENT);
            rb.setBackground(CARD_BG);
            rb.setFocusPainted(false);
            rb.setForeground(TEXT_COLOR2);
            rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            rb.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(BG_COLOR),
    BorderFactory.createEmptyBorder(15, 20, 15, 15) // More padding inside
));

            

            rb.addActionListener(e -> nextButton.setEnabled(true));
            projectGroup.add(rb);
            projectPanel.add(Box.createVerticalStrut(15));
            projectPanel.add(rb);
            radioMap.put(rb, name);
        }

        projectPanel.revalidate();
        projectPanel.repaint();
        nextButton.setEnabled(false);
    }

    private void loadProjects() {
        reloadProjectList(); // Initial load
        
    }

    private void openSelectedProject() {
        String selectedProject = null;
        for (Map.Entry<JRadioButton, String> entry : radioMap.entrySet()) {
            if (entry.getKey().isSelected()) {
                selectedProject = entry.getValue();
                break;
            }
        }

        if (selectedProject == null) {
            JOptionPane.showMessageDialog(this, "Please select a project.");
            return;
        }

        JSONObject projectData = ProjectManager.loadProject(selectedProject);
        if (projectData == null) {
            JOptionPane.showMessageDialog(this, "Failed to load project data.");
            return;
        }

        JFrame userFrame = new JFrame("User Interface - " + selectedProject);
        userFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        userFrame.setSize(1650, 1000);
        userFrame.setLocationRelativeTo(this);
        userFrame.setContentPane(new UserProjectUI(selectedProject));
        userFrame.setVisible(true);
        
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainUI::new);
    }
}
