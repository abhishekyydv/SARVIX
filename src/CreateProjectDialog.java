import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.json.*;

public class CreateProjectDialog extends JDialog {
    private JTextField projectNameField;
    //private JTextField betaField;
    private JPanel configPanel;
    private boolean isEditMode = false;
    private JButton addTabButton;

    private static final Color BG_COLOR = new Color(250, 252, 255);
    private static final Color TOP_COLOR = new Color(12, 22, 24);
    private static final Color CARD_COLOR = Color.WHITE;
    //private static final Color BORDER_COLOR = new Color(220, 225, 235);
    private static final Color ACCENT = new Color(33, 150, 243);          // Blue
    private static final Color ACCENT_HOVER = new Color(25, 118, 210);    // Darker Blue
    //private static final Color DELETE_RED = new Color(220, 53, 69);       // Red
    private static final Font DEFAULT_FONT = new Font("Times New Roman", Font.PLAIN, 15);

    public CreateProjectDialog(JFrame parent) {
        super(parent, "Create New Project", true);
        isEditMode = false;
        initializeUI(parent, null, null);
    }

    public CreateProjectDialog(JFrame parent, String existingName, JSONObject existingData) {
        super(parent, "Edit Project - " + existingName, true);
        isEditMode = true;
        initializeUI(parent, existingName, existingData);
    }

    private void initializeUI(JFrame parent, String existingName, JSONObject existingData) {
        setSize(1500, 900);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);
        UIManager.put("Label.font", DEFAULT_FONT);
        UIManager.put("Button.font", DEFAULT_FONT);

        // NAVIGATION BAR (Back + Project Name + Add Tab)
        JPanel navWrapper = new JPanel();
navWrapper.setLayout(new BoxLayout(navWrapper, BoxLayout.Y_AXIS));
navWrapper.setBackground(BG_COLOR);

// Use BorderLayout for navBar to allow LEFT and CENTER placement
JPanel navBar = new JPanel(new BorderLayout());
navBar.setBackground(TOP_COLOR);
navBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

// Back button on the left
JButton backButton = new JButton("← Back");
styleBackButton(backButton);
backButton.addActionListener(e -> dispose());
navBar.add(backButton, BorderLayout.WEST);

// RIGHT SIDE BUTTON PANEL (Help + Settings)
JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
rightButtons.setOpaque(false);

// HELP BUTTON
JButton helpButton = new JButton("?");
helpButton.setBackground(ACCENT);
helpButton.setForeground(Color.WHITE);
helpButton.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

rightButtons.add(helpButton);


// add panel to navbar
navBar.add(rightButtons, BorderLayout.EAST);




helpButton.addActionListener(e -> {
    try {
        // Load HTML from resources inside JAR
        URL url = getClass().getResource("/resources/help.html");

        if (url == null) {
            JOptionPane.showMessageDialog(this, "Help file not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create editor pane to show HTML
        JEditorPane editorPane = new JEditorPane(url);
        editorPane.setEditable(false);
        editorPane.setContentType("text/html");

        JScrollPane scrollPane = new JScrollPane(editorPane);
        scrollPane.setPreferredSize(new Dimension(800, 600));

        // Show in dialog
        JDialog helpDialog = new JDialog(this, "Help / Documentation", true);
        helpDialog.getContentPane().add(scrollPane);
        helpDialog.pack();
        helpDialog.setLocationRelativeTo(this);
        helpDialog.setVisible(true);

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Unable to load help page:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
});

// Title in the center
JLabel titleLabel = new JLabel("Create Project", SwingConstants.CENTER);
titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 25));
titleLabel.setForeground(Color.WHITE);  // or Color.WHITE if background is dark
titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
navBar.add(titleLabel, BorderLayout.CENTER);

// Add to wrapper
navWrapper.add(navBar);
        

        JPanel topPanel = new JPanel();
topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
topPanel.setBackground(BG_COLOR);
       JPanel projectRow = new JPanel(new FlowLayout(FlowLayout.CENTER,10,5));
projectRow.setOpaque(false);

projectRow.add(new JLabel("<html><b>Project Name:</b></html>"));

projectNameField = new JTextField(isEditMode ? existingName : "", 25);
new TextPrompt("ATHER", projectNameField);

if (isEditMode) projectNameField.setEnabled(false);

projectRow.add(projectNameField);
topPanel.add(projectRow);

     /*   JPanel betaRow = new JPanel(new FlowLayout(FlowLayout.CENTER,10,5));
betaRow.setOpaque(false);

betaRow.add(new JLabel("<html><b>β Value:</b></html>"));

betaField = new JTextField(8);
new TextPrompt("2", betaField);

betaRow.add(betaField);

topPanel.add(betaRow);   */

        addTabButton = new JButton("➕ Add Lamp");
        addTabButton.setPreferredSize(new Dimension(160,35));
        addTabButton.setToolTipText("Click to add a new Lamp");
        styleActionButton(addTabButton);
       // topPanel.add(addTabButton);
        
        //JLabel instruction = new JLabel("This is a label");
        //instruction.setAlignmentX(Component.RIGHT_ALIGNMENT);
        // Create wrapper panel for the label
JPanel instructionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0)); // Align right
instructionPanel.setOpaque(false); // Keep background consistent

