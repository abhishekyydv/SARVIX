import javax.swing.*;                                               // GUI components like JFrame, JPanel, JButton, etc.
import org.json.JSONArray;                                          // For working with JSON arrays
import org.json.JSONObject;                                         // For working with JSON objects
import java.awt.*;                                                  // GUI drawing utilities (Color, Graphics, Layouts)
import java.util.*;                                                 // Utility classes like ArrayList, HashMap, etc.
import java.io.File;                                                // File handling (read/write files)
import java.util.Iterator;                                          // Iterator for looping through collections
import com.fazecast.jSerialComm.SerialPort;                         // Serial communication library (COM/USB ports)
import javax.swing.event.ChangeEvent;                               // Event class for slider changes
import javax.swing.event.ChangeListener;                            // Listener interface for handling slider change events

public class UserProjectUI extends JPanel {                         // Main UI panel for the user project interface

    private int currentIndex = 1;                                   // Tracks the current test/index/tab being evaluated
    private JTextField usernameField;                               // Input field for username
    private JTextField qrField;                                     // Input field for QR code
    private JLabel currentUserLabel;                                // Displays currently logged-in user
    private JLabel usbLabel;                                        // Displays USB connection status
    private JLabel passedLabel;                                     // Displays total passed units count
    private JLabel failedLabel;                                     // Displays total failed units count
    private JLabel statusLabel;                                     // Displays current test status (pass/fail)
    private JLabel temperatureLabel;                                // Displays system or environment temperature
    private JLabel temperatureLabel1;                               // Additional temperature display (maybe for second sensor)
    
    private boolean handshakeDone = false;                          // Track handshake status
    
    private javax.swing.Timer usbCheckTimer;                        // Timer to periodically check for USB device connection
    private String lastDetectedPort = "";                           // Stores the last detected serial port
    private SerialPort selectedPort;                                // Used for reading/writing to selected serial port
    private java.util.List<SerialPort> detectedUSBPorts =           // List of all detected USB (COM) ports
        new ArrayList<>();
    private boolean portSelectionShown = false;                     // Tracks if port selection dropdown has been shown
    private JComboBox<String> portDropdown = new JComboBox<>();     // Dropdown to show/select available ports
    private DefaultComboBoxModel<String> portModel =                // Model used by dropdown to populate port names
        new DefaultComboBoxModel<>();

    private int totalPassed = 0;                                    // Total units passed across all tabs
    private int totalFailed = 0;                                    // Total units failed across all tabs

    private final Set<Integer> evaluatedIndexes =                   // Keeps track of evaluated indexes (tabs) to prevent re-evaluation
        new HashSet<>();

    private int tabPassCount = 0;                                   // Number of passed tests in the current tab
    private int tabFailCount = 0;                                   // Number of failed tests in the current tab

    private boolean passStatus;                                     // Boolean indicating if current lamp passed
    private String currentQR = "";                                  // Currently scanned or entered QR code

    private Map<Integer, JTextField> voltageFieldMap =              // Map of tab index to voltage input fields
        new HashMap<>();
    private Map<Integer, JTextField> currentFieldMap =              // Map of tab index to current input fields
        new HashMap<>();
    private Map<Integer, JTextField> ldrFieldMap =                  // Map of tab index to LDR input fields
        new HashMap<>();
  //  private Map<Integer, JTextField> falanaFieldMap =               // Map of tab index to custom field "falana"
   //new HashMap<>();
  //  private Map<Integer, JTextField> thikanaFieldMap =              // Map of tab index to custom field "thikana"
 //       new HashMap<>();

    private Map<Integer, JLabel> voltageStatusMap =                 // Map of tab index to voltage status labels
        new HashMap<>();
    private Map<Integer, JLabel> currentStatusMap =                 // Map of tab index to current status labels
        new HashMap<>();
    private Map<Integer, JLabel> ldrStatusMap =                     // Map of tab index to LDR status labels
        new HashMap<>();
  //  private Map<Integer, JLabel> falanaStatusMap =                  // Map of tab index to custom "falana" status labels
  //      new HashMap<>();
  //  private Map<Integer, JLabel> thikanaStatusMap =                 // Map of tab index to custom "thikana" status labels
  //      new HashMap<>();

    private Map<Integer, Integer> passedMap = new HashMap<>();      // Map of tab index to pass count
    private Map<Integer, Integer> failedMap = new HashMap<>();      // Map of tab index to fail count

    private String currentUsername = "Not Set";                     // Stores the current username (default: Not Set)
    private JSONObject project;                                     // Stores the loaded project configuration from JSON

    private JTabbedPane tabbedPane;                                 // Tabbed pane to hold UI for multiple test cases or boards


/******************************************************************************************************************
 *******************************UI panel for a user's project*****************************************************
 *****************************************************************************************************************/
  public UserProjectUI(String projectName) {                                    // Constructor to initialize UI based on given project name

    setLayout(new BorderLayout(15, 15));                                      // Set layout manager with horizontal & vertical gaps
    setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));               // Add padding around the panel
    setBackground(new Color(25,50,60));                                       // Set background color to dark teal shade

    this.project = ProjectManager.loadProject(projectName);                   // Load project JSON configuration using project manager
    if (project == null) {                                                    // If loading failed:
        add(new JLabel("Failed to load project."), BorderLayout.CENTER);      // Show error message
        return;                                                                // Exit constructor
    }

    JPanel topPanel = new JPanel(new BorderLayout());                         // Create top panel with BorderLayout for heading/home
    topPanel.setBackground(new Color(25,50,60));                               // Match background color
    topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));      // Add inner padding to top panel

    JButton homeBtn = new JButton("🏠");                                       // Create home button with house emoji
    homeBtn.setFocusPainted(false);                                           // Remove focus border
    homeBtn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));               // Set emoji-friendly font
    homeBtn.setBackground(new Color(148, 176, 218));                           // Light blue background
    homeBtn.setForeground(Color.WHITE);                                       // White text color
    homeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));        // Change cursor to hand on hover
    homeBtn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));         // Padding around the button text

    homeBtn.addActionListener(e ->                                           // When home button is clicked:
        SwingUtilities.getWindowAncestor(this).dispose());                   // Close the current window

    JLabel heading = new JLabel("Project: " + project.getString("name"), JLabel.CENTER);  // Heading label with project name
    heading.setFont(new Font("Times New Roman", Font.BOLD, 27));             // Large bold font
    heading.setForeground(Color.WHITE);                                      // White text

    topPanel.add(homeBtn, BorderLayout.WEST);                                // Place home button on the left
    topPanel.add(heading, BorderLayout.CENTER);                              // Place heading in the center

    add(topPanel, BorderLayout.NORTH);                                       // Add top panel to the top of the main panel

    tabbedPane = new JTabbedPane();                                          // Initialize tabbed pane (for dynamic tabs)

    JSONArray tabs = project.getJSONArray("tabs");                           // Get array of tabs from project JSON

    for (int i = 0; i < tabs.length(); i++) {                                // Loop through each tab config
        JSONObject tab = tabs.getJSONObject(i);                              // Get tab JSON object
        String tabName = tab.getString("tabName");                           // Get tab name

        JPanel tabContent;                                                   // Panel to hold tab content
        if (tab.has("labels")) {                                             // If tab defines labels (read-only):
            tabContent = createTabPanelWithLabels(tab.getJSONArray("labels"), i); // Create label-based tab
        } else {
            JSONArray fields = tab.optJSONArray("fields");                  // Get fields array if present
            if (fields == null) fields = new JSONArray();                   // Default to empty array if null
            tabContent = createTabPanel(fields, i);                         // Create interactive field-based tab
        }

        tabbedPane.addTab(tabName, tabContent);                              // Add tab to tabbedPane
    }

    // Reset status when tab is switched
    tabbedPane.addChangeListener(new ChangeListener() {                      // Listener for tab changes
        @Override
        public void stateChanged(ChangeEvent e) {
            resetTabStatus();                                                // Clear/reset status when tab is changed
        }
    });

    JPanel centerWrapper = new JPanel(new BorderLayout());                   // Wrapper panel for center content
    centerWrapper.add(tabbedPane, BorderLayout.CENTER);                      // Add tabbedPane to center
    centerWrapper.add(createBottomPanel(), BorderLayout.SOUTH);              // Add bottom panel (status/buttons) below tabs
    add(centerWrapper, BorderLayout.CENTER);                                 // Add wrapper to center of main panel

    startUSBDetectionTimer();                                                // Begin periodic USB detection
}

