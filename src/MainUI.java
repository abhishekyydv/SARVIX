import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import static javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE;
import org.json.JSONObject;
import com.formdev.flatlaf.FlatLightLaf;



public class MainUI extends JFrame {

    private JButton nextButton;
    private ButtonGroup projectGroup;
    private Map<JRadioButton, String> radioMap;
    private JPanel projectPanel;
    private JPanel headerRow;
    private JPanel centerContainer;
    private long lastShortcutTime = 0;
    private CardLayout cardLayout;
private JPanel mainContainer;

    //  LIGHT THEME COLORS
    private static final Color BG = new Color(245, 247, 250);
    private static final Color CARD = Color.WHITE;
    private static final Color PRIMARY = new Color(99, 102, 241);   // Indigo
    private static final Color ACCENT = new Color(236, 72, 153);    // Pink
    private static final Color TEXT = new Color(40, 40, 40);
    private static final Color SUBTEXT = new Color(120, 120, 120);

    public MainUI() {

        //  SAME SHORTCUT (UNCHANGED)
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED &&
                    e.isControlDown() && e.isShiftDown() &&
                    e.getKeyCode() == KeyEvent.VK_B) {

                long now = System.currentTimeMillis();
                if (now - lastShortcutTime > 1000) {
                    lastShortcutTime = now;
                    SwingUtilities.invokeLater(() -> new EasterEggFrame().setVisible(true));
                }
            }
            return false;
        });

        // MODERN FONT
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 15));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("RadioButton.font", new Font("Segoe UI", Font.PLAIN, 15));

        setTitle("SARVIX v1.1 RELEASED");
        setSize(1600, 950);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                int result = JOptionPane.showConfirmDialog(
                        MainUI.this,
                        "Exit application?",
                        "Confirm",
                        JOptionPane.YES_NO_OPTION
                );
                if (result == JOptionPane.YES_OPTION) System.exit(0);
            }
        });

        setLocationRelativeTo(null);

cardLayout = new CardLayout();
mainContainer = new JPanel(cardLayout);

getContentPane().setBackground(BG);

        // ================= TOP BAR =================
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,new Color(220,220,220)),
                BorderFactory.createEmptyBorder(18, 25, 18, 25)
        ));

        JButton refreshButton = createIconButton("⟳");
        JButton settingsButton = createIconButton("👤");

        // SAME LOGIC
        refreshButton.addActionListener(e -> reloadProjectList());
        settingsButton.addActionListener(e -> showAdminLogin());

        JLabel heading = new JLabel("", JLabel.CENTER);
        heading.setFont(new Font("Times New Roman", Font.BOLD, 30));
        heading.setForeground(PRIMARY);

        // ===== LEFT LOGO PANEL =====d
JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
leftPanel.setOpaque(false);

// ===== BIG SARVIX LOGO =====
ImageIcon sarvixIcon = new ImageIcon(
    getClass().getResource("/resources/xyz.png")
);
Image sarvixImg = sarvixIcon.getImage().getScaledInstance(190, 48, Image.SCALE_SMOOTH);

JLabel logoLabel = new JLabel(new ImageIcon(sarvixImg));

leftPanel.add(logoLabel);

// ===== RIGHT BUTTON PANEL =====
JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
rightPanel.setOpaque(false);

rightPanel.add(refreshButton);
rightPanel.add(settingsButton);

// ===== ADD TO TOPBAR =====
topBar.add(leftPanel, BorderLayout.WEST);
topBar.add(heading, BorderLayout.CENTER);
topBar.add(rightPanel, BorderLayout.EAST);

        JPanel homePanel = new JPanel(new BorderLayout());
        //add(topBar, BorderLayout.NORTH);

        // ================= CENTER =================
        centerContainer = new JPanel(new BorderLayout());
        centerContainer.setBackground(BG);
        centerContainer.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));
        
        // ================= SIMPLE WELCOME TEXT =================

JPanel welcomeTextPanel = new JPanel();
welcomeTextPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
welcomeTextPanel.setLayout(new BoxLayout(welcomeTextPanel, BoxLayout.Y_AXIS));
welcomeTextPanel.setBackground(BG);
welcomeTextPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
welcomeTextPanel.setBorder(BorderFactory.createEmptyBorder(0, 5, 18, 5));

