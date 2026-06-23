import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;
import org.json.JSONObject;
import jakarta.mail.Session;

public class ProjectManagerUI extends JFrame {
    private DefaultListModel<String> listModel;
    private JList<String> projectList;
    private JPanel reportsPanel;
    private JList<String> reportsProjectList;
    private JList<String> excelList;
    
    private JScrollPane scrollPane;
    private JTable previewTable;

    //private static final Color BG_COLOR = new Color(244, 246, 248); // Light gray
    private static final Color BG_COLOR  = new Color(12, 22, 24);
    private static final Color TOP_COLOR = new Color(244, 246, 248);
    private static final Color ACCENT = new Color(25, 118, 210);          // Blue
    private static final Color ACCENT_HOVER = new Color(21, 101, 192);    // Darker blue
    private static final Color TEXT_COLOR = new Color(33, 33, 33);        // Dark gray
    private static final Color BORDER_COLOR = new Color(209, 217, 230);   // Border gray
    
    private void showProjectsScreen()
{
    getContentPane().removeAll();

    reportsPanel =
            new JPanel(
                    new BorderLayout());

    reportsPanel.setBackground(BG_COLOR);

    JPanel topPanel =
            new JPanel(
                    new BorderLayout());

    topPanel.setBackground(BG_COLOR);

    JButton backBtn =
            createColoredButton(
                    "← Back",
                    new Color(33,150,243),
                    new Color(21,101,192));

    JLabel title =
            new JLabel(
                    "Sarvix Reports Center",
                    SwingConstants.CENTER);

    title.setForeground(Color.WHITE);

    title.setFont(
            new Font(
                    "Times New Roman",
                    Font.BOLD,
                    25));

    topPanel.add(
            backBtn,
            BorderLayout.WEST);

    topPanel.add(
            title,
            BorderLayout.CENTER);

    reportsPanel.add(
            topPanel,
            BorderLayout.NORTH);

    DefaultListModel<String> model =
            new DefaultListModel<>();

    for(String project :
            ProjectManager.getProjects())
    {
        model.addElement(project);
    }

    reportsProjectList =
            new JList<>(model);

    reportsProjectList.addMouseListener(
            new MouseAdapter()
    {
        @Override
        public void mouseClicked(
                MouseEvent e)
        {
            if(e.getClickCount()==2)
            {
                loadProjectReports(
                        reportsProjectList
                                .getSelectedValue());
            }
        }
    });

    reportsPanel.add(
            new JScrollPane(
                    reportsProjectList),
            BorderLayout.CENTER);

    add(reportsPanel);

    revalidate();
    repaint();

    backBtn.addActionListener(ev -> {

        dispose();

        new ProjectManagerUI();

    });
}
    
private void loadProjectReports(
        String projectName)
{
    reportsPanel.removeAll();

    JPanel topPanel =
            new JPanel(new BorderLayout());

    topPanel.setBackground(BG_COLOR);

    JButton backBtn =
            createColoredButton(
                    "← Projects",
                    new Color(33,150,243),
                    new Color(21,101,192));

    JLabel title =
        new JLabel(
                "Sarvix Reports Center",
                SwingConstants.CENTER);

title.setForeground(Color.WHITE);

title.setFont(
        new Font(
                "Segoe UI",
                Font.BOLD,
                26));

    title.setForeground(Color.WHITE);

    title.setFont(
            new Font(
                    "Times New Roman",
                    Font.BOLD,
                    24));

    topPanel.add(backBtn,
            BorderLayout.WEST);

    topPanel.add(title,
            BorderLayout.CENTER);

    reportsPanel.add(
            topPanel,
            BorderLayout.NORTH);
    

    DefaultListModel<String> excelModel =
            new DefaultListModel<>();

    String safeProjectName =
            projectName.replaceAll(
                    "[^a-zA-Z0-9_-]",
                    "_");

    File projectFolder =
            new File(
                    "Results/"
                    + safeProjectName);

    File[] excelFiles =
            projectFolder.listFiles(
                    (dir,name) ->
                            name.endsWith(
                                    ".xlsx"));

    if(excelFiles != null)
    {
        for(File file : excelFiles)
        {
            excelModel.addElement(
                    file.getName());
        }
    }

    excelList =
            new JList<>(excelModel);

    excelList.setSelectionMode(
            ListSelectionModel
                    .MULTIPLE_INTERVAL_SELECTION);

    reportsPanel.add(
            new JScrollPane(
                    excelList),
            BorderLayout.CENTER);

    JButton sendButton =
            createColoredButton(
                    "SEND",
                    new Color(99, 102, 241),
                    new Color(236, 72, 153));
    
    sendButton.setPreferredSize(
        new Dimension(
                180,
                45));

sendButton.setFont(
        new Font(
                "Segoe UI",
                Font.BOLD,
                16));

    JPanel bottom =
            new JPanel();

    bottom.add(sendButton);

    reportsPanel.add(
            bottom,
            BorderLayout.SOUTH);

    backBtn.addActionListener(e -> {
    showProjectsScreen();
});

   sendButton.addActionListener(e -> {

    sendButton.setEnabled(false);
    sendButton.setText("SENDING...");

    List<String> selected =
            excelList.getSelectedValuesList();

    if(selected.isEmpty())
    {
        JOptionPane.showMessageDialog(
                this,
                "Please select reports.");

        sendButton.setEnabled(true);
        sendButton.setText("SEND");

        return;
    }

    String email = askForEmail();

    if(email == null)
    {
        sendButton.setEnabled(true);
        sendButton.setText("SEND");

        return;
    }

    try
    {
        File[] attachments =
                new File[selected.size()];

        for(int i=0; i<selected.size(); i++)
        {
            attachments[i] =
                    new File(
                            "Results/"
                            + safeProjectName
                            + "/"
                            + selected.get(i));
        }
            
       /* JOptionPane.showMessageDialog(
        null,
        "About to call EmailService");
        
        try
{
    Class.forName(
            "jakarta.mail.Session");

    JOptionPane.showMessageDialog(
            null,
            "Jakarta Mail Found");
}
catch(Exception ex)
{
    JOptionPane.showMessageDialog(
            null,
            ex.toString());
}*/
        EmailService.sendMail(
                email,
                attachments);

        JOptionPane.showMessageDialog(
                this,
                "Mail Sent Successfully");
    }
    catch(Exception ex)
    {
        ex.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                "Failed To Send Mail\n"
                + ex.getMessage());
    }
    finally
    {
        sendButton.setEnabled(true);
        sendButton.setText("SEND");
    }
});