/****************************************************************************************************************
 ********************************To Create Labels for User*******************************************************
 ***************************************************************************************************************/
private JPanel createTabPanelWithLabels(JSONArray labelsArray, int tabIndex) {            // Method to create a panel with user-defined labels for a specific tab
    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));                              // Main panel with BorderLayout to organize content
    mainPanel.setBackground(new Color(245, 248, 255));                                    // Set light blue background

    JPanel gridPanel = new JPanel(new GridLayout(0, 3, 20, 20));                          // Grid panel to hold each label block in 3 columns
    gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));                 // Add padding around the grid
    gridPanel.setBackground(new Color(245, 248, 255));                                    // Match grid background to main panel

    if (labelsArray != null) {                                                            // Check if label data exists
        for (int i = 0; i < labelsArray.length(); i++) {                                  // Loop through each label object
            JSONObject labelObj = labelsArray.getJSONObject(i);                           // Get individual label JSON object
            String labelName = labelObj.optString("labelName", "Label");                  // Extract label name with fallback
            int index = labelObj.optInt("index", -1);                                      // Extract index (used as key for mapping)

            JPanel singleLabelPanel = new JPanel(new GridBagLayout());                    // Panel for a single label's data
            singleLabelPanel.setBackground(Color.WHITE);                                  // Set background white for contrast
            singleLabelPanel.setBorder(BorderFactory.createTitledBorder(labelName));      // Border title as the label name

            GridBagConstraints gbc = new GridBagConstraints();                             // Constraints for layout positioning
            gbc.insets = new Insets(5, 10, 5, 10);                                         // Padding between components
            gbc.anchor = GridBagConstraints.WEST;                                          // Align content to the left

            String[] outputFields = {"Voltage", "Current", "LDR"};//, "Falana", "Thikana"};   // Define fields to be displayed for each label

            for (int j = 0; j < outputFields.length; j++) {                                // Loop through each output field
                gbc.gridx = 0;                                                             // Column 0 for field label
                gbc.gridy = j;                                                             // Row increases per field

                JLabel outLabel = new JLabel(outputFields[j] + ":");                      // Create label for the field
                outLabel.setFont(new Font("Times New Roman", Font.BOLD, 13));             // Set font style for field name
                singleLabelPanel.add(outLabel, gbc);                                       // Add field label to panel

                gbc.gridx = 1;                                                             // Column 1 for value field
                JTextField valueField = new JTextField(8);                                 // Create non-editable text field for value
                valueField.setEditable(false);                                             // Disable editing
                valueField.setBackground(new Color(250, 250, 250));                        // Set light background
                valueField.setFont(new Font("Monospaced", Font.PLAIN, 14));               // Set monospaced font for clarity
                singleLabelPanel.add(valueField, gbc);                                     // Add value field to panel

                gbc.gridx = 2;                                                             // Column 2 for status indicator
                JLabel statusLabel = new JLabel("—");                                      // Placeholder for status (e.g. OK or warning)
                statusLabel.setFont(new Font("Times New Roman", Font.BOLD, 12));           // Set font for status
                singleLabelPanel.add(statusLabel, gbc);                                    // Add status label to panel

                // 👉 Save in maps
                switch (outputFields[j]) {                                                 // Save each field to corresponding map based on its type
                    case "Voltage" -> {
                        voltageFieldMap.put(index, valueField);                            // Map voltage text field
                        voltageStatusMap.put(index, statusLabel);                          // Map voltage status label
                    }
                    case "Current" -> {
                        currentFieldMap.put(index, valueField);                            // Map current text field
                        currentStatusMap.put(index, statusLabel);                          // Map current status label
                    }
                    case "LDR" -> {
                        ldrFieldMap.put(index, valueField);                                // Map LDR text field
                        ldrStatusMap.put(index, statusLabel);                              // Map LDR status label
                    }
                  //  case "Falana" -> {
                  //      falanaFieldMap.put(index, valueField);                             // Map Falana text field
                  //     falanaStatusMap.put(index, statusLabel);                           // Map Falana status label
                  //  }
                 //   case "Thikana" -> {
                  //      thikanaFieldMap.put(index, valueField);                            // Map Thikana text field
                  //      thikanaStatusMap.put(index, statusLabel);                          // Map Thikana status label
                 //   }
                }

                gbc.gridx = 0;                                                             // Reset column index for next row
            }

            gridPanel.add(singleLabelPanel);                                               // Add the complete label panel to the grid
        }
    }

    JScrollPane scrollPane = new JScrollPane(gridPanel);                                   // Add scroll capability for the grid
    scrollPane.setBorder(null);                                                            // Remove default scroll pane border
    scrollPane.getVerticalScrollBar().setUnitIncrement(15);                                // Smoother scrolling
    mainPanel.add(scrollPane, BorderLayout.CENTER);                                        // Add scroll pane to main panel center

    return mainPanel;                                                                      // Return the complete tab panel
}
/********************************************************************************************************************************************************************************
 ********************************************************************* To Create Tab Panel **************************************************************************************
 *******************************************************************************************************************************************************************************/

    private JPanel createTabPanel(JSONArray fields, int tabIndex) {                             // Method to create a simple tab panel with label-value pairs
    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));                                // Main panel with BorderLayout and spacing
    mainPanel.setBackground(new Color(245, 248, 255));                                      // Set light background color

    JPanel fieldPanel = new JPanel(new GridLayout(0, 2, 15, 15));                           // Grid layout for displaying fields in 2 columns
    fieldPanel.setBackground(Color.WHITE);                                                  // Set white background for contrast

    for (int i = 0; i < fields.length(); i++) {                                             // Loop through each field name in the JSON array
        String name = fields.getString(i);                                                  // Get field name as string

        JPanel container = new JPanel(new BorderLayout(5, 5));                              // Container panel for individual field
        container.setBackground(new Color(250, 250, 250));                                  // Light grayish background

        JLabel label = new JLabel(name + ":");                                              // Label showing field name
        label.setFont(new Font("Times New Roman", Font.BOLD, 14));                          // Set font for the label

        JTextField valueLabel = new JTextField("0.00");                                     // Text field showing field value (default 0.00)
        valueLabel.setEditable(false);                                                      // Make it non-editable
        valueLabel.setFont(new Font("Monospaced", Font.PLAIN, 16));                         // Monospaced font for alignment
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);                           // Center-align the text
        valueLabel.setBackground(Color.WHITE);                                              // White background for text field
        valueLabel.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));     // Add light border to field

        container.add(label, BorderLayout.NORTH);                                           // Add label to the top of container
        container.add(valueLabel, BorderLayout.CENTER);                                     // Add value field to the center of container
        fieldPanel.add(container);                                                          // Add the container to the main field panel
    }

    JScrollPane scrollPane = new JScrollPane(fieldPanel);                                   // Scroll pane to enable scrolling if too many fields
    scrollPane.setBorder(null);                                                             // Remove border for clean look
    scrollPane.getVerticalScrollBar().setUnitIncrement(15);                                 // Smoother vertical scrolling
    mainPanel.add(scrollPane, BorderLayout.CENTER);                                         // Add scroll pane to the center of main panel

    return mainPanel;                                                                       // Return the complete tab panel
}


    private JPanel createBottomPanel() {
    JPanel bottomPanel = new JPanel(new BorderLayout(25, 10));                              // Create bottom panel with BorderLayout and gaps
    bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));                // Set empty padding around panel
    bottomPanel.setBackground(new Color(237,227,233));                                    // Set background color for bottom panel

    JPanel leftPanel = new JPanel(new GridBagLayout());                                   // Create left panel with GridBagLayout
    leftPanel.setOpaque(false);                                                           // Make left panel transparent

    GridBagConstraints gbc = new GridBagConstraints();                                    // Create constraints object for GridBagLayout
    gbc.gridx = 0;                                                                        // Set initial grid column to 0
    gbc.gridy = 0;                                                                        // Set initial grid row to 0
    gbc.anchor = GridBagConstraints.WEST;                                                // Align components to the left
    gbc.insets = new Insets(2, 2, 2, 2);                                                 // Set small margin around components

    // Row 1: Username row
    JPanel userRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));                   // Create user input row with FlowLayout, left aligned with hgap 5
    userRow.setOpaque(false);                                                             // Make user row transparent
    usernameField = new JTextField(15);                                                   // Create username input field with 15 columns
    JButton enterBtn = new JButton("Enter");                                             // Create Enter button
    JLabel usernameLabel = new JLabel("Username:");                                     // Create label for username
    usernameLabel.setFont(new Font("Times New Roman", Font.BOLD, 16));                   // Set font for username label to Times New Roman Bold 16
    userRow.add(usernameLabel);                                                           // Add username label to user row

    userRow.add(usernameField);                                                           // Add username input field to user row
    userRow.add(enterBtn);                                                                // Add Enter button to user row
    // Make Enter key trigger the button