JLabel instruction = new JLabel("<html>"
    + "<span style='font-size: 10px; font-style: italic;'>"
    + "• Enter the lamp type in the <b>Lamp Name</b> field (e.g., Head Lamp, Tail Lamp).<br>"
    + "• Under each lamp tab, specify the lamp functions (e.g., High Beam, Low Beam, Turn Indicator)."
    + "</span>"
    + "</html>");

instructionPanel.add(instruction);

// Now add the instructionPanel to navWrapper




        navWrapper.add(topPanel);
        navWrapper.add(instructionPanel);
        //navWrapper.add(instruction);
        add(navWrapper, BorderLayout.NORTH);

        // CONFIG PANEL
        configPanel = new JPanel(new GridLayout(0, 2, 20, 20));
        configPanel.setBackground(BG_COLOR);
        JScrollPane scrollPane = new JScrollPane(configPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(30); // Faster scroll

        scrollPane.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        add(scrollPane, BorderLayout.CENTER);

        // BOTTOM SAVE BUTTON
        JButton saveBtn = new JButton("💾 Save Project");
        saveBtn.setToolTipText("Click to Save Project");
        styleActionButton(saveBtn);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        bottomPanel.setBackground(BG_COLOR);
        bottomPanel.add(saveBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load existing tabs (Edit Mode)
        if (isEditMode && existingData != null) {

   /* if (existingData.has("beta")) {
        betaField.setText(existingData.get("beta").toString());
    }*/

    JSONArray tabs = existingData.getJSONArray("tabs");

    for (int i = 0; i < tabs.length(); i++) {

        JSONObject tab = tabs.getJSONObject(i);

        JPanel panel = createTabConfigurator(i + 1, true);

        JTextField tabNameField =
                (JTextField) panel.getClientProperty("tabNameField");

        JPanel labelPanel =
                (JPanel) panel.getClientProperty("labels");

        tabNameField.setText(tab.getString("tabName"));

        JSONArray labels = tab.optJSONArray("labels");

        if (labels != null) {

            for (int j = 0; j < labels.length(); j++) {

                JSONObject labelObj = labels.getJSONObject(j);

                LabelConfigPanel labelComponent = new LabelConfigPanel();

                labelComponent.labelNameField
                        .setText(labelObj.optString("labelName", ""));

                labelComponent.tolerance =
                        labelObj.optJSONObject("tolerance");

                if (labelComponent.tolerance == null) {
                    labelComponent.tolerance = new JSONObject();
                }

                if (labelObj.has("index")) {
                    labelComponent.indexDropdown
                            .setSelectedItem(labelObj.getInt("index"));
                }

                labelPanel.add(labelComponent);
                labelPanel.add(Box.createVerticalStrut(8));
            }
        }

        configPanel.add(panel);
    }

    JPanel addLampWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
    addLampWrapper.setOpaque(false);
    addLampWrapper.add(addTabButton);

    configPanel.add(addLampWrapper);
}else {

   configPanel.add(createTabConfigurator(1, false));

    JPanel addLampWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
    addLampWrapper.setOpaque(false);
    addLampWrapper.add(addTabButton);

    configPanel.add(addLampWrapper);

}

        // Add Tab Logic
        addTabButton.addActionListener(e -> {
            int count = 0;
for (Component comp : configPanel.getComponents()) {
    if (comp instanceof JPanel && ((JPanel) comp).getClientProperty("tabNameField") != null) {
        count++;
    }
}


            if (count >= 6) {
                JOptionPane.showMessageDialog(this, "Maximum 6 tabs allowed.");
                return;
            }

configPanel.remove(configPanel.getComponent(configPanel.getComponentCount() - 1));
configPanel.add(createTabConfigurator(count + 1, false));

JPanel addLampWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
addLampWrapper.setOpaque(false);
addLampWrapper.add(addTabButton);

configPanel.add(addLampWrapper);

configPanel.revalidate();
configPanel.repaint();
        });

        // Save Project Logic
        saveBtn.addActionListener(e -> {
            String projectName = projectNameField.getText().trim();
            if (projectName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Project name cannot be empty.");
                return;
            }
            

            JSONArray tabsArray = new JSONArray();
Set<Integer> usedIndices = new HashSet<>();  // ✅ This is what you add ABOVE the tab loop

for (Component comp : configPanel.getComponents()) {
    if (comp instanceof JPanel) {
        JPanel tabPanel = (JPanel) comp;
        JTextField tabNameField = (JTextField) tabPanel.getClientProperty("tabNameField");
        JPanel labelPanel = (JPanel) tabPanel.getClientProperty("labels");

        if (tabNameField == null || labelPanel == null) continue;

        String tabName = tabNameField.getText().trim();
        if (tabName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lamp name cannot be empty.");
                return;
            }

        JSONArray labelsArray = new JSONArray();
        for (Component c : labelPanel.getComponents()) {
            if (c instanceof LabelConfigPanel labelComponent) {
                int selectedIndex = (Integer) labelComponent.indexDropdown.getSelectedItem();  // get selected index

                if (usedIndices.contains(selectedIndex)) {
                    JOptionPane.showMessageDialog(this, "Duplicate index " + selectedIndex + " found.\nIndex must be unique across entire project.");
                    return;
                }

                usedIndices.add(selectedIndex);  // track used index
                labelsArray.put(labelComponent.toJSON());
            }
        }

        JSONObject tabObj = new JSONObject();
        tabObj.put("tabName", tabName);
        tabObj.put("labels", labelsArray);
        
        tabsArray.put(tabObj);
    }
}


            JSONObject projectObj = new JSONObject();
            projectObj.put("name", projectName);
            projectObj.put("tabs", tabsArray);
            //projectObj.put("beta", betaField.getText().trim());
            
            /*String betaValue = betaField.getText().trim();
if (betaValue.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Please enter β Value.");
    return;
}*/



            ProjectManager.saveProjectToFile(projectName, projectObj);
            JOptionPane.showMessageDialog(this, "Project saved successfully.");
            dispose();

            if (getParent() instanceof ProjectManagerUI manager) {
                manager.loadProjectList();
            }
        });

        setVisible(true);
    }

    private JPanel createTabConfigurator(int index, boolean isEditMode){
    JPanel cardPanel = new JPanel(new BorderLayout(10, 10));
    JPanel instructionPanel2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0)); // Align right