    reportsPanel.revalidate();
    reportsPanel.repaint();
}

private String askForEmail()
{
    List<String> emails =
            EmailHistory.loadEmails();

    JComboBox<String> combo =
            new JComboBox<>();

    for(String email : emails)
    {
        combo.addItem(email);
    }

    combo.setEditable(true);

    int result =
            JOptionPane.showConfirmDialog(
                    this,
                    combo,
                    "Enter Receiver's Email",
                    JOptionPane.OK_CANCEL_OPTION);

    if(result ==
            JOptionPane.OK_OPTION)
    {
        String email =
                combo.getEditor()
                        .getItem()
                        .toString()
                        .trim();

        if(!email.isEmpty())
        {
            EmailHistory.saveEmail(
                    email);

            return email;
        }
    }

    return null;
}
    
    private JButton createColoredButton(String text, Color baseColor, Color hoverColor) {
    JButton button = new JButton(text);
    button.setFont(new Font("Segoe UI Symbol", Font.BOLD, 16));
    button.setBackground(baseColor);
    button.setForeground(Color.WHITE);
    button.setFocusPainted(false);
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

    button.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent e) {
            button.setBackground(hoverColor);
        }

        public void mouseExited(MouseEvent e) {
            button.setBackground(baseColor);
        }
    });

    return button;
}


    public ProjectManagerUI() {
        // Global font styling
        UIManager.put("Label.font", new Font("Times New Roman", Font.PLAIN, 16));
        UIManager.put("Button.font", new Font("Segoe UI Symbol", Font.BOLD, 16));
        UIManager.put("List.font", new Font("Times New Roman", Font.PLAIN, 16));

        setTitle("Manage Projects");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());
        
        // Top header with back button
JPanel topBar = new JPanel(new BorderLayout());
topBar.setBackground(BG_COLOR);
topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