usernameField.addActionListener(e -> enterBtn.doClick());
SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());


    leftPanel.add(userRow, gbc);                                                          // Add user row to left panel using gbc constraints

    // Row 2: Current user
    gbc.gridy++;                                                                          // Move to next grid row
    currentUserLabel = new JLabel("Current User: Not Set");                              // Create label to show current user status
    currentUserLabel.setFont(new Font("Times New Roman", Font.BOLD,16));                 // Set font for current user label
    leftPanel.add(currentUserLabel, gbc);                                                // Add current user label to left panel

    // Row 3: USB
    gbc.gridy++;                                                                          // Move to next grid row
    usbLabel = new JLabel(" USB: Not Connected");                                        // Create label for USB connection status
    usbLabel.setForeground(Color.RED);                                                   // Set USB label text color to red (disconnected)
    leftPanel.add(usbLabel, gbc);                                                        // Add USB label to left panel

    // Row 4: Port dropdown
    gbc.gridy++;                                                                          // Move to next grid row
    portDropdown.setModel(portModel);                                                    // Set dropdown model for USB ports
    portDropdown.setVisible(false);                                                      // Initially hide port dropdown
    Dimension size = new Dimension(210, 25);                                             // Define preferred size for dropdown
    portDropdown.setPreferredSize(size);                                                 // Set preferred size for port dropdown
    leftPanel.add(portDropdown, gbc);                                                    // Add port dropdown to left panel

    bottomPanel.add(leftPanel, BorderLayout.WEST);                                       // Add left panel to west side of bottom panel

    // Create modern styled center panel with card-like look
    JPanel centerPanel = new JPanel();                                                   // Create center panel
    centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));                 // Set vertical BoxLayout for center panel
    centerPanel.setBackground(Color.WHITE);                                             // Set white background for center panel
    centerPanel.setBorder(BorderFactory.createCompoundBorder(                            // Add compound border: line border + empty padding
        BorderFactory.createLineBorder(new Color(220, 225, 230), 2),
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    ));
    centerPanel.setPreferredSize(new Dimension(290, 180));                              // Set preferred size for center panel

    // Start Button with modern look
    JButton startBtn = new JButton("▶ Start Test");                                     // Create Start Test button with play icon
    startBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 16));                       // Set button font
    startBtn.setBackground(new Color(56, 142, 60));                                    // Set button background color (green)
    startBtn.setForeground(Color.WHITE);                                                // Set button text color to white
    startBtn.setFocusPainted(false);                                                    // Remove focus border painting
    startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));                 // Set cursor to hand on hover
    startBtn.setBorder(BorderFactory.createCompoundBorder(                              // Add compound border: line + padding
        BorderFactory.createLineBorder(new Color(46, 125, 50)),
        BorderFactory.createEmptyBorder(10, 30, 10, 30)
    ));
    startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);                                // Center align button horizontally

    // Status Label
    statusLabel = new JLabel("Status: --");                                            // Create status label with default text
    statusLabel.setFont(new Font("Times New Roman", Font.BOLD, 24));                   // Set font for status label
    statusLabel.setForeground(new Color(33, 33, 33));                                 // Set text color for status label
    statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);                            // Center align status label horizontally

    // Passed / Failed Labels
    passedLabel = new JLabel("✔ Total Passed: 0");                                    // Create passed count label with checkmark
    passedLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 15));                 // Set font for passed label
    passedLabel.setForeground(new Color(56, 142, 60));                               // Set passed label text color (green)
    passedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);                            // Center align passed label horizontally

    failedLabel = new JLabel("✘ Total Failed: 0");                                    // Create failed count label with cross mark
    failedLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 15));                 // Set font for failed label
    failedLabel.setForeground(new Color(211, 47, 47));                               // Set failed label text color (red)
    failedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);                            // Center align failed label horizontally

    // Add components to center panel with spacing
    centerPanel.add(startBtn);                                                        // Add start button to center panel
    centerPanel.add(Box.createVerticalStrut(10));                                    // Add vertical space (10px)
    centerPanel.add(statusLabel);                                                     // Add status label
    centerPanel.add(Box.createVerticalStrut(15));                                    // Add vertical space (15px)
    centerPanel.add(passedLabel);                                                     // Add passed label
    centerPanel.add(Box.createVerticalStrut(5));                                     // Add vertical space (5px)
    centerPanel.add(failedLabel);                                                     // Add failed label

    bottomPanel.add(centerPanel, BorderLayout.CENTER);                               // Add center panel to center of bottom panel

    // Right Panel Container with vertical layout
    JPanel rightPanel = new JPanel(new GridBagLayout());                             // Create right panel with GridBagLayout
    rightPanel.setOpaque(false);                                                     // Make right panel transparent
    rightPanel.setBorder(BorderFactory.createCompoundBorder(                         // Set border: line border + padding
        BorderFactory.createLineBorder(new Color(200, 200, 200)),
        BorderFactory.createEmptyBorder(8, 8, 8, 8)
    ));

    GridBagConstraints gbcRight = new GridBagConstraints();                          // Create constraints for right panel layout
    gbcRight.gridx = 0;                                                              // Set grid column 0
    gbcRight.gridy = 0;                                                              // Set grid row 0
    gbcRight.anchor = GridBagConstraints.WEST;                                      // Align left
    gbcRight.insets = new Insets(3, 3, 3, 3);                                       // Set small consistent margins

    // 1️⃣ QR Code Row
    JPanel qrRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));                // Create QR row panel with left FlowLayout
    qrRow.setOpaque(false);                                                          // Make QR row transparent

    JLabel qrLabel = new JLabel("QR Code:");                                        // Create QR code label
    qrLabel.setFont(new Font("Times New Roman", Font.BOLD,16));                     // Set font for QR label
    qrField = new JTextField(17);                                                    // Create text field for QR code input with width 17

    qrRow.add(qrLabel);                                                              // Add QR label to QR row
    qrRow.add(qrField);                                                              // Add QR text field to QR row

    qrField.addActionListener(e -> startBtn.doClick());
    
    rightPanel.add(qrRow, gbcRight);                                                // Add QR row to right panel

    // 2️⃣ Ambient Temp
    gbcRight.gridy++;                                                                // Next grid row
    temperatureLabel = new JLabel(" Ambient Temp: -- °C");                          // Create ambient temperature label
    temperatureLabel.setFont(new Font("Times New Roman", Font.BOLD, 14));           // Set font for ambient temp label
    temperatureLabel.setForeground(new Color(25, 200, 194));                        // Set text color (cyan-ish)
    rightPanel.add(temperatureLabel, gbcRight);                                    // Add ambient temp label to right panel

    // 3️⃣ MOSFET Temp
    gbcRight.gridy++;                                                              // Next grid row
    temperatureLabel1 = new JLabel(" MOSFET Temp: -- °C");                         // Create MOSFET temperature label
    temperatureLabel1.setFont(new Font("Times New Roman", Font.BOLD, 14));         // Set font for MOSFET temp label
    temperatureLabel1.setForeground(new Color(233, 30, 99));                       // Set text color (pink/red)
    rightPanel.add(temperatureLabel1, gbcRight);                                   // Add MOSFET temp label to right panel

    bottomPanel.add(rightPanel, BorderLayout.EAST);                                // Add right panel to east side of bottom panel

    // Add action listener for Enter button
    enterBtn.addActionListener(e -> {
    String name = usernameField.getText().trim();
    if (!name.isEmpty()) {
        currentUsername = name;
        currentUserLabel.setText("Current User: " + currentUsername);
        
        // 👉 Shift focus to QR Code field
        qrField.requestFocusInWindow();

    } else {
        JOptionPane.showMessageDialog(bottomPanel, "Please enter a username.");
    }
});


    // Add action listener for port dropdown selection
    portDropdown.addActionListener(e -> {
        int selectedIndex = portDropdown.getSelectedIndex();                       // Get selected index
        if (selectedIndex >= 0 && selectedIndex < detectedUSBPorts.size()) {       // Validate index range
            selectedPort = detectedUSBPorts.get(selectedIndex);                    // Set selectedPort object
            usbLabel.setText("USB Connected: " + selectedPort.getSystemPortName()); // Update USB label text
            usbLabel.setForeground(new Color(56, 142, 60));                        // Change USB label color to green (connected)
        }
    });
    
   /***************************************************************************************************************************************************************************************************************
    ******************************************************************************* Logic Part Begins Here ********************************************************************************************************
    **************************************************************************************************************************************************************************************************************/
    // Add action listener for Start button
    startBtn.addActionListener(e -> {
        totalPassed = 0;                                                           // Reset total passed count
        totalFailed = 0;                                                           // Reset total failed count
        evaluatedIndexes.clear();                                                  // Clear list of evaluated indexes

        passedLabel.setText("✔ Total Passed: 0");                                 // Reset passed label text
        failedLabel.setText("✘ Total Failed: 0");                                 // Reset failed label text
        statusLabel.setText("Status: --");                                        // Reset status label text
        statusLabel.setForeground(new Color(33, 33, 33));                         // Reset status label color

        String enteredUsername = usernameField.getText().trim();                   // Get trimmed username
        String qrText = qrField.getText().trim();                                 // Get trimmed QR code text

        if (enteredUsername.isEmpty()) {                                          // If username empty, show message and return
            JOptionPane.showMessageDialog(bottomPanel, "Please enter a username.");
            return;
        }

        if (qrText.isEmpty()) {                                                   // If QR code empty, show message and return
            JOptionPane.showMessageDialog(bottomPanel, "Please enter the QR code.");
            return;
        }

        currentQR = qrField.getText().trim();                                    // Save current QR code text

        currentUsername = enteredUsername;                                       // Update currentUsername variable
        currentUserLabel.setText("Current User: " + currentUsername);            // Update label for current user

        currentIndex = 1;                                                        // Reset current index to 1
        sendNextLabelToMCU();                                                    // Start testing process by sending label to MCU
        // ✅ After test starts, shift focus back to QR field for next scan
SwingUtilities.invokeLater(() -> qrField.requestFocusInWindow());

    });

    return bottomPanel;                                                            // Return the constructed bottom panel
}