instructionPanel2.setOpaque(false); // Keep background consistent

JLabel instruction2 = new JLabel("<html>"
    + "<span style='font-size: 10px; font-style: italic;'>"
    + "• Each lamp function must have a unique index within the project.<br>"
    + "</span>"
    + "</html>");

instructionPanel2.add(instruction2);
    
    cardPanel.setBackground(CARD_COLOR);
    cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
    ));
    


    // Top section: Tab Name + ❌ Delete + 📄 Duplicate
    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
    top.setOpaque(false);

   JLabel tabLabel = new JLabel("<html><b>Lamp " + index + " Name:</b></html>");
    JTextField tabNameField = new JTextField(20);
    new TextPrompt("Head Lamp", tabNameField);
    JButton deleteBtn = new JButton("❌");
    deleteBtn.setToolTipText("Delete this Lamp");
    JButton duplicateBtn = new JButton("📄");

    styleDeleteButton(deleteBtn);
    styleDuplicateButton(duplicateBtn);

    deleteBtn.addActionListener(e -> {
        configPanel.remove(cardPanel);
        configPanel.revalidate();
        configPanel.repaint();
    });

    duplicateBtn.addActionListener(e -> {

    int realTabCount = 0;
    for (Component comp : configPanel.getComponents()) {
        if (comp instanceof JPanel && ((JPanel) comp).getClientProperty("tabNameField") != null) {
            realTabCount++;
        }
    }

    if (realTabCount >= 6) {
        JOptionPane.showMessageDialog(this, "Maximum 6 Lamps allowed.");
        return;
    }

    JPanel duplicate = cloneTabPanel(cardPanel);
    

configPanel.add(duplicate, configPanel.getComponentCount() - 1);
    configPanel.revalidate();
    configPanel.repaint();
});

    top.add(tabLabel);
    top.add(tabNameField);
    top.add(deleteBtn);
    top.add(duplicateBtn);

    cardPanel.add(top, BorderLayout.NORTH);