// Left side: Back button
JButton backButton = createColoredButton("\u2190 Back", new Color(33, 150, 243), new Color(21, 101, 192));
backButton.setToolTipText("Go Back");
backButton.addActionListener(e -> dispose()); // or navigate
topBar.add(backButton, BorderLayout.WEST);

// CENTER: Title label
JLabel titleLabel = new JLabel("Manage Projects", SwingConstants.CENTER);
titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 25));
titleLabel.setForeground(Color.WHITE);
topBar.add(titleLabel, BorderLayout.CENTER);

// Right side: Self Calibration button
// Right side panel for buttons
JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
rightPanel.setOpaque(false);

// JIG Settings Button
JButton jigButton = createColoredButton("\u2699 JIG", new Color(156, 39, 176), new Color(123, 31, 162));
jigButton.setToolTipText("Open JIG Settings");

jigButton.addActionListener(e -> {
    new JigSettingsDialog(this);
});



// Reports Button
JButton reportsButton = createColoredButton(
        "\uD83D\uDCC4 Reports",
        new Color(76, 175, 80),
        new Color(56, 142, 60)
);

reportsButton.addActionListener(e -> {
    showProjectsScreen();
});

// Add buttons to panel
rightPanel.add(jigButton);
rightPanel.add(reportsButton);

// Add panel to topBar
topBar.add(rightPanel, BorderLayout.EAST);

add(topBar, BorderLayout.NORTH);


        //  Project list
        listModel = new DefaultListModel<>();
        projectList = new JList<>(listModel);
        projectList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        projectList.setFixedCellHeight(40);
        projectList.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        scrollPane = new JScrollPane(projectList);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));
        add(scrollPane, BorderLayout.CENTER);

        //  Button Panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        buttonPanel.setBackground(TOP_COLOR);

        JButton createBtn = createColoredButton("\u2795 Create", new Color(25, 118, 210), new Color(17, 82, 147));  // Blue
        createBtn.setToolTipText("Create New project");
        JButton editBtn = createColoredButton("\u270E Edit", new Color(245, 124, 0), new Color(230, 81, 0));         // Orange
        editBtn.setToolTipText("Edit existing project");
        JButton duplicateBtn = createColoredButton("\u25A2 Duplicate", new Color(0, 137, 123), new Color(0, 105, 92)); // Teal
        duplicateBtn.setToolTipText("Duplicate any project");
        JButton deleteBtn = createColoredButton("\u2716 Delete", new Color(211, 47, 47), new Color(183, 28, 28));     // Red
        deleteBtn.setToolTipText("Delete project");


        buttonPanel.add(createBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(duplicateBtn);
        buttonPanel.add(deleteBtn);
     
        add(buttonPanel, BorderLayout.SOUTH);

        // Load projects
        loadProjectList();

        //  Button Actions
        createBtn.addActionListener(e -> new CreateProjectDialog(this));

        editBtn.addActionListener(e -> {
            String selected = projectList.getSelectedValue();
            if (selected != null) {
                JSONObject data = ProjectManager.loadProject(selected);
                if (data != null) {
                    new CreateProjectDialog(this, selected, data);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a project to edit.");
            }
        });

        duplicateBtn.addActionListener(e -> {
            String selected = projectList.getSelectedValue();
            if (selected != null) {
                JSONObject original = ProjectManager.loadProject(selected);
                if (original != null) {
                    String newName = JOptionPane.showInputDialog(this, "New project name:");
                    if (newName != null && !newName.trim().isEmpty()) {
                        original.put("name", newName);
                        ProjectManager.saveProjectToFile(newName, original);
                        loadProjectList();
                    }
                }
            }
        });

        deleteBtn.addActionListener(e -> {
            String selected = projectList.getSelectedValue();
            if (selected != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete '" + selected + "'?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    ProjectManager.deleteProject(selected);
                    loadProjectList();
                }
            }
        });


        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ACCENT_HOVER);
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(ACCENT);
            }
        });

        return button;
    }

    public void loadProjectList() {
        listModel.clear();
        for (String name : ProjectManager.getProjects()) {
            listModel.addElement(name);
        }
    }
}