private void startUSBDetectionTimer() {
    usbCheckTimer = new javax.swing.Timer(1500, e -> {
        SerialPort[] ports = SerialPort.getCommPorts();
        detectedUSBPorts.clear();

        for (SerialPort port : ports) {
            String portDesc = port.getDescriptivePortName().toLowerCase();
            if (portDesc.contains("usb") || portDesc.contains("ch340") || portDesc.contains("mindmotion")) {
                detectedUSBPorts.add(port);
            }
        }

        SwingUtilities.invokeLater(() -> {
            // Check if previously connected device is still there
            if (selectedPort != null) {
                boolean stillConnected = detectedUSBPorts.stream()
                        .anyMatch(p -> p.getSystemPortName().equals(selectedPort.getSystemPortName()));
                if (stillConnected) {
                    usbLabel.setText("USB Connected: " + selectedPort.getSystemPortName());
                    usbLabel.setForeground(new Color(56, 142, 60));
                    return; // Stay connected
                } else {
                    System.out.println("Previous device disconnected.");
                    selectedPort = null;
                    handshakeDone = false;
                    usbLabel.setText("USB: Not Connected");
                    usbLabel.setForeground(Color.RED);
                }
            }

            // No devices found
            if (detectedUSBPorts.isEmpty()) {
                usbLabel.setText("USB: Not Connected");
                usbLabel.setForeground(Color.RED);
                portDropdown.setVisible(false);
                portModel.removeAllElements();
                selectedPort = null;
                handshakeDone = false;
                return;
            }

            // Try handshake with all detected devices sequentially
            if (!handshakeDone) {
                for (SerialPort port : detectedUSBPorts) {
                    selectedPort = port;
                    boolean success = performHandshakeWithMCU();
                    if (success) {
                        handshakeDone = true;
                        usbLabel.setText("USB Handshake Successful: " + selectedPort.getSystemPortName());
                        usbLabel.setForeground(new Color(56, 142, 60));
                        portDropdown.setVisible(false);
                        portModel.removeAllElements();
                        break;
                    } else {
                        System.out.println("Handshake failed with " + port.getSystemPortName());
                        selectedPort = null;
                    }
                }

                if (!handshakeDone) {
                    usbLabel.setText("USB Handshake Failed");
                    usbLabel.setForeground(Color.RED);
                    portDropdown.setVisible(false);
                    portModel.removeAllElements();
                }
            }

            // Update GUI for multiple ports
            if (detectedUSBPorts.size() > 1) {
                portDropdown.setVisible(true);
                portModel.removeAllElements();
                for (SerialPort port : detectedUSBPorts) {
                    portModel.addElement(port.getSystemPortName() + " - " + port.getDescriptivePortName());
                }
            }
        });
    });

    usbCheckTimer.start();
}