cardPanel.add(instructionPanel2, BorderLayout.SOUTH);
    // Center label area
    JPanel labelListPanel = new JPanel();
labelListPanel.setLayout(new BoxLayout(labelListPanel, BoxLayout.Y_AXIS));
labelListPanel.setOpaque(false);

if (!isEditMode) {
    LabelConfigPanel firstLabel = new LabelConfigPanel();
    labelListPanel.add(firstLabel);
    labelListPanel.add(Box.createVerticalStrut(8));
}
    
   

    // Smaller ➕ Add Label Button
    JButton addLabelButton = new JButton("➕ Add Lamp Function");
    addLabelButton.setToolTipText("Click to add a new Lamp function");
    addLabelButton.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 13));
    addLabelButton.setBackground(new Color(0xE3F2FD));
    addLabelButton.setForeground(Color.BLACK);
    addLabelButton.setFocusPainted(false);
    addLabelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    addLabelButton.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

    addLabelButton.addActionListener(e -> {
        long labelCount = Arrays.stream(labelListPanel.getComponents())
    .filter(c -> c instanceof LabelConfigPanel)
    .count();

if (labelCount >= 6) {
    JOptionPane.showMessageDialog(this, "Only 6 lamp functions allowed per tab.");
    return;
}

        LabelConfigPanel labelRow = new LabelConfigPanel();
        labelListPanel.remove(addLabelButton);

labelListPanel.add(Box.createVerticalStrut(8));
labelListPanel.add(labelRow);

labelListPanel.add(Box.createVerticalStrut(8));
labelListPanel.add(addLabelButton);
        labelListPanel.revalidate();
        labelListPanel.repaint();
    });

    JPanel labelWrapper = new JPanel(new BorderLayout());
    labelWrapper.setOpaque(false);
    labelWrapper.add(labelListPanel, BorderLayout.CENTER);

    labelListPanel.add(addLabelButton);

    cardPanel.add(labelWrapper, BorderLayout.CENTER);

    // Save for later reference
    cardPanel.putClientProperty("tabNameField", tabNameField);
    cardPanel.putClientProperty("labels", labelListPanel);

    return cardPanel;
}


    private JPanel cloneTabPanel(JPanel original) {
        JTextField originalTabName = (JTextField) original.getClientProperty("tabNameField");
        JPanel originalLabelPanel = (JPanel) original.getClientProperty("labels");

        JPanel newTab = createTabConfigurator(0, false);
        JTextField newTabNameField = (JTextField) newTab.getClientProperty("tabNameField");
        JPanel newLabelPanel = (JPanel) newTab.getClientProperty("labels");

        newTabNameField.setText(originalTabName.getText() + " (Copy)");

        for (Component c : originalLabelPanel.getComponents()) {
            if (c instanceof LabelConfigPanel oldLabel) {
                LabelConfigPanel copy = new LabelConfigPanel();
                copy.labelNameField.setText(oldLabel.labelNameField.getText());
                copy.tolerance = new JSONObject(oldLabel.tolerance.toString());
                newLabelPanel.add(copy);
newLabelPanel.add(Box.createVerticalStrut(8));
            }
        }

        return newTab;
    }

    public class LabelConfigPanel extends JPanel {
    JTextField labelNameField;
    
    JSONObject tolerance = new JSONObject();
    JComboBox<Integer> indexDropdown;

        public LabelConfigPanel() {
            setLayout(new GridBagLayout());
    setOpaque(false);
    GridBagConstraints gbc = new GridBagConstraints();

    labelNameField = new JTextField(14);
    labelNameField.setPreferredSize(new Dimension(150, 25));
    new TextPrompt("High Beam", labelNameField);


    Integer[] indices = new Integer[20];
    for (int i = 0; i < 20; i++) indices[i] = i + 1;
    indexDropdown = new JComboBox<>(indices);
    indexDropdown.setPreferredSize(new Dimension(80, 25));
    indexDropdown.setToolTipText("Select an unique index value for each Lamp function");
    

    
    JButton configBtn = new JButton("⚙️");
    configBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 20));
    configBtn.setPreferredSize(new Dimension(70, 30));
    configBtn.setToolTipText("Write Parameter Values and Tolerance");
    styleMiniButton(configBtn);

    JButton deleteBtn = new JButton("❌");
    deleteBtn.setPreferredSize(new Dimension(60, 30));
    deleteBtn.setToolTipText("Delete this Lamp function");
    styleDeleteButton(deleteBtn);

    configBtn.addActionListener(e -> {
        new ToleranceConfigDialog(CreateProjectDialog.this, tolerance);
    });

    deleteBtn.addActionListener(e -> {
        Container parent = getParent();
        if (parent != null) {
            parent.remove(this);
            parent.revalidate();
            parent.repaint();
        }
    });

    gbc.insets = new Insets(5, 10, 5, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST; 

    // Row 0 - Labels
    gbc.gridy = 0;

    gbc.gridx = 0;
    add(new JLabel("Lamp Function Name:"), gbc);

    gbc.gridx = 1;
    add(new JLabel("Index:"), gbc);

    gbc.gridx = 2;
    add(new JLabel("Configure:"), gbc);

    gbc.gridx = 3;
    add(new JLabel("Delete:"), gbc);

    // Row 1 - Inputs
    gbc.gridy = 1;

    gbc.gridx = 0;
    add(labelNameField, gbc);

    gbc.gridx = 1;
    add(indexDropdown, gbc);


    gbc.gridx = 2;
    add(configBtn, gbc);

    gbc.gridx = 3;
    add(deleteBtn, gbc);
        }

        public JSONObject toJSON() {
    JSONObject obj = new JSONObject();
    obj.put("labelName", labelNameField.getText().trim());
    obj.put("tolerance", tolerance);
    obj.put("index", (Integer) indexDropdown.getSelectedItem());

   

    return obj;
}

    }

    private void styleActionButton(JButton btn) {
         btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(ACCENT_HOVER); }
            public void mouseExited(MouseEvent e) { btn.setBackground(ACCENT); }
        });
    }
    

    private void styleMiniButton(JButton btn) {
        btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
        btn.setBackground(new Color(100, 181, 246));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(4, 10, 4, 10));
    }

    private void styleDeleteButton(JButton button) {
    button.setBackground(new Color(220, 53, 69)); // red
    button.setForeground(Color.WHITE);
    button.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 13));
    button.setFocusPainted(false);
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
    button.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent e) {
            button.setBackground(new Color(180, 40, 55));
        }
        public void mouseExited(MouseEvent e) {
            button.setBackground(new Color(220, 53, 69));
        }
    });
}

private void styleDuplicateButton(JButton button) {
    button.setBackground(new Color(255, 193, 7)); // amber
    button.setForeground(Color.BLACK);
    button.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 13));
    button.setFocusPainted(false);
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
    button.setToolTipText("Duplicate this Tab");
    button.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent e) {
            button.setBackground(new Color(255, 160, 0));
        }

        public void mouseExited(MouseEvent e) {
            button.setBackground(new Color(255, 193, 7));
        }
    });
}

    private void styleBackButton(JButton btn) {
        btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setToolTipText("Go Back");
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(ACCENT_HOVER); }
            public void mouseExited(MouseEvent e) { btn.setBackground(ACCENT); }
        });
    }
}