JLabel welcomeTitle = new JLabel(
    "<html>" +
    "<span style='color:#6366F1;'>Welcome to </span>" +
    "<span style='color:#EC4899;'>SARVIX</span>" +
    "</html>"
);

welcomeTitle.setFont(new Font("Colonna MT", Font.BOLD, 34));
welcomeTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
welcomeTitle.setHorizontalAlignment(SwingConstants.LEFT);

JLabel welcomeSub = new JLabel("Choose a project. Test smarter. Build better");

welcomeSub.setFont(new Font("Rockwell", Font.PLAIN, 16));
welcomeSub.setForeground(SUBTEXT);
welcomeSub.setAlignmentX(Component.LEFT_ALIGNMENT);
welcomeSub.setHorizontalAlignment(SwingConstants.LEFT);
// ADD TO PANEL
welcomeTextPanel.add(welcomeTitle);
welcomeTextPanel.add(Box.createVerticalStrut(6));
welcomeTextPanel.add(welcomeSub);

        headerRow = new JPanel(new BorderLayout());
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        headerRow.setBackground(CARD);
        headerRow.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel nameHeader = new JLabel("Project Name");
        nameHeader.setForeground(SUBTEXT);

        JLabel lampHeader = new JLabel("No. of Lamps");
        lampHeader.setForeground(SUBTEXT);

        headerRow.add(nameHeader, BorderLayout.WEST);
        headerRow.add(lampHeader, BorderLayout.EAST);

        JPanel topCenterPanel = new JPanel();
        topCenterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
topCenterPanel.setLayout(new BoxLayout(topCenterPanel, BoxLayout.Y_AXIS));
topCenterPanel.setBackground(BG);


topCenterPanel.add(welcomeTextPanel);
topCenterPanel.add(Box.createVerticalStrut(18));
topCenterPanel.add(headerRow);

centerContainer.add(topCenterPanel, BorderLayout.NORTH);
        

        projectPanel = new JPanel();
        projectPanel.setLayout(new BoxLayout(projectPanel, BoxLayout.Y_AXIS));
        projectPanel.setBackground(BG);

        JScrollPane scrollPane = new JScrollPane(projectPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG);

        centerContainer.add(scrollPane, BorderLayout.CENTER);
       // add(centerContainer, BorderLayout.CENTER);

        // ================= BOTTOM =================
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(CARD);
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1,0,0,0,new Color(220,220,220)),
        BorderFactory.createEmptyBorder(20, 30, 20, 30)   // height + padding increase
));

        nextButton = createPrimaryButton("Next →");
        nextButton.setEnabled(false);
        nextButton.addActionListener(e -> openSelectedProject());

        JLabel footer = new JLabel("A Product of © Beam Infotech Pvt. Ltd.", JLabel.CENTER);
       footer.setFont(new Font("Rockwell", Font.PLAIN, 16));
        footer.setForeground(SUBTEXT);

        // ===== LEFT LOGO =====
ImageIcon beamIcon = new ImageIcon(
    getClass().getResource("/resources/beaminfo.png")
);
Image beamImg = beamIcon.getImage().getScaledInstance(160, 30, Image.SCALE_SMOOTH);

JLabel beamLogo = new JLabel(new ImageIcon(beamImg));

// ===== ADD COMPONENTS =====
bottomPanel.add(beamLogo, BorderLayout.WEST);
bottomPanel.add(footer, BorderLayout.CENTER);
bottomPanel.add(nextButton, BorderLayout.EAST);

       // add(bottomPanel, BorderLayout.SOUTH);
       homePanel.add(topBar, BorderLayout.NORTH);
homePanel.add(centerContainer, BorderLayout.CENTER);
homePanel.add(bottomPanel, BorderLayout.SOUTH);

mainContainer.add(homePanel, "HOME");

add(mainContainer);

        loadProjects();
        setVisible(true);
    }

    //  CLEAN ICON BUTTON (NO BACKGROUND BUG)
    private JButton createIconButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 30));
        btn.setForeground(TEXT);
        btn.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        btn.setContentAreaFilled(false);   // FIXED
        btn.setFocusPainted(false);
        btn.setOpaque(false);              // FIXED
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(PRIMARY);
            }
            public void mouseExited(MouseEvent e) {
                btn.setForeground(TEXT);
            }
        });

        return btn;
    }

    //  PRIMARY BUTTON
    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(120, 55)); // width, height
btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
btn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(ACCENT);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(PRIMARY);
            }
        });

        return btn;
    }

    //  Admin login

    private void showAdminLogin() {
    JTextField userField = new JTextField(8);
    JPasswordField passField = new JPasswordField(8);

    char defaultEcho = passField.getEchoChar();

    JButton eyeBtn = new JButton("🐵");
    eyeBtn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 18));
    eyeBtn.setPreferredSize(new Dimension(50, 35));
    eyeBtn.setFocusable(false);

    eyeBtn.addActionListener(e -> {
        if (passField.getEchoChar() == '\u0000') {
            // currently visible → hide password
            passField.setEchoChar(defaultEcho);
            eyeBtn.setText("🙈"); // open eye
        } else {
            // currently hidden → show password
            passField.setEchoChar('\u0000');
            eyeBtn.setText("🐵"); // closed eye
        }
    });

    //  password panel (field + eye button)
    JPanel passPanel = new JPanel(new BorderLayout());
    passPanel.add(passField, BorderLayout.CENTER);
    passPanel.add(eyeBtn, BorderLayout.EAST);

    //  main panel (UPDATED layout)
    JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
    panel.add(new JLabel("Username:"));
    panel.add(userField);
    panel.add(new JLabel("Password:"));
    panel.add(passPanel); //  

    int result = JOptionPane.showConfirmDialog(
        this, panel, "Admin Login", JOptionPane.OK_CANCEL_OPTION
    );

    if (result == JOptionPane.OK_OPTION) {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
// hardcode the username and password here
        if ("R&D".equals(username) && "BeamR&D@5S".equals(password)) {        //R&D   BeamR&D@5S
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

        if (projects == null || projects.isEmpty()) {

            headerRow.setVisible(false);
            projectPanel.setLayout(new GridBagLayout());

           // JLabel noProjectLabel = new JLabel("No Projects Found");
          //  noProjectLabel.setForeground(TEXT);

            JButton addProjectBtn = createPrimaryButton("+ Add Project");
            addProjectBtn.setPreferredSize(new Dimension(200, 55));
            addProjectBtn.addActionListener(e -> showAdminLogin());

           // projectPanel.add(noProjectLabel);
            projectPanel.add(addProjectBtn);

            nextButton.setEnabled(false);

        } else {

            headerRow.setVisible(true);
            projectPanel.setLayout(new BoxLayout(projectPanel, BoxLayout.Y_AXIS));

            for (String name : projects) {

                JPanel card = new JPanel(new BorderLayout());
                card.setBackground(CARD);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(230,230,230)),
                        BorderFactory.createEmptyBorder(15, 20, 15, 20)
                ));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

                JRadioButton rb = new JRadioButton(name);
                rb.setBackground(CARD);
                rb.setForeground(TEXT);
                rb.setFocusPainted(false);

                rb.addActionListener(e -> nextButton.setEnabled(true));

                JSONObject projectData = ProjectManager.loadProject(name);
                int lampCount = (projectData != null && projectData.optJSONArray("tabs") != null)
                        ? projectData.optJSONArray("tabs").length() : 0;

                JLabel lamp = new JLabel(String.valueOf(lampCount));
                lamp.setForeground(SUBTEXT);

                card.add(rb, BorderLayout.WEST);
                card.add(lamp, BorderLayout.EAST);

                projectGroup.add(rb);
                projectPanel.add(Box.createVerticalStrut(10));
                projectPanel.add(card);

                radioMap.put(rb, name);
            }

            nextButton.setEnabled(false);
        }

        projectPanel.revalidate();
        projectPanel.repaint();
    }

    private void loadProjects() {
        reloadProjectList();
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

        UserProjectUI projectUI = new UserProjectUI(
                this,
                selectedProject);

mainContainer.add(
        projectUI,
        "PROJECT");

cardLayout.show(
        mainContainer,
        "PROJECT");
    }
    public void showHomePage()
{
    cardLayout.show(
            mainContainer,
            "HOME");
}
    public static void main(String[] args) {
         FlatLightLaf.setup();
        SwingUtilities.invokeLater(MainUI::new);
    }
}