private void promptUserToSelectPort() {
    String[] portOptions = detectedUSBPorts.stream()
        .map(port -> port.getSystemPortName() + " - " + port.getDescriptivePortName())
        .toArray(String[]::new);

    String selectedValue = (String) JOptionPane.showInputDialog(
        this,
        "Multiple USB ports detected. Please select one:",
        "Select USB Port",
        JOptionPane.QUESTION_MESSAGE,
        null,
        portOptions,
        portOptions[0]
    );

    if (selectedValue != null) {
        for (SerialPort port : detectedUSBPorts) {
            if (selectedValue.startsWith(port.getSystemPortName())) {
                selectedPort = port;
                usbLabel.setText("USB Connected: " + selectedPort.getSystemPortName());
                usbLabel.setForeground(new Color(56, 142, 60));
                break;
            }
        }
    } else {
        selectedPort = null;
        usbLabel.setText("USB: Not Connected");
        usbLabel.setForeground(Color.RED);
    }
}


private boolean performHandshakeWithMCU() {
    if (selectedPort == null || !selectedPort.openPort()) {
        System.out.println("Failed to open port for handshake.");
        return false;
    }

    selectedPort.setBaudRate(9600);
    try {
        Thread.sleep(300);  // Give port some time to settle
    } catch (InterruptedException e) {
        e.printStackTrace();
    }

    try {
        selectedPort.writeBytes(new byte[]{'%'}, 1);  // Send handshake byte
        System.out.println("Sent handshake '%' to MCU");

        long startTime = System.currentTimeMillis();
        byte[] buffer = new byte[1];

        while (System.currentTimeMillis() - startTime < 2000) {
            if (selectedPort.bytesAvailable() > 0) {
                int read = selectedPort.readBytes(buffer, 1);
                if (read == 1 && buffer[0] == '*') {
                    System.out.println("Handshake successful: received '*'");
                    return true;
                }
            }
            Thread.sleep(100);
        }

        System.out.println("Handshake failed: no response from MCU.");
        return false;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    } finally {
        selectedPort.closePort();  // Always close after handshake
    }
}

    
  
   
 
private void sendNextLabelToMCU() {
    if (!handshakeDone) {                                                                 // If handshake is not done with MCU, warn user and exit
        JOptionPane.showMessageDialog(this, "Handshake not done. Please reconnect device.");
        return;
    }

    JSONArray tabs = project.getJSONArray("tabs");                                        // Fetch all tabs from the main project JSON
    byte[] packet = new byte[16];                                                         // Create a byte array of size 16 to hold packet data

    // --- Only work with the currently selected tab ---
    int activeTabIndex = tabbedPane.getSelectedIndex();                                   // Get index of currently selected tab
    if (activeTabIndex < 0 || activeTabIndex >= tabs.length()) {                          // Validate tab index
        JOptionPane.showMessageDialog(this, "No active tab selected.");                   // Show error if no valid tab is selected
        return;
    }

    JSONObject activeTab = tabs.getJSONObject(activeTabIndex);                            // Get the JSON object of the selected tab
    JSONArray labels = activeTab.optJSONArray("labels");                                  // Get label array from selected tab
    if (labels == null || labels.length() == 0) {                                         // If no labels found in this tab
        JOptionPane.showMessageDialog(this, "Active tab has no labels to test.");
        return;
    }
    // --------------------------------------------------

    if (selectedPort == null || !selectedPort.openPort()) {                               // Check and open selected serial port
        JOptionPane.showMessageDialog(this, "Could not open COM port.");                  // Show error if unable to open port
        return;
    }

    selectedPort.setBaudRate(9600);                                                       // Set baud rate for communication with MCU
    try {
        Thread.sleep(200);                                                                // Delay to stabilize the port before communication
    } catch (InterruptedException e) {
        e.printStackTrace();                                                              // Print error in case thread sleep is interrupted
    }

    try {
        for (int i = 0; i < labels.length(); i++) {                                       // Loop through all labels in the selected tab
            JSONObject label = labels.getJSONObject(i);                                   // Get individual label JSON object

            int index = label.optInt("index", -1);                                        // Get the index of this label
            if (evaluatedIndexes.contains(index)) continue;                               // Skip label if it has already been processed

            try {
                // -------------------- Fetching parameters from JSON -----------------------
                JSONObject tol = label.optJSONObject("tolerance");                        // Get "tolerance" object from label

                double voltage = tol != null && tol.has("voltage(v)") ? 
                    tol.getJSONObject("voltage(v)").optDouble("value", 0) : 0;               // Get voltage value

                double current = tol != null && tol.has("current(a)") ? 
                    tol.getJSONObject("current(a)").optDouble("value", 0) : 0;               // Get current value

                double volTol = tol != null && tol.has("voltage(v)") ? 
                    tol.getJSONObject("voltage(v)").optDouble("tolerance", 0) : 0;           // Get voltage tolerance

                double curTol = tol != null && tol.has("current(a)") ? 
                    tol.getJSONObject("current(a)").optDouble("tolerance", 0) : 0;           // Get current tolerance
                
                int ldrStatus = tol != null && tol.has("ldr") ? 
                    tol.getJSONObject("ldr").optInt("enabled", 0) : 0;                    // Get LDR status (enabled/disabled)

                int ldrValue = tol != null && tol.has("ldr") ? 
                    tol.getJSONObject("ldr").optInt("value", 0) : 0;                       // Get LDR Value

                double ldrTol = tol != null && tol.has("ldr") ? 
                    tol.getJSONObject("ldr").optDouble("tolerance", 0) : 0;                     // Get LDR tolerance

                int ldrStart = tol != null && tol.has("ldr") ? 
                    tol.getJSONObject("ldr").optInt("start", 0) : 0;                        // Get LDR startIndex
                
                int ldrEnd = tol != null && tol.has("ldr") ? 
                    tol.getJSONObject("ldr").optInt("end", 0) : 0;                          // Get LDR endIndex

               // int fTol = tol != null && tol.has("falana") ? 
                //    tol.getJSONObject("falana").optInt("tolerance", 0) : 0;                // Get extra parameter "falana" (if used)

               // int tTol = tol != null && tol.has("thikana") ? 
               //     tol.getJSONObject("thikana").optInt("tolerance", 0) : 0;               // Get extra parameter "thikana" (if used)

                System.out.println("Voltage: "+voltage+" Current: "+current+" VolTol: "+volTol+" CurrentTol: "+curTol+" Ldr Value: "+ ldrValue+" Ldr Tol: "+ldrTol+" LDR Status: "+ldrStatus );            // Print values for debugging

                // ------------------- Convert voltage/current to ADC values ----------------
                int voltageADC = (int) (voltage * 143.7193);                              // Convert voltage to ADC value using scale factor
                double vShunt = current * 0.033;                                           // Calculate voltage drop over shunt
                double voltageGain = vShunt * 11;                                          // Amplify shunt voltage using gain
                int currentADC = (int) (voltageGain * 819.2);                              // Convert amplified voltage to ADC

                voltageADC = Math.max(0, Math.min(4096, voltageADC));                     // Clamp voltage ADC to range 0–4096
                currentADC = Math.max(0, Math.min(4096, currentADC));                     // Clamp current ADC to range 0–4096

                // ------------------- Construct the 16-byte packet --------------------------
                packet[0] = '$';                                                           // Start byte
                packet[1] = (byte) ((voltageADC >> 8) & 0xFF);                             // Voltage high byte
                packet[2] = (byte) (voltageADC & 0xFF);                                    // Voltage low byte
                packet[3] = (byte) ((currentADC >> 8) & 0xFF);                             // Current high byte
                packet[4] = (byte) (currentADC & 0xFF);                                    // Current low byte
                packet[5] = (byte) index;                                                  // Label index
                packet[6] = (byte) ldrStatus;                                               // LDR Status
                packet[7] = (byte) ldrStart;                                               // LDR start index
                packet[8] = (byte) ldrEnd;                                                 // LDR end index
                packet[9] = (byte) ((ldrValue >> 8) & 0xFF);                                               // LDR start index
                packet[10] = (byte) (ldrValue & 0xFF);                                                 // LDR end index

                for (int j = 11; j < 15; j++) packet[j] = 0;                                 // Fill remaining packet bytes with 0
                packet[15] = '~';                                                          // End byte

                // ------------------ Print the packet being sent ---------------------------
                System.out.print("Sending packet: ");
                for (byte b : packet) {
                    System.out.printf("0x%02X ", b);
                }
                System.out.println();

                selectedPort.writeBytes(packet, packet.length);                            // Send packet to MCU
                Thread.sleep(50);                                                          // Small delay after sending
                selectedPort.flushIOBuffers();                                             // Clear serial buffers

                // ------------------- Wait for response with timeout ------------------------
                byte[] response = new byte[16];                                            // Response buffer
                boolean startByteReceived = false;
                long startTime = System.currentTimeMillis();
                long timeout = 6000;                                                       // Set timeout to 3 seconds

                while (System.currentTimeMillis() - startTime < timeout) {                 // Read until timeout
                    byte[] startByte = new byte[1];
                    if (selectedPort.readBytes(startByte, 1) == 1 && startByte[0] == '$') {
                        response[0] = startByte[0];                                        // Valid start byte received
                        startByteReceived = true;
                        break;
                    }
                }

                if (!startByteReceived) {                                                  // If no valid start byte received
                    JOptionPane.showMessageDialog(this, "Timeout: No response from MCU for label index " + index);
                    SwingUtilities.invokeLater(() -> markParametersAsFail(index, "Timeout"));
                    continue;
                }

                // ------------------ Read rest of the response packet -----------------------vvvvv
                int bytesRead = 1;
                while (bytesRead < 16) {
                    byte[] temp = new byte[16 - bytesRead];                                // Read remaining bytes
                    int n = selectedPort.readBytes(temp, temp.length);
                    if (n > 0) {
                        System.arraycopy(temp, 0, response, bytesRead, n);                 // Append read bytes to response array
                        bytesRead += n;
                    }
                }

                // ------------------ Print and validate response ----------------------------
                System.out.print("Received packet: ");
                for (byte b : response) { System.out.printf("0x%02X ", b); }
                System.out.println();
                System.out.printf("Start byte: 0x%02X, End byte: 0x%02X\n", response[0], response[15]);

                if (response[0] == '$' && response[15] == '~') {                            // Check packet framing
                    int respIndex = response[5] & 0xFF;                                    // Extract index from response
                    if (respIndex == index) {                                              // Index matches – process response
                        processMCUResponse(index, response);                               // Pass to processor
                    } else {
                        JOptionPane.showMessageDialog(this, "Index mismatch! Sent: " + index + " Received: " + respIndex);
                        SwingUtilities.invokeLater(() -> markParametersAsFail(index, "Index Mismatch"));
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid response from MCU");      // Invalid start or end byte
                    SwingUtilities.invokeLater(() -> markParametersAsFail(index, "Invalid Response"));
                    continue;
                }

                Thread.sleep(200);                                                         // Small delay between packets
                currentIndex++;                                                            // Move to next label index
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error at index " + index + ": " + ex.getMessage());
            }
        }
    } finally {
        selectedPort.closePort();                                                          // Ensure port is closed after process
    }

    SwingUtilities.invokeLater(() ->                                                      // Show completion message after all tests
        JOptionPane.showMessageDialog(this, "All tests completed.")
    );

    qrField.setText("");                                                                   // Clear the QR field if used
}




private void markParametersAsFail(int index, String reason) {
    JLabel vLabel = voltageStatusMap.get(index);
    JLabel cLabel = currentStatusMap.get(index);
    JLabel lLabel = ldrStatusMap.get(index);
   // JLabel fLabel = falanaStatusMap.get(index);
  //  JLabel tLabel = thikanaStatusMap.get(index);

    if (vLabel != null) { vLabel.setText("FAIL"); vLabel.setForeground(Color.RED.darker()); }
    if (cLabel != null) { cLabel.setText("FAIL"); cLabel.setForeground(Color.RED.darker()); }
    if (lLabel != null) { lLabel.setText("FAIL"); lLabel.setForeground(Color.RED.darker()); }
   // if (fLabel != null) { fLabel.setText("FAIL"); fLabel.setForeground(Color.RED.darker()); }
   // if (tLabel != null) { tLabel.setText("FAIL"); tLabel.setForeground(Color.RED.darker()); }

    JTextField vField = voltageFieldMap.get(index);
    JTextField cField = currentFieldMap.get(index);
    JTextField lField = ldrFieldMap.get(index);
  //  JTextField fField = falanaFieldMap.get(index);
   // JTextField tField = thikanaFieldMap.get(index);

    if (vField != null) vField.setText("0");
    if (cField != null) cField.setText("0");
    if (lField != null) lField.setText("0");
  //  if (fField != null) fField.setText("0");
   // if (tField != null) tField.setText("0");

    // ✅ Fetch correct names from project JSON
    JSONArray tabs = project.getJSONArray("tabs");
    int activeTabIndex = tabbedPane.getSelectedIndex();
    String projectName = project.optString("name", "Unknown Project");
    String tabName = "Unknown Tab";
    String labelName = "Label-" + index;

    if (activeTabIndex >= 0 && activeTabIndex < tabs.length()) {
        JSONObject tab = tabs.getJSONObject(activeTabIndex);
        tabName = tab.optString("tabName", tab.optString("name", "Tab"));

        JSONArray labels = tab.optJSONArray("labels");
        if (labels != null) {
            for (int i = 0; i < labels.length(); i++) {
                JSONObject lbl = labels.getJSONObject(i);
                if (lbl.optInt("index", -1) == index) {
                    labelName = lbl.optString("labelName", lbl.optString("name", "Label-" + index));
                    break;
                }
            }
        }
    }

    // ✅ Excel logging with actual names
    ExcelLogger.logResult(
        currentUsername, currentQR,
        projectName, tabName, labelName,
        0.0, 0.0, 0.0, 0.0, 0.0,0.0,0.0,
        "FAIL", tabPassCount, tabFailCount,
        reason
    );

    // Update evaluation counters
    evaluateAndUpdateStatus(index);
}





private void processMCUResponse(int index, byte[] response) {
    // Basic packet validation
    if (response.length != 16 || response[0] != '$' || response[15] != '~') {
        JOptionPane.showMessageDialog(this, "Invalid packet format from MCU");
        return;
    }

    // Extract values from response
    int respVoltage  = ((response[1] & 0xFF) << 8) | (response[2] & 0xFF);
    int respCurrent  = ((response[3] & 0xFF) << 8) | (response[4] & 0xFF);
    int respIndex    = response[5] & 0xFF;
    int respLdr      = response[6] & 0xFF;
    int respError    = response[7] & 0xFF; 
    int respAmbTemp  = ((response[9] & 0xFF) << 8) | (response[10] & 0xFF);
    int respMosTemp  = ((response[11] & 0xFF) << 8) | (response[12] & 0xFF);  

    // Check index
    if (respIndex != index) {
        JOptionPane.showMessageDialog(this, "Index mismatch! Sent " + index + ", got " + respIndex);
        return;
    }

    // Convert to real-world values
    double vReal = respVoltage / 143.7193;
    double vShuntIn = (respCurrent / 819.2) / 11.0;
    double currentReal = vShuntIn / 0.033;

    // Update UI
    SwingUtilities.invokeLater(() -> {
        displayOutputForLabel(index, vReal, currentReal, respLdr);
        temperatureLabel.setText("Ambient Temp: " + respAmbTemp + " °C");
        temperatureLabel1.setText("MOS Temp: " + respMosTemp + " °C");
    });

    // --- Error Handling ---
    String errorMsg = decodeErrors(respError);

    if (!errorMsg.isEmpty()) {  // Show dialog only if a real error exists
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "Errors detected:\n" + errorMsg,
                "MCU Error",
                JOptionPane.ERROR_MESSAGE);
        });
    }
}

private String decodeErrors(int respError) {
    StringBuilder sb = new StringBuilder();

    if (respError == 0x01) {
        // No error at all
        return ""; // Return empty string so no dialog shows
    }

    // Check each error bit
    if ((respError & 0x02) != 0) sb.append("Short Circuit\n");
    if ((respError & 0x04) != 0) sb.append("Input Over Voltage\n");
    if ((respError & 0x08) != 0) sb.append("Input Under Voltage\n");
    if ((respError & 0x10) != 0) sb.append("Ambient Over Temperature\n");
    if ((respError & 0x20) != 0) sb.append("MOSFET Over Temperature\n");
    //if ((respError & 0x40) != 0) sb.append("Reserved (0x40)\n");
        //if ((respError & 0x80) != 0) sb.append("Reserved (0x80)\n");

    return sb.toString().trim(); // Returns empty if no relevant error bits are set
}



private void showAndCompare(int index, Map<Integer, JTextField> fieldMap, Map<Integer, JLabel> statusMap, double value, double min,double tol, String unit) {
    JTextField field = fieldMap.get(index);
    JLabel status = statusMap.get(index);
    
    System.out.println("min"+min);
        System.out.println("tol"+tol);
        System.out.println("value"+value);

    if (field != null) {
        field.setText(String.format("%.2f %s", value, unit));
    }
    if (status != null) {
        boolean pass = value >= min;
        status.setText(pass ? "PASS" : "FAIL");
        status.setForeground(pass ? Color.GREEN.darker() : Color.RED.darker());
    }
    if (status != null) {
        double lowerBound = min - (min * tol / 100.0);
        double upperBound = min + (min * tol / 100.0);
        
        boolean pass = value >= lowerBound && value <= upperBound;

        status.setText(pass ? "PASS" : "FAIL");
        status.setForeground(pass ? Color.GREEN.darker() : Color.RED.darker());
    }
}


private void displayOutputForLabel(int index, double voltage, double current, int ldr) {
    JSONArray tabs = project.getJSONArray("tabs");

    // Only look at the currently active tab
    int activeTabIndex = tabbedPane.getSelectedIndex();
    if (activeTabIndex < 0 || activeTabIndex >= tabs.length()) {
        System.out.println("No active tab selected while updating index " + index);
        return;
    }
    

    JSONObject tab = tabs.getJSONObject(activeTabIndex);
    JSONArray labels = tab.optJSONArray("labels");
    if (labels == null) {
        System.out.println("Active tab has no labels; ignoring index " + index);
        return;
    }

    for (int i = 0; i < labels.length(); i++) {
        JSONObject label = labels.getJSONObject(i);
        int labelIndex = label.optInt("index", -1);

        if (labelIndex == index) {
            JSONObject tolerance = label.optJSONObject("tolerance");
            if (tolerance == null) {
                System.err.println("No tolerance defined for index: " + index);
                return;
            }

            double vMin = tolerance.optJSONObject("voltage(v)") != null ? tolerance.optJSONObject("voltage(v)").optDouble("value", 0) : 0;
            double cMin = tolerance.optJSONObject("current(a)") != null ? tolerance.optJSONObject("current(a)").optDouble("value", 0) : 0;
            double curTol = tolerance.optJSONObject("current(a)") != null ? tolerance.optJSONObject("current(a)").optDouble("tolerance", 0) : 0;
            double volTol = tolerance.optJSONObject("voltage(v)") != null ? tolerance.optJSONObject("voltage(v)").optDouble("tolerance", 0) : 0;
            double ldrMin   = tolerance.optJSONObject("ldr")     != null ? tolerance.optJSONObject("ldr").optDouble("value", 0) : 0;
            double ldrTol = tolerance.optJSONObject("ldr") != null ? tolerance.optJSONObject("ldr").optDouble("tolerance", 0) : 0;
           // double fMin = tolerance.optJSONObject("falana")  != null ? tolerance.optJSONObject("falana").optDouble("value", 0) : 0;
           // double tMin = tolerance.optJSONObject("thikana") != null ? tolerance.optJSONObject("thikana").optDouble("value", 0) : 0;
           // double fTol = tolerance.optJSONObject("falana") != null ? tolerance.optJSONObject("falana").optDouble("tolerance", 0) : 0;
           //  double tTol = tolerance.optJSONObject("thikana") != null ? tolerance.optJSONObject("thikana").optDouble("tolerance", 0) : 0;

           //  Fetch project and tab info
String projectName = project.optString("name", "Unknown Project");
// Corrected version - use fallback to "name" if custom key not found
String tabName = tab.optString("tabName", tab.optString("name", "Tab"));
String labelName = label.optString("labelName", label.optString("name", "Label"));



//  Extract input values from tolerance
double inputVoltage = vMin;
double inputCurrent = cMin;
double inputLDR = ldrMin;

//  Output values are from MCU
double outputVoltage = voltage;
double outputCurrent = current;
double outputLDR = ldr;

//  Determine PASS/FAIL for entire label
//  Instead of reading the JLabel text:
boolean vPass = (voltage >= vMin - (vMin * volTol / 100.0)) && (voltage <= vMin + (vMin * volTol / 100.0));
boolean cPass = (current >= cMin - (cMin * curTol / 100.0)) && (current <= cMin + (cMin * curTol / 100.0));
boolean lPass = (ldr >= ldrMin - (ldrMin * ldrTol / 100.0)) && (ldr <= ldrMin + (ldrMin * ldrTol / 100.0));

// Overall status
String status = (vPass && cPass && lPass) ? "PASS" : "FAIL";


// Call Excel Logger
ExcelLogger.logResult(
        currentUsername, currentQR,
        projectName, tabName, labelName,
        (Double.isNaN(inputVoltage) ? 0.0 : inputVoltage),
        (Double.isNaN(outputVoltage) ? 0.0 : outputVoltage),
        (Double.isNaN(inputCurrent) ? 0.0 : inputCurrent),
        (Double.isNaN(outputCurrent) ? 0.0 : outputCurrent),
        (Double.isNaN(outputLDR) ? 0.0 : outputLDR),volTol,curTol,
        status, tabPassCount, tabFailCount,
        "Measured"   //  default reason
);
 
            SwingUtilities.invokeLater(() -> {
                // Update only the components for this index (these are the same maps you already fill in createTabPanelWithLabels)
                showAndCompare(index, voltageFieldMap, voltageStatusMap, voltage, vMin,volTol , "V");
                showAndCompare(index, currentFieldMap, currentStatusMap, current, cMin,curTol, "A");
                showAndCompare(index, ldrFieldMap,     ldrStatusMap,     ldr,     ldrMin,ldrTol, " ");
                //Replace 25.6 and 9.8 with real values if/when available
              //  showAndCompare(index, falanaFieldMap,  falanaStatusMap,  25.6,    fMin,fTol, "x");
              //  showAndCompare(index, thikanaFieldMap, thikanaStatusMap, 9.8,     tMin,tTol ,"y"); 
                
                /* ye 10 basically +-10% tolerance dikha rha hai
                showAndCompare(index, voltageFieldMap, voltageStatusMap, voltage, vMin, 10.0, "V");
showAndCompare(index, currentFieldMap, currentStatusMap, current, cMin, 10.0, "A");
showAndCompare(index, ldrFieldMap,     ldrStatusMap,     ldr,     ldrMin, 10.0, " ");
showAndCompare(index, falanaFieldMap,  falanaStatusMap,  25.6,    fMin,   10.0, "x");
showAndCompare(index, thikanaFieldMap, thikanaStatusMap, 9.8,     tMin,   10.0, "y");
*/

                // Evaluate this label's overall status
                evaluateAndUpdateStatus(index);
            });

            return; // Updated; exit
        }
    }

    // If the index isn't part of the current tab, just ignore silently (no popup)
    System.out.println("Index " + index + " not in active tab. Ignoring response.");
}

private void resetTabStatus() {
    tabPassCount = 0;
    tabFailCount = 0;
    totalPassed = 0;
    totalFailed = 0;
    evaluatedIndexes.clear();
    passStatus = false;

    SwingUtilities.invokeLater(() -> {
        passedLabel.setText("✔ Total Passed: 0");
        failedLabel.setText("✘ Total Failed: 0");
        statusLabel.setText("Status: -");
        statusLabel.setForeground(new Color(33, 33, 33)); // neutral color
    });
}


private void evaluateAndUpdateStatus(int index) {
    if (evaluatedIndexes.contains(index)) return;

    boolean vPass = "PASS".equalsIgnoreCase(voltageStatusMap.get(index).getText());
    boolean cPass = "PASS".equalsIgnoreCase(currentStatusMap.get(index).getText());
    boolean lPass = "PASS".equalsIgnoreCase(ldrStatusMap.get(index).getText());
   // boolean fPass = "PASS".equalsIgnoreCase(falanaStatusMap.get(index).getText());
   // boolean tPass = "PASS".equalsIgnoreCase(thikanaStatusMap.get(index).getText());

    boolean allPass = vPass && cPass && lPass; //&& fPass && tPass;

    evaluatedIndexes.add(index);

    if (allPass) {
        totalPassed++;
    } else {
        totalFailed++;
    }

    // ✅ Check if all labels in current tab have been evaluated
    JSONArray tabs = project.getJSONArray("tabs");
    int activeTabIndex = tabbedPane.getSelectedIndex();
    JSONObject activeTab = tabs.getJSONObject(activeTabIndex);
    JSONArray labels = activeTab.optJSONArray("labels");

    if (evaluatedIndexes.size() == labels.length()) {
    if (totalFailed == 0) {
        tabPassCount++;
        passStatus = true;
    } else {
        tabFailCount++;
        passStatus = false;
    }

    // ✅ Log tab status in Excel
    String tabName = activeTab.optString("tabName", activeTab.optString("name", "Tab"));
    String projectName = project.optString("name", "Unknown Project");
    ExcelLogger.logTabStatus(projectName, currentQR, passStatus);


    // Reset counters for next tab
    totalPassed = 0;
    totalFailed = 0;
    evaluatedIndexes.clear();
}

    SwingUtilities.invokeLater(() -> {
    statusLabel.setText("Status: " + (passStatus ? "PASS" : "FAIL"));
    statusLabel.setForeground(passStatus ? new Color(56, 142, 60) : new Color(211, 47, 47));
    passedLabel.setText("✔ Total Passed: " + tabPassCount);
    failedLabel.setText("✘ Total Failed: " + tabFailCount);
});

}
}
