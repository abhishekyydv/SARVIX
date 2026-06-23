import javax.swing.*;                                               // GUI components like JFrame, JPanel, JButton, etc.
import org.json.JSONArray;                                          // For working with JSON arrays
import org.json.JSONObject;                                         // For working with JSON objects
import java.awt.*;                                                  // GUI drawing utilities (Color, Graphics, Layouts)
import java.util.*;                                                 // Utility classes like ArrayList, HashMap, etc.
import java.io.File;                                                // File handling (read/write files)
import java.util.Iterator;                                          // Iterator for looping through collections
import com.fazecast.jSerialComm.SerialPort;                         // Serial communication library (COM/USB ports)
import java.awt.event.ActionEvent;
import javax.swing.border.Border;
import javax.swing.event.ChangeEvent;                               // Event class for slider changes
import javax.swing.event.ChangeListener;                            // Listener interface for handling slider change events

//----------Class Declaration----------------------
public class UserProjectUI extends JPanel {                         // Main UI panel for the user project interface
   

//--------------Variables Sections-----------------
    private java.util.Timer responseTimer = new java.util.Timer();
    private byte[] rxBuffer = new byte[128];
    private int rxIndex = 0;
    private int currentIndex = 1;                                   // Tracks the current test/index/tab being evaluated
    private JTextField usernameField;                               // Input field for username
    private JTextField qrField;                                     // Input field for QR code
    private JLabel currentUserLabel;                                // Displays currently logged-in user
    private JLabel usbLabel;                                        // Displays USB connection status
    private JLabel passedLabel;                                     // Displays total passed units count
    private JLabel failedLabel;                                     // Displays total failed units count
    private JLabel statusLabel;                                     // Displays current test status (pass/fail)
    private JPanel centerPanel;
    private JLabel temperatureLabel;                                // Displays system or environment temperature
    private JLabel temperatureLabel1;                               // Additional temperature display mosfet
    private JLabel systemVoltageLabel;                               // System Voltage
    private int responsesReceived = 0;
    private JButton startBtn;
    private int totalLabels = 0;
    private boolean isTestRunning = false;
   
    private boolean autoMode = true;

    private volatile boolean isListening = false;

//  Handshake Config (GLOBAL)
private double currSenseRes;
private double voltDivR1;
private double voltDivR2;
private double mcuRefVolt;
private double ntcNomRes;
private double ntcR2Res;
private double ntcBeta;
private double maxOutChan;
private double maxLdrChan;
private double adcRes;
private double currGainInt;

private double voltDivFactor;
     private double currSenseOhm;
    
    private boolean isWaitingResponse = false;
    private int waitingIndex = -1;
    private java.util.TimerTask currentTask;
    private JSONArray currentLabels;
    
    
    private boolean handshakeDone = false;                          // Track handshake status
    
   // private javax.swing.Timer usbCheckTimer;                        // Timer to periodically check for USB device connection
   // private String lastDetectedPort = "";                           // Stores the last detected serial port
    private SerialPort selectedPort;                                // Used for reading/writing to selected serial port
    private java.util.List<SerialPort> detectedUSBPorts =           // List of all detected USB (COM) ports
        new ArrayList<>();
    //private boolean portSelectionShown = false;                     // Tracks if port selection dropdown has been shown
    private JComboBox<String> portDropdown = new JComboBox<>();     // Dropdown to show/select available ports
    private DefaultComboBoxModel<String> portModel =                // Model used by dropdown to populate port names
        new DefaultComboBoxModel<>();

    private int totalPassed = 0;                                    // Total units passed across all tabs
    private int totalFailed = 0;                                    // Total units failed across all tabs

private Map<String, JLabel> ldrDynamicStatusMap = new HashMap<>();
    private Map<String, JTextField> ldrDynamicFieldMap = new HashMap<>();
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
    private MainUI parent;

    private JTabbedPane tabbedPane;                                 // Tabbed pane to hold UI for multiple test cases or boards


/************************************************Constructor********************************************************
 *******************************UI panel for a user's project*****************************************************
 *****************************************************************************************************************/
  public UserProjectUI(
        MainUI parent,
        String projectName)
{
    this.parent = parent;                                   // Constructor to initialize UI based on given project name

    setLayout(new BorderLayout(15, 15));                                      // Set layout manager with horizontal & vertical gaps
    setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));               // Add padding around the panel
    setBackground(new Color(240, 244, 248)); // light modern bg                                       // Set background color to dark teal shade

    this.project = ProjectManager.loadProject(projectName);                   // Load project JSON configuration using project manager
    
    if (project == null) {                                                    // If loading failed:
        add(new JLabel("Failed to load project."), BorderLayout.CENTER);      // Show error message
        return;                                                                // Exit constructor
    }
    
    //LOAD today's pass/fail from Excel
int[] stats = ExcelLogger.getTodayStats(project.optString("name"));

tabPassCount = stats[0];
tabFailCount = stats[1];

System.out.println("Loaded from Excel -> Pass: " + tabPassCount + " Fail: " + tabFailCount);

    JPanel topPanel = new JPanel(new BorderLayout());                         // Create top panel with BorderLayout for heading/home
    //topPanel.setBackground(new Color(79, 70, 229)); // indigo modern 
    topPanel.setBackground(Color.WHITE);// Match background color
    //topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));      // Add inner padding to top panel
    //topPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
    topPanel.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230,230,230)),
    BorderFactory.createEmptyBorder(14, 18, 14, 18)
));

    JButton homeBtn = new JButton("🏠");                                       // Create home button with house emoji
    homeBtn.setFocusPainted(false);                                           // Remove focus border
    homeBtn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));               // Set emoji-friendly font
    //homeBtn.setBackground(Color.BLUE);
    homeBtn.setBackground(new Color(245,245,255));
homeBtn.setForeground(new Color(79, 70, 229));
homeBtn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
homeBtn.setOpaque(true);                           // Light blue background
   // homeBtn.setForeground(Color.WHITE);                                       // White text color
    homeBtn.setForeground(new Color(79, 70, 229));
    homeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));        // Change cursor to hand on hover
    homeBtn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));         // Padding around the button text
    // ===== SARVIX LOGO =====
ImageIcon sarvixIcon = new ImageIcon(
    getClass().getResource("/resources/sarvixLogo.png")
);

Image sarvixImg = sarvixIcon.getImage().getScaledInstance(
    130, 40, Image.SCALE_SMOOTH
);

JLabel logoLabel = new JLabel(new ImageIcon(sarvixImg));
logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

   homeBtn.addActionListener(e -> {

    if (selectedPort != null &&
        selectedPort.isOpen())
    {
        selectedPort.closePort();
        handshakeDone = false;
    }

    parent.showHomePage();
});
                   // Close the current window

    JLabel heading = new JLabel("Project: " + project.getString("name"), JLabel.CENTER);  // Heading label with project name
    //heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
    heading.setFont(new Font("Colonna MT", Font.BOLD, 30));
    //heading.setForeground(Color.WHITE);             // Large bold font
    //heading.setForeground(Color.WHITE);   
    heading.setForeground(new Color(236, 72, 153));// White text

    topPanel.add(homeBtn, BorderLayout.WEST);                                // Place home button on the left
    topPanel.add(heading, BorderLayout.CENTER);                              // Place heading in the center
    topPanel.add(logoLabel, BorderLayout.EAST);

    add(topPanel, BorderLayout.NORTH);                                       // Add top panel to the top of the main panel

    tabbedPane = new JTabbedPane();                                          // Initialize tabbed pane (for dynamic tabs)
    tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
tabbedPane.setBackground(Color.WHITE);
tabbedPane.setForeground(new Color(60,60,60));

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

    //startUSBDetectionTimer();                                                // Begin periodic USB detection
    
    refreshPorts();
    
    //  Refresh COM ports every 1 second
javax.swing.Timer portRefreshTimer = new javax.swing.Timer(1000, e -> refreshPorts());
portRefreshTimer.start();

//  Close port safely when app exits
Runtime.getRuntime().addShutdownHook(new Thread(() -> {
    if (selectedPort != null && selectedPort.isOpen()) {
        selectedPort.closePort();
    }
}));
SwingUtilities.invokeLater(() -> {
    passedLabel.setText("✔ Total Passed: " + tabPassCount);
    failedLabel.setText("✘ Total Failed: " + tabFailCount);
});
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
        //  Read LDR config only once
if(labelsArray.length() > 0)
{
    JSONObject firstLabel = labelsArray.getJSONObject(0);
    JSONObject tol = firstLabel.optJSONObject("tolerance");

    if(tol != null && tol.has("ldr"))
    {
        JSONObject ldr = tol.getJSONObject("ldr");

        int enabled = ldr.optInt("enabled",0);
       // int start = ldr.optInt("start",0);
       // int end = ldr.optInt("end",0);

        //createDynamicLdrBoxes(enabled,start,end);
    }
}
        for (int i = 0; i < labelsArray.length(); i++) {                                  // Loop through each label object
            JSONObject labelObj = labelsArray.getJSONObject(i);                           // Get individual label JSON object
            String labelName = labelObj.optString("labelName", "Label");                  // Extract label name with fallback
            int index = labelObj.optInt("index", -1);                                      // Extract index (used as key for mapping)

            JPanel singleLabelPanel = new JPanel(new GridBagLayout());                    // Panel for a single label's data
            singleLabelPanel.setBackground(Color.WHITE);
singleLabelPanel.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(new Color(220,220,220),1,true),
    BorderFactory.createEmptyBorder(15,15,15,15)
));                                 // Set background white for contrast
            singleLabelPanel.setBorder(BorderFactory.createTitledBorder(
    BorderFactory.createLineBorder(new Color(200,200,200)),
    labelName,
    0, 0,
    new Font("Segoe UI", Font.BOLD, 14),
    new Color(79,70,229)
));      // Border title as the label name

            GridBagConstraints gbc = new GridBagConstraints();                             // Constraints for layout positioning
            gbc.insets = new Insets(5, 10, 5, 10);                                         // Padding between components
            gbc.anchor = GridBagConstraints.WEST;                                          // Align content to the left

          String[] outputFields = {"Voltage", "Current"};//, "LDR"};//, "Falana", "Thikana"};   // Define fields to be displayed for each label

            for (int j = 0; j < outputFields.length; j++) {                                // Loop through each output field
                gbc.gridx = 0;                                                             // Column 0 for field label
                gbc.gridy = j;                                                             // Row increases per field

                JLabel outLabel = new JLabel(outputFields[j] + ":");                      // Create label for the field
                outLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));             // Set font style for field name
                singleLabelPanel.add(outLabel, gbc);                                       // Add field label to panel

                gbc.gridx = 1;                                                             // Column 1 for value field
                JTextField valueField = new JTextField(9);                                 // Create non-editable text field for value
                valueField.setEditable(false);                                             // Disable editing
                valueField.setBackground(Color.WHITE);
valueField.setBorder(BorderFactory.createLineBorder(new Color(200,200,200),1,true));                       // Set light background
                valueField.setFont(new Font("Monospaced", Font.BOLD, 16));               // Set monospaced font for clarity
                singleLabelPanel.add(valueField, gbc);                                     // Add value field to panel

                gbc.gridx = 2;                                                             // Column 2 for status indicator
                JLabel statusLabel = new JLabel("—");                                      // Placeholder for status (e.g. OK or warning)
                statusLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));           // Set font for status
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
JSONObject tol = labelObj.optJSONObject("tolerance");

if(tol != null && tol.has("tolerance"))
{
    tol = tol.getJSONObject("tolerance");
}
if(tol != null && tol.has("ldr"))
{
    JSONObject ldr = tol.getJSONObject("ldr");

    int enabled = ldr.optInt("enabled",0);

    JSONObject values = ldr.optJSONObject("values");

    if(enabled == 1 && values != null)
    {
        JPanel ldrGrid = new JPanel(new GridLayout(0,3,5,3));
        ldrGrid.setBackground(Color.WHITE);

        for(String key : values.keySet())
        {
            int l = Integer.parseInt(key);

            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT,2,0));
            row.setBackground(new Color(250,250,250));

            JSONObject obj = values.getJSONObject(key);

// name fetch from JSON
String ldrName = obj.optString("name", "LDR");

JLabel name = new JLabel(ldrName + " " + l);
name.setFont(new Font("Monospaced", Font.BOLD, 12));
            name.setFont(new Font("Monospaced", Font.BOLD, 12));

            JTextField value = new JTextField(5);
            value.setEditable(false);

            JLabel status = new JLabel("-");
            status.setForeground(Color.ORANGE);

            row.add(name);
            row.add(value);
            row.add(status);

            ldrGrid.add(row);

            String mapKey = index + "_" + l;

            ldrDynamicFieldMap.put(mapKey, value);
            ldrDynamicStatusMap.put(mapKey, status);
        }

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 3;

        singleLabelPanel.add(ldrGrid, gbc);

        gbc.gridwidth = 1;
    }
}
            gridPanel.add(singleLabelPanel);                                               // Add the complete label panel to the grid
        }
    }

    JScrollPane scrollPane = new JScrollPane(gridPanel);                                   // Add scroll capability for the grid
    scrollPane.setBorder(null);                                                            // Remove default scroll pane border
    scrollPane.getVerticalScrollBar().setUnitIncrement(15);                                // Smoother scrolling
    JPanel wrapper = new JPanel(new BorderLayout());
wrapper.setBackground(new Color(245,248,255));

wrapper.add(scrollPane, BorderLayout.CENTER);

mainPanel.add(wrapper, BorderLayout.CENTER);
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
    bottomPanel.setBackground(new Color(240, 244, 248));
bottomPanel.setBorder(BorderFactory.createMatteBorder(1,0,0,0,new Color(220,220,220)));                                    // Set background color for bottom panel //237,227,233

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
    //portDropdown.setVisible(false);                                                      // Initially hide port dropdown
    Dimension size = new Dimension(210, 25);                                             // Define preferred size for dropdown
    portDropdown.setPreferredSize(size);                                                 // Set preferred size for port dropdown
    leftPanel.add(portDropdown, gbc);                                                    // Add port dropdown to left panel

    bottomPanel.add(leftPanel, BorderLayout.WEST);                                       // Add left panel to west side of bottom panel
    
    gbc.gridy++;
JButton connectBtn = new JButton("Connect");
connectBtn.setBackground(new Color(59,130,246));
connectBtn.setForeground(Color.WHITE);
connectBtn.setFocusPainted(false);
connectBtn.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));
JButton disconnectBtn = new JButton("Disconnect");
disconnectBtn.setBackground(new Color(239,68,68));
disconnectBtn.setForeground(Color.WHITE);
disconnectBtn.setFocusPainted(false);
disconnectBtn.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));

JButton refreshBtn = new JButton("⟳");   //  refresh icon
refreshBtn.setPreferredSize(new Dimension(40, 30)); 
refreshBtn.setContentAreaFilled(false);
refreshBtn.setBorder(BorderFactory.createLineBorder(new Color(200,200,200),1,true));
refreshBtn.setOpaque(true);
refreshBtn.setBackground(Color.WHITE);
refreshBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 13));
refreshBtn.setFocusPainted(false);
refreshBtn.setToolTipText("Refresh Ports");

disconnectBtn.setEnabled(false);

JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
btnPanel.setOpaque(false);
btnPanel.add(connectBtn);
btnPanel.add(disconnectBtn);
btnPanel.add(refreshBtn);


leftPanel.add(btnPanel, gbc);



disconnectBtn.addActionListener(e -> {

    // STOP LISTENER FIRST
isListening = false;

try { Thread.sleep(100); } catch(Exception ex) {}

if (selectedPort != null && selectedPort.isOpen()) {
    selectedPort.closePort();
    selectedPort = null;   // VERY IMPORTANT
}

    handshakeDone = false;

    usbLabel.setText("USB: Not Connected");
    usbLabel.setForeground(Color.RED);

    connectBtn.setEnabled(true);
    disconnectBtn.setEnabled(false);
});

refreshBtn.addActionListener(e -> {

    System.out.println("Refresh clicked");

    // 1. Close port if open
    if (selectedPort != null && selectedPort.isOpen()) {
        selectedPort.closePort();
        System.out.println("Port closed by refresh");
    }

    // 2. Reset handshake
    handshakeDone = false;

    // 3. UI reset
    usbLabel.setText("USB: Not Connected");
    usbLabel.setForeground(Color.RED);

    connectBtn.setEnabled(true);
    disconnectBtn.setEnabled(false);

    // 4. Refresh ports list
    refreshPorts();

});


    // Create modern styled center panel with card-like look
    centerPanel = new JPanel();                                                   // Create center panel
    centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));                 // Set vertical BoxLayout for center panel
    centerPanel.setBackground(Color.WHITE);
    
    
    
centerPanel.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(new Color(220,220,220),1,true),
    BorderFactory.createEmptyBorder(20,30,20,30)
));                                             // Set white background for center panel
    centerPanel.setBorder(BorderFactory.createCompoundBorder(                            // Add compound border: line border + empty padding
        BorderFactory.createLineBorder(new Color(220, 225, 230), 2),
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    ));
    centerPanel.setPreferredSize(new Dimension(290, 180));                              // Set preferred size for center panel

    // Start Button with modern look
    startBtn = new JButton("▶ Start Test");                                   // Create Start Test button with play icon
    startBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 16));                       // Set button font
    startBtn.setBackground(new Color(64,181,122)); // green modern   34,197,94
//startBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
startBtn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));                                   // Set button background color (green)
    startBtn.setForeground(Color.WHITE);                                                // Set button text color to white
    startBtn.setFocusPainted(false);                                                    // Remove focus border painting
    startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));                 // Set cursor to hand on hover
   // startBtn.setBorder(BorderFactory.createCompoundBorder(                              // Add compound border: line + padding
    //    BorderFactory.createLineBorder(new Color(46, 125, 50)),
   //     BorderFactory.createEmptyBorder(10, 30, 10, 30)
    //));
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
    //rightPanel.setBorder(BorderFactory.createCompoundBorder(                         // Set border: line border + padding
    //    BorderFactory.createLineBorder(new Color(200, 200, 200)),
    //    BorderFactory.createEmptyBorder(8, 8, 8, 8)
    //));

    GridBagConstraints gbcRight = new GridBagConstraints();                          // Create constraints for right panel layout
    gbcRight.gridx = 0;                                                              // Set grid column 0
    gbcRight.gridy = 0;                                                              // Set grid row 0
    gbcRight.anchor = GridBagConstraints.WEST;                                      // Align left
    gbcRight.insets = new Insets(3, 3, 3, 3);                                       // Set small consistent margins

    // QR ROW
// QR ROW
JPanel qrRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0)); // Create QR row panel with left FlowLayout
qrRow.setOpaque(false); // Make QR row transparent

JLabel qrLabel = new JLabel("QR Code:"); // Create QR code label
qrLabel.setFont(new Font("Times New Roman", Font.BOLD,16)); // Set font for QR label

qrField = new JTextField(14); // Create text field for QR code input with width 17

JToggleButton modeToggle = new JToggleButton("AUTO");

modeToggle.setSelected(true);

modeToggle.setFocusPainted(false);

modeToggle.setFont(new Font("Arial", Font.BOLD, 11));

modeToggle.setBackground(new Color(0, 50, 75));

modeToggle.setForeground(Color.WHITE);

// FIXED SIZE
modeToggle.setPreferredSize(new Dimension(90, 28));

modeToggle.addActionListener(e -> {

    autoMode = modeToggle.isSelected();

    if(autoMode) {

        modeToggle.setText("AUTO");

        modeToggle.setBackground(new Color(0, 50, 75));

    } else {

        modeToggle.setText("MANUAL");

        modeToggle.setBackground(new Color(180, 65, 126));
    }
});

qrRow.add(qrLabel); // Add QR label to QR row
qrRow.add(qrField); // Add QR text field to QR row
qrRow.add(modeToggle);

qrField.addActionListener(e -> {

    if(autoMode && !isTestRunning) {

        startBtn.doClick();

    }

});
//qrField.addActionListener(e -> startBtn.doClick());

rightPanel.add(qrRow, gbcRight); // Add QR row to right panel

// Ambient Temp
gbcRight.gridy++; // Next grid row

temperatureLabel = new JLabel(" Ambient Temp: -- °C"); // Create ambient temperature label
temperatureLabel.setFont(new Font("Times New Roman", Font.BOLD, 14)); // Set font for ambient temp label
temperatureLabel.setForeground(new Color(25, 200, 194)); // Set text color (cyan-ish)

rightPanel.add(temperatureLabel, gbcRight); // Add ambient temp label to right panel

//MODFET Temp
gbcRight.gridy++; // Next grid row

temperatureLabel1 = new JLabel(" MOSFET Temp: -- °C"); // Create MOSFET temperature label
temperatureLabel1.setFont(new Font("Times New Roman", Font.BOLD, 14)); // Set font for MOSFET temp label
temperatureLabel1.setForeground(new Color(233, 30, 99)); // Set text color (pink/red)

rightPanel.add(temperatureLabel1, gbcRight); // Add MOSFET temp label to right panel

gbcRight.gridy++; // Next grid row

systemVoltageLabel = new JLabel(" System Voltage: -- V"); // Create MOSFET temperature label
systemVoltageLabel.setFont(new Font("Times New Roman", Font.BOLD, 14)); // Set font for MOSFET temp label
systemVoltageLabel.setForeground(new Color(100, 140, 180)); // Set text color (pink/red)

rightPanel.add(systemVoltageLabel, gbcRight); // Add MOSFET temp label to right panel

gbcRight.gridy++;
gbcRight.anchor = GridBagConstraints.EAST;
ImageIcon beamIcon = new ImageIcon(
    getClass().getResource("/resources/beaminfo.png")
);

Image beamImg = beamIcon.getImage().getScaledInstance(
    170, 30, Image.SCALE_SMOOTH
);

JLabel logoLabel = new JLabel(new ImageIcon(beamImg));

logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
rightPanel.add(logoLabel, gbcRight);

bottomPanel.add(rightPanel, BorderLayout.EAST); // Add right panel to east side of bottom panel
   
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
   /* portDropdown.addActionListener(e -> {
        int selectedIndex = portDropdown.getSelectedIndex();                       // Get selected index
        if (selectedIndex >= 0 && selectedIndex < detectedUSBPorts.size()) {       // Validate index range
            selectedPort = detectedUSBPorts.get(selectedIndex);                    // Set selectedPort object
            usbLabel.setText("USB Connected: " + selectedPort.getSystemPortName()); // Update USB label text
            usbLabel.setForeground(new Color(56, 142, 60));                        // Change USB label color to green (connected)
        }
    }); */
   
   
    
   
   
   
   
   /***************************************************************************************************************************************************************************************************************
    ******************************************************************************* Logic Part Begins Here ********************************************************************************************************
    **************************************************************************************************************************************************************************************************************/
    // Add action listener for Start button
    connectBtn.addActionListener(e -> {

    //  ADD THIS BLOCK (VERY IMPORTANT)
    isListening = false;

    try { Thread.sleep(100); } catch(Exception ex) {}

    if (selectedPort != null && selectedPort.isOpen()) {
        selectedPort.closePort();
    }

    selectedPort = null;

    //  EXISTING CODE START
    int selectedIndex = portDropdown.getSelectedIndex();

    if (selectedIndex <= 0) {
        JOptionPane.showMessageDialog(this, "Please select a COM port.");
        return;
    }

    // Correct mapping (skip placeholder)
    selectedPort = detectedUSBPorts.get(selectedIndex - 1);

    if (!selectedPort.openPort()) {
        JOptionPane.showMessageDialog(this, "Failed to open port.");
        return;
    }

    selectedPort.setBaudRate(9600);

    long startTime = System.currentTimeMillis();
    boolean handshakeSuccess = false;

    try {
    while (System.currentTimeMillis() - startTime < 3000) {

        byte[] sendData = new byte[]{'%'};

        int bytesWritten = selectedPort.writeBytes(sendData, sendData.length);

        // DEBUG: Sending info
        System.out.println("Sending: '%'");
        System.out.println("Bytes Written: " + bytesWritten);

        if (bytesWritten <= 0) {
            System.out.println("⚠ Write Failed!");
        }

        Thread.sleep(100);

        int available = selectedPort.bytesAvailable();
        System.out.println("Bytes Available to Read: " + available);

        if (available > 0) {

            byte[] buffer = new byte[available];
            int bytesRead = selectedPort.readBytes(buffer, available);

            System.out.println("Bytes Read: " + bytesRead);

            for (int i = 0; i < bytesRead; i++) {
                System.out.println("Received Char: " + (char) buffer[i] +
                        " | Hex: 0x" + String.format("%02X", buffer[i]));
            }

            if (buffer[0] == '*') {
                System.out.println(" Handshake Success (Received '*')");
                handshakeSuccess = true;
                break;
            }
        }
    }

    if (handshakeSuccess) {
        handshakeDone = true;
        usbLabel.setText("Connected: " + selectedPort.getSystemPortName());
        usbLabel.setForeground(new Color(0, 100, 0));
        connectBtn.setEnabled(false);
        disconnectBtn.setEnabled(true);
        startBtn.setEnabled(true);   
        startSerialListener();
    } else {
        selectedPort.closePort();
        JOptionPane.showMessageDialog(this, "Handshake Failed");
    }

} catch (Exception ex) {
    ex.printStackTrace();
}

});

    startBtn.addActionListener(e -> {
        if(isTestRunning){
    JOptionPane.showMessageDialog(this, "Test already running... Please wait!");
    return;
}
        resetAllFields();
        
        evaluatedIndexes.clear();                                                  // Clear list of evaluated indexes

       statusLabel.setText("Status: --");                                        // Reset status label text
        statusLabel.setForeground(new Color(33, 33, 33));                         // Reset status label color

responsesReceived = 0;
isWaitingResponse = false;
waitingIndex = -1;
totalFailed = 0;   //️ only current run fail
        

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
        responsesReceived = 0;

JSONArray tabs = project.getJSONArray("tabs");
int activeTabIndex = tabbedPane.getSelectedIndex();
JSONObject activeTab = tabs.getJSONObject(activeTabIndex);

currentLabels = activeTab.optJSONArray("labels");
totalLabels = currentLabels.length();
//ADD THIS BEFORE STARTING TEST
if(!handshakeDone){
 JOptionPane.showMessageDialog(this, "Please connect device first!");
 return;
}

isTestRunning = true;
startBtn.setEnabled(false);

sendNextLabelToMCU();                                                    // Start testing process by sending label to MCU
        // After test starts, shift focus back to QR field for next scan
        
        
SwingUtilities.invokeLater(() -> qrField.requestFocusInWindow());

    });

    return bottomPanel;                                                            // Return the constructed bottom panel
}

  private void resetAllFields()
{
    //  Voltage fields
    for(JTextField f : voltageFieldMap.values()){
        f.setText("0.00");
    }

    //  Current fields
    for(JTextField f : currentFieldMap.values()){
        f.setText("0.00");
    }
    
    //  Dynamic LDR
    for(JTextField f : ldrDynamicFieldMap.values()){
        f.setText("0");
    }

    //  Status labels reset
    for(JLabel l : voltageStatusMap.values()){
        l.setText("—");
        l.setForeground(Color.BLACK);
    }

    for(JLabel l : currentStatusMap.values()){
        l.setText("—");
        l.setForeground(Color.BLACK);
    }

    for(JLabel l : ldrDynamicStatusMap.values()){
        l.setText("-");
        l.setForeground(Color.ORANGE);
    }

    //  Temp + system values
   // temperatureLabel.setText(" Ambient Temp: -- °C");
   // temperatureLabel1.setText(" MOSFET Temp: -- °C");
   // systemVoltageLabel.setText(" System Voltage: -- V");
}
private void refreshPorts() {

    SerialPort[] ports = SerialPort.getCommPorts();

    String currentSelection = (String) portDropdown.getSelectedItem();

    portModel.removeAllElements();
    detectedUSBPorts.clear();

    portModel.addElement("Select COM Port");

    for (SerialPort port : ports) {
        detectedUSBPorts.add(port);
        portModel.addElement(port.getSystemPortName());
    }

    if (currentSelection != null) {
        portDropdown.setSelectedItem(currentSelection);
    }
}



private void startSerialListener()
{
    isListening = true;

    new Thread(() ->
    {
        byte[] temp = new byte[1];

        while(isListening)
        {
            if(selectedPort != null && selectedPort.isOpen())
            {
                int n = selectedPort.readBytes(temp, 1);

                if(n > 0)
                {
                    if(rxIndex == 0 && temp[0] != '$'){
                        continue;
                    }

                    rxBuffer[rxIndex++] = temp[0];

                    if(rxIndex >= 128)
                    {
                        byte[] fullPacket = Arrays.copyOf(rxBuffer,128);
                        rxIndex = 0;

                        handleIncomingPacket(fullPacket);
                    }
                }
            }
        }

        System.out.println("Listener stopped");
    }).start();
}

private void handleIncomingPacket(byte[] response)
{
    // ================= PACKET VALIDATION =================

    if(response[0] != '$' || response[127] != '~')
    {
        System.out.println("Invalid packet");
        return;
    }

    int index = response[72] & 0xFF;       // index first nikaal
    int errorCode = response[85] & 0xFF;
    
   
    this.currSenseRes = ((response[88] & 0xFF) << 8) | (response[89] & 0xFF);
this.voltDivR1   = ((response[90] & 0xFF) << 8) | (response[91] & 0xFF);
this.voltDivR2   = ((response[92] & 0xFF) << 8) | (response[93] & 0xFF);
this.mcuRefVolt  = response[94] & 0xFF;
this.ntcNomRes   = ((response[95] & 0xFF) << 8) | (response[96] & 0xFF);
this.ntcR2Res    = ((response[97] & 0xFF) << 8) | (response[98] & 0xFF);
this.ntcBeta     = ((response[99] & 0xFF) << 8) | (response[100] & 0xFF);
this.maxOutChan  = response[101] & 0xFF;
this.maxLdrChan  = response[102] & 0xFF;
this.adcRes      = ((response[103] & 0xFF) << 8) | (response[104] & 0xFF);
this.currGainInt      = ((response[105] & 0xFF) << 8) | (response[106] & 0xFF);
//this.currSenseGain = response[105] & 0xFF;

            
    
    System.out.println("CurrentSenseResistor: "+currSenseRes);
    
    

    System.out.println("Index: " + index + " | Error: 0x" + Integer.toHexString(errorCode));

    // ================= HANDSHAKE PACKET =================
    //  index = 0 => handshake/config packet

    if(index == 0 && !handshakeDone)
    {
        System.out.println("Handshake packet received");

        //  bytes 88–105 extract karo
      //  for(int i = 88; i <= 105; i++)
      //  {
       //     System.out.println("Config Byte " + i + " = " + (response[i] & 0xFF));
      //  }

        handshakeDone = true;
        return;
    }

    // ================= ERROR PACKET =================
    //  error aaye toh popup dikha, par processing MAT rok

    if(errorCode != 0)
    {
        String errorMsg = decodeErrors(errorCode);

        SwingUtilities.invokeLater(() ->
        {
            JOptionPane.showMessageDialog(
                this,
                "HARDWARE ERROR!\n\nError Code: 0x"
                + Integer.toHexString(errorCode).toUpperCase()
                + "\n\n" + errorMsg,
                "ERROR",
                JOptionPane.ERROR_MESSAGE
            );
        });

        //  IMPORTANT: NO RETURN
    }

    // ================= NORMAL / LIVE FLOW =================

    processMCUResponse(index, response);
}

private void sendNextLabelToMCU() {

    System.out.println("sendNextLabelToMCU started");
    
    if(isWaitingResponse){
    System.out.println("WAITING... cannot send next");
    return;
}

    if (!handshakeDone) {

        JOptionPane.showMessageDialog(this,"Handshake not done.");

        // FIX START
        isTestRunning = false;
        startBtn.setEnabled(true);
        // FIX END

        return;
    }

    JSONArray tabs = project.getJSONArray("tabs");
    int activeTabIndex = tabbedPane.getSelectedIndex();
    JSONObject activeTab = tabs.getJSONObject(activeTabIndex);

    currentLabels = activeTab.optJSONArray("labels");

    if(currentLabels == null || currentLabels.length()==0){
        JOptionPane.showMessageDialog(this,"No labels found.");
        return;
    }

    if(currentIndex > currentLabels.length()){
        System.out.println(" ALL TEST COMPLETED");
        SwingUtilities.invokeLater(() -> {
        qrField.setText("");                 //  clear QR
        qrField.requestFocusInWindow();      //  focus back
    });
        return;
    }

    JSONObject label = currentLabels.getJSONObject(currentIndex - 1);
    int index = label.optInt("index",-1);

    System.out.println(" Sending index: " + index);

    sendPacket(label, index);

    isWaitingResponse = true;
    waitingIndex = index;
    startTimeout(index);
}

private void sendPacket(JSONObject label, int index) {

    try {

         byte[] packet = new byte[128];
            Arrays.fill(packet,(byte)0);

            JSONObject tol = label.optJSONObject("tolerance");

if(tol != null && tol.has("tolerance"))
{
    tol = tol.getJSONObject("tolerance");
}


            /* -------- Voltage -------- */

            JSONObject voltObj = tol.getJSONObject("voltage(v)");
            //JSONObject cvOffObj = tol.getJSONObject("cv Offset");
            
            double cvOffset = voltObj.optDouble("cv Offset",0);
            double cvVoltage = voltObj.optDouble("value",0);
            double voltage = cvVoltage + cvOffset;
            
            System.out.println("voltage"+voltage);

            JSONObject outVolt = tol.getJSONObject("output voltage");
            
            
            JSONObject jig = JigSettingsDialog.loadSettings();

            double sysErrVol = jig.optDouble("sysErrVol",10.0);
            double sysErrCurr = jig.optDouble("sysErrCurr",10.0);

            double rawPassVolt = outVolt.optDouble("pass",voltage);
            double volTol  = outVolt.optDouble("tolerance",0);
            double passVolt = rawPassVolt+sysErrVol;
            

            /* -------- Current -------- */

            JSONObject currObj = tol.getJSONObject("current(a)");
            //JSONObject ccOffObj = tol.getJSONObject("cc Offset");
            
            double ccOffset = currObj.optDouble("cc Offset",0);
            double ccCurrent = currObj.optDouble("value",0);
            double current = ccCurrent+ccOffset;
            
            System.out.println("Current: "+current+ " ccOffset: "+ccOffset );
            

            JSONObject outCurr = tol.getJSONObject("output current");   
            double rawPassCurr = outCurr.optDouble("pass",current);
            double currTol  = outCurr.optDouble("tolerance",0);
            
            System.out.println("Raw Current: "+rawPassCurr+" sysErrCurr: "+sysErrCurr);
            double passCurr=rawPassCurr+sysErrCurr;
            System.out.println("Adjusted Pass V: "+passVolt+" Adjysted Pass I: "+passCurr);
            System.out.println("Current Tolerance i.e currTol: "+currTol);


            /* -------- ADC Conversion -------- */
            
            System.out.println("Values:"+currSenseRes +" "+voltDivR1+" "+ voltDivR2 +" "+ mcuRefVolt+" "+adcRes+" "+currGainInt);
            
               
            voltDivFactor = ((double)voltDivR2 / (voltDivR1 + voltDivR2)) * ((double)adcRes / mcuRefVolt);
            
             System.out.println("Volt Div facxtor"+voltDivFactor);
             currSenseOhm = currSenseRes / 1000.0;
          
            int voltageADC = (int)(voltage * voltDivFactor);
            
            System.out.println("voltageADC: "+voltageADC);
            
            
           // int voltageADC = (int)(voltage * 143.7193);
            int passVoltADC = (int)(passVolt * voltDivFactor);
            //int passVoltADC = (int)(passVolt * 143.7193);
            
            int volTolADC = (int) ((volTol*passVoltADC)/100);
            

            //double vShunt = current * 0.033;
            //int currentADC = (int)((vShunt * 11) * 819.2);
            double currSenseGain = (double) (currGainInt/100.0);
            double vShunt = (double) (current * currSenseOhm);
            System.out.println("vShunt: "+vShunt);
            double gainVolt = (double)(vShunt * currSenseGain);
            int currentADC = (int)((gainVolt) * adcRes/mcuRefVolt);
            
            System.out.println("currGainInt: " + currGainInt);
System.out.println("currSenseGain: " + currSenseGain);
System.out.println("vShunt: " + vShunt);
System.out.println("gainVolt: " + gainVolt);
System.out.println("ADC: " + currentADC);
System.out.println("ADC Res: " + adcRes);
System.out.println("mcuref: " + mcuRefVolt);

            //double vShuntPass = passCurr * 0.033;
            //int passCurrentADC = (int)((vShuntPass * 11) * 819.2);
            
             double vShuntPass = (double) (passCurr * currSenseOhm);
            int passCurrentADC = (int)((vShuntPass * currSenseGain) * adcRes/mcuRefVolt);
            
            int currTolADC = (int) ((currTol*passCurrentADC)/100);


            /* -------- Packet Header -------- */

            packet[0] = '$';

            packet[1] = (byte)((voltageADC>>8)&0xFF);
            packet[2] = (byte)(voltageADC&0xFF);

            packet[3] = (byte)((passVoltADC>>8)&0xFF);
            packet[4] = (byte)(passVoltADC&0xFF);

            packet[5] = (byte)volTolADC;

            packet[6] = (byte)((currentADC>>8)&0xFF);
            packet[7] = (byte)(currentADC&0xFF);

            packet[8] = (byte)((passCurrentADC>>8)&0xFF);
            packet[9] = (byte)(passCurrentADC&0xFF);

            packet[10] = (byte)currTolADC;


            /* -------- LDR -------- */

           JSONObject ldrObj = tol.optJSONObject("ldr");

JSONObject ldrValues = new JSONObject();

int ldrStatus = 0;

if(ldrObj != null)
{
    ldrValues = ldrObj.optJSONObject("values");
    if(ldrValues == null)
        ldrValues = new JSONObject();

    ldrStatus = ldrObj.optInt("enabled",0);
}

            for(int l=1;l<=30;l++){

                int base = 11 + (l-1)*2;

                int passVal = 0;

                if(ldrValues.has(String.valueOf(l))){
                    passVal = ldrValues.getJSONObject(String.valueOf(l)).optInt("pass",0);
                }

                packet[base]   = (byte)((passVal>>8)&0xFF);
                packet[base+1] = (byte)(passVal&0xFF);
            }

            packet[71] = (byte)ldrStatus;
            packet[72] = (byte)index;


            /* -------- Jig Settings -------- */

//JSONObject jig = JigSettingsDialog.loadSettings();


            

            double shortLimit = jig.optInt("shortCircuitLimit",1189);
            int shortLimitADC = (int) (shortLimit * 297.37);
            int ambTemp = jig.optInt("ambientTemp",55);
            int mosTemp = jig.optInt("mosTemp",55);
            double uvlo = jig.optInt("uvloLimit",1006);
            int uvloADC = (int) (uvlo * 143.7);
            double ovlo = jig.optInt("ovloLimit",3305);
            int ovloADC = (int) (ovlo * 143.7);
            int timeout = jig.optInt("testingTimeout",5000);
            int systemVolt = jig.optInt("systemVoltage",1897);

            packet[73] = (byte)((shortLimitADC>>8)&0xFF);
            packet[74] = (byte)(shortLimitADC&0xFF);

            packet[75] = (byte)((tempToInt(ambTemp)>>8)&0xFF);
            packet[76] = (byte)(tempToInt(ambTemp)&0xFF);

            packet[77] = (byte)((tempToInt(mosTemp)>>8)&0xFF);
            packet[78] = (byte)(tempToInt(mosTemp)&0xFF);

            packet[79] = (byte)((uvloADC>>8)&0xFF);
            packet[80] = (byte)(uvloADC&0xFF);

            packet[81] = (byte)((ovloADC>>8)&0xFF);
            packet[82] = (byte)(ovloADC&0xFF);

            packet[83] = (byte)((timeout>>8)&0xFF);
            packet[84] = (byte)(timeout&0xFF);

            packet[85] = 0;

            packet[86] = (byte)((systemVolt>>8)&0xFF);
            packet[87] = (byte)(systemVolt&0xFF);
            
            JSONObject iterationObj = tol.getJSONObject("No. of Iterations");
            int iterations = iterationObj.optInt("value",50);
            
            packet[107] = (byte)((iterations>>8)&0xFF);
            packet[108] = (byte)(iterations&0xFF);
            
            packet[127] = '~';


            /* -------- Send -------- */

System.out.println("Sending packet for index: " + index);

System.out.print("TX Packet: ");
for(byte b : packet)
{
    System.out.printf("%02X ", b);
}

debugPrintTxPacket(packet);


        selectedPort.writeBytes(packet, packet.length);

        System.out.println(" Sent index: " + index);

    } catch(Exception ex){
        ex.printStackTrace();
    }
}

private void startTimeout(int index) {
System.out.println("Current task:" + currentTask);
    if(currentTask != null){
        currentTask.cancel();
    }

    currentTask = new TimerTask() {
        @Override
        public void run() {

            if(isWaitingResponse && waitingIndex == index) {

    System.out.println("Timeout confirmed for index: " + index);

    isWaitingResponse = false;

    SwingUtilities.invokeLater(() ->
        markParametersAsFail(index,"Timeout"));

    currentIndex++;

    sendNextLabelToMCU();
    if(currentIndex > totalLabels){
    isTestRunning = false;

    SwingUtilities.invokeLater(() -> {
        startBtn.setEnabled(true);
    });
}
                //responsesReceived++;
 /*               if (responsesReceived == totalLabels)
{
    System.out.println("ALL TEST COMPLETED");

    boolean finalPass = (totalFailed == 0);

if(finalPass){
    tabPassCount++;
} else {
    tabFailCount++;
}

    String projectName = project.optString("name", "Project");
    ExcelLogger.logTabStatus(projectName, currentQR, finalPass);

    SwingUtilities.invokeLater(() -> {
        statusLabel.setText("Final Status: " + (finalPass ? "PASS" : "FAIL"));
        statusLabel.setForeground(passStatus ? new Color(56,142,60) : new Color(211,47,47));

        passedLabel.setText("✔ Total Passed: " + tabPassCount);
        failedLabel.setText("✘ Total Failed: " + tabFailCount);
    });

    responsesReceived = 0; // reset for next run
} */
            }
        }
    };
JSONObject jig = JigSettingsDialog.loadSettings();
//int timeout = jig.optInt("testingTimeout",5000);
 //   responseTimer.schedule(currentTask, timeout+400);
    int timeout = 10000; // 10 seconds strict
responseTimer.schedule(currentTask, timeout);
}
 


private double intToTemp(int intVal){
JSONObject jig = JigSettingsDialog.loadSettings();
double beta = jig.optDouble("beta", 3455.0);
double vddValue = jig.optDouble("vddValue", 5.0);
double resolutionValue = jig.optDouble("resolutionValue", 4096.0);
double r2_resValue = jig.optDouble("r2_resValue", 10.0);
double ntcNomRes = jig.optDouble("ntcNomRes", 10.0);

double vout = intVal * vddValue;
vout = vout / resolutionValue;
double NTC_res = r2_resValue *((vddValue/vout)-1);
double inverseKelvin = 1.0 / 298.15 + Math.log(NTC_res /ntcNomRes ) / beta;  //inverseKelvin = 1.0 / nominalTemperature + log(resistance / nominalResistance) / bValue;
double celsius = (1.0 / inverseKelvin)-273.15;
   System.out.println("Celsius: "+celsius);
return (int) Math.round(celsius);
}



private int tempToInt(double celsius) {

    JSONObject jig = JigSettingsDialog.loadSettings();

    double beta = jig.optDouble("beta", 3455.0);
    double vddValue = jig.optDouble("vddValue", 5.0);
    double resolutionValue = jig.optDouble("resolutionValue", 4096.0);
    double r2_resValue = jig.optDouble("r2_resValue", 10.0);
    double ntcNomRes = jig.optDouble("ntcNomRes", 10.0);

    // Step 1: Celsius → Kelvin inverse
    double inverseKelvin = 1.0 / (celsius + 273.15);

    // Step 2: NTC resistance using Beta formula
    double nominalInverseKelvin = 1.0 / 298.15;
    double NTC_res = ntcNomRes * Math.exp(beta * (inverseKelvin - nominalInverseKelvin));

    // Step 3: Correct voltage divider inverse of your formula
    // From: NTC_res = R2 * ((Vdd / Vout) - 1)
    // Solve for Vout:
    double vout = vddValue / ((NTC_res / r2_resValue) + 1);

    // Step 4: Voltage → ADC integer
    double intVal = (vout * resolutionValue) / vddValue;

    System.out.println("Integer: " + intVal);

    return (int) Math.round(intVal);
}



private void processMCUResponse(int index, byte[] response)
{
   
    int respIndex = response[72] & 0xFF;
 System.out.println("Expected Index: " + waitingIndex + " | Received: " + respIndex);
 System.out.println("Received Index: " + respIndex);
   /* if(!isWaitingResponse || respIndex != waitingIndex){
        System.out.println("Ignored normal packet: " + respIndex);
        return;
    } */
   
   // ================= LIVE DATA ALWAYS =================

int respAmbTemp = ((response[75] & 0xFF) << 8) | (response[76] & 0xFF);
int respMosTemp = ((response[77] & 0xFF) << 8) | (response[78] & 0xFF);

double systVolt = ((response[86] & 0xFF) << 8) | (response[87] & 0xFF);
//double systVoltReal = Math.round((systVolt / 143.7193) * 100.0) / 100.0;

System.out.println("Values 2:"+currSenseRes +" "+voltDivR1+" "+ voltDivR2 +" "+ mcuRefVolt+" "+adcRes+" "+currGainInt);

System.out.println("System Voltage: "+systVolt);
System.out.println("voltDivFactor2: "+voltDivFactor);
       voltDivFactor = ((double)voltDivR2 / (voltDivR1 + voltDivR2)) * ((double)adcRes / mcuRefVolt);
System.out.println("voltDivFactor3: "+voltDivFactor);
double systVoltReal = systVolt / voltDivFactor;
System.out.println("System Voltage: "+systVoltReal);

SwingUtilities.invokeLater(() -> {
    temperatureLabel.setText("Ambient Temp: " + intToTemp(respAmbTemp) + " °C");
    temperatureLabel1.setText("MOS Temp: " + intToTemp(respMosTemp) + " °C");
    systemVoltageLabel.setText("System Voltage: " + String.format("%.2f", systVoltReal) + " V");
});

// ================= TEST MODE CHECK =================

if(!isWaitingResponse){
    return;   // test nahi chal raha → yahin stop
}

if(respIndex != waitingIndex){
    return;   // galat index → ignore
}

    System.out.println("\n========== RECEIVED PACKET ==========");

    System.out.print("RX Packet: ");
    for(byte b : response){
        System.out.printf("%02X ", b);
    }
    System.out.println();
    System.out.println("=====================================\n");

    // ================= VALIDATION =================

    if (response.length != 128 || response[0] != '$' || response[127] != '~'){
        JOptionPane.showMessageDialog(this, "Invalid packet format from MCU");
        return;
    }

    // ================= DATA EXTRACTION =================

    int respVoltage = ((response[1] & 0xFF) << 8) | (response[2] & 0xFF);
    int respCurrent = ((response[6] & 0xFF) << 8) | (response[7] & 0xFF);
    
    int respError = response[85] & 0xFF;

 

    Map<Integer,Integer> ldrValues = new HashMap<>();
    for(int l=1; l<=30; l++){
        int base = 11 + (l-1)*2;
        int val = ((response[base] & 0xFF) << 8) | (response[base+1] & 0xFF);
        ldrValues.put(l,val);
    }

    //double vReal = respVoltage / 143.7193;
    double currSenseGain = (double) (currGainInt/100);
    double vReal = respVoltage / voltDivFactor;
    
    double vAmp = (respCurrent * mcuRefVolt) / (double)adcRes;
      double vShuntIn = vAmp / currSenseGain;
      //double vShuntIn = vAmp / 4.95;l
    double currentReal = vShuntIn /currSenseOhm;

    //  STOP WAITING + CANCEL TIMEOUT
    isWaitingResponse = false;

if(currentTask != null){
    currentTask.cancel();
    currentTask = null;
} 

   

    // ================= UI + PROCESS =================

    /*new Thread(() -> {
        displayOutputForLabel(index, vReal, currentReal, ldrValues);
    }).start();
*/
    SwingUtilities.invokeLater(() -> {
    displayOutputForLabel(index, vReal, currentReal, ldrValues);
    //  FAST NEXT SEND
    currentIndex++;
    sendNextLabelToMCU();
});
    

    // ================= ERROR =================

    String errorMsg = decodeErrors(respError);

if(!errorMsg.isEmpty())
{
    markParametersAsFail(
            index,
            errorMsg);

    currentIndex++;

    sendNextLabelToMCU();

    return;
}

    // ================= FINAL STATUS LOGIC =================

   responsesReceived++;

SwingUtilities.invokeLater(() -> {

    if (responsesReceived == totalLabels)
    {
        System.out.println("ALL TEST COMPLETED");

        boolean finalPass = (totalFailed == 0);

        passStatus = finalPass;

        if(finalPass){
            tabPassCount++;
        } else {
            tabFailCount++;
        }

        passedLabel.setText("✔ Total Passed: " + tabPassCount);
        failedLabel.setText("✘ Total Failed: " + tabFailCount);

        String projectName = project.optString("name", "Project");
        ExcelLogger.logTabStatus(projectName, currentQR, finalPass);

        statusLabel.setText("Final Status: " + (passStatus ? "PASS" : "FAIL"));
        statusLabel.setForeground(passStatus ? new Color(56,142,60) : new Color(226,18,25));
        //centerPanel.setBackground(passStatus ? new Color(123,244,196) : new Color(243,104,109));
        if (passStatus) {
    centerPanel.setBorder(createGlowBorder(new Color(76, 175, 80))); // green glow
} else {
    centerPanel.setBorder(createGlowBorder(new Color(244, 67, 54))); // red glow
}
        
        isTestRunning = false;
        startBtn.setEnabled(true);

        responsesReceived = 0;
    }
});
}

private String decodeErrors(int respError)
{
    StringBuilder sb = new StringBuilder();

    // No error case
    if(respError == 0x01)
    {
        return "";
    }

    // BITWISE CHECK (MULTIPLE ERROR CHECK KARNE KE LIYE)

    if ((respError & 0x02) != 0)
        sb.append("Short Circuit\n");

    if ((respError & 0x04) != 0)
        sb.append("Input Over Voltage\n");

    if ((respError & 0x08) != 0)
        sb.append("Input Under Voltage\n");

    if ((respError & 0x10) != 0)
        sb.append("Ambient Over Temperature\n");

    if ((respError & 0x20) != 0)
        sb.append("MOSFET Over Temperature\n");

    if ((respError & 0x40) != 0)
        sb.append("Values Outside Limit\n");

    if ((respError & 0x80) != 0)
        sb.append("Reserved Error\n");

    return sb.toString().trim();
}


private void markParametersAsFail(int index, String reason) {
    JLabel vLabel = voltageStatusMap.get(index);
    JLabel cLabel = currentStatusMap.get(index);
   // JLabel lLabel = ldrStatusMap.get(index);
   // JLabel fLabel = falanaStatusMap.get(index);
  //  JLabel tLabel = thikanaStatusMap.get(index);

    if (vLabel != null) { vLabel.setText("FAIL"); vLabel.setForeground(Color.RED.darker()); }
    if (cLabel != null) { cLabel.setText("FAIL"); cLabel.setForeground(Color.RED.darker()); }
   // if (lLabel != null) { lLabel.setText("FAIL"); lLabel.setForeground(Color.RED.darker()); }
   // if (fLabel != null) { fLabel.setText("FAIL"); fLabel.setForeground(Color.RED.darker()); }
   // if (tLabel != null) { tLabel.setText("FAIL"); tLabel.setForeground(Color.RED.darker()); }
   
   totalFailed++;   // VERY IMPORTANT

    JTextField vField = voltageFieldMap.get(index);
    JTextField cField = currentFieldMap.get(index);
   // JTextField lField = ldrFieldMap.get(index);
  //  JTextField fField = falanaFieldMap.get(index);
   // JTextField tField = thikanaFieldMap.get(index);

    if (vField != null) vField.setText("0");
    if (cField != null) cField.setText("0");
  //  if (lField != null) lField.setText("0");
  //  if (fField != null) fField.setText("0");
   // if (tField != null) tField.setText("0");
   for(int l=1; l<=30; l++)
{
    String key = index + "_" + l;

    JTextField field = ldrDynamicFieldMap.get(key);
    JLabel status = ldrDynamicStatusMap.get(key);

    if(field != null)
        field.setText("0");

    if(status != null)
    {
        status.setText("FAIL");
        status.setForeground(Color.RED);
    }
}

    // Fetch correct names from project JSON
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
    0.0, 0.0,
    0.0, 0.0,
    new HashMap<>(),   // ✅ FIXED
    0.0, 0.0,
    "FAIL", tabPassCount, tabFailCount,
    reason
);

    // Update evaluation counters
    //evaluateAndUpdateStatus(index, false);
}





private void showAndCompare(
        int index,
        Map<Integer, JTextField> fieldMap,
        Map<Integer, JLabel> statusMap,
        double measured,
        double passValue,
        double tolerance,
        double offset,
        String unit)
{

    JTextField field = fieldMap.get(index);
    JLabel status = statusMap.get(index);

    double adjusted = measured + offset;
    if(adjusted <= offset){
        adjusted = 0;
    }
    double lower = passValue - (passValue * tolerance / 100.0);
    double upper = passValue + (passValue * tolerance / 100.0);

    boolean pass = adjusted >= lower && adjusted <= upper;

    System.out.println("Measured = " + measured);
    System.out.println("Offset   = " + offset);
    System.out.println("Adjusted = " + adjusted);
    System.out.println("PassVal  = " + passValue);
    System.out.println("Tol%     = " + tolerance);
    System.out.println("Range    = " + lower + " - " + upper);
    System.out.println("Result   = " + (pass ? "PASS" : "FAIL"));

    if(field != null)
    {
       // field.setText(String.format("%.2f %s", measured, unit));
        field.setText(String.format("%.2f %s", adjusted, unit));
    }

    if(status != null)
    {
        status.setText(pass ? "PASS" : "FAIL");
        status.setForeground(pass ? Color.GREEN.darker() : Color.RED.darker());
    }
}

private void displayOutputForLabel(int index, double voltage, double current, Map<Integer,Integer> ldrValues)
{
    JSONArray tabs = project.getJSONArray("tabs");

    int activeTabIndex = tabbedPane.getSelectedIndex();

    if (activeTabIndex < 0 || activeTabIndex >= tabs.length())
    {
        System.out.println("No active tab selected while updating index " + index);
        return;
    }

    JSONObject tab = tabs.getJSONObject(activeTabIndex);
    JSONArray labels = tab.optJSONArray("labels");

    if (labels == null)
    {
        System.out.println("Active tab has no labels.");
        return;
    }

    for (int i = 0; i < labels.length(); i++)
    {
        JSONObject label = labels.getJSONObject(i);

        int labelIndex = label.optInt("index",-1);

        if (labelIndex != index) continue;

        JSONObject tolerance = label.optJSONObject("tolerance");

        if (tolerance != null && tolerance.has("tolerance"))
            tolerance = tolerance.getJSONObject("tolerance");

        if (tolerance == null)
        {
            System.out.println("Tolerance missing for index " + index);
            return;
        }

        /* ================= VOLTAGE ================= */

       // JSONObject voltObj = tolerance.optJSONObject("voltage(v)");
        JSONObject outVolt = tolerance.optJSONObject("output voltage");

        double voltOffset = outVolt != null ? outVolt.optDouble("offset",0) : 0;
        double voltTol = outVolt != null ? outVolt.optDouble("tolerance",0) : 0;
        double voltPass = outVolt != null ? outVolt.optDouble("pass",0) : 0;

        double voltLow = voltPass - (voltPass * voltTol / 100.0);
double voltHigh = voltPass + (voltPass * voltTol / 100.0);

boolean vPass = (voltage + voltOffset) >= voltLow && (voltage + voltOffset) <= voltHigh;


        /* ================= CURRENT ================= */

       // JSONObject currObj = tolerance.optJSONObject("current(a)");
        JSONObject outCurr = tolerance.optJSONObject("output current");
        
        double currOffset = outCurr != null ? outCurr.optDouble("offset",0) : 0;
        double currTol = outCurr != null ? outCurr.optDouble("tolerance",0) : 0;
        System.out.println("Current Tolerance for Passing: "+currTol);
        double currPass = outCurr != null ? outCurr.optDouble("pass",0) : 0;

        double currLow = currPass - (currPass * currTol / 100.0);
double currHigh = currPass + (currPass * currTol / 100.0);

boolean cPass = (current + currOffset) >= currLow && (current + currOffset) <= currHigh;


        /* ================= LDR ================= */

        JSONObject ldrObj = tolerance.optJSONObject("ldr");
JSONObject ldrJsonValues = ldrObj != null ? ldrObj.optJSONObject("values") : null;
        boolean lPass = true;
       
boolean anyLdrSelected = false;

if(ldrJsonValues != null && !ldrJsonValues.isEmpty())
{
    for(String key : ldrJsonValues.keySet())
    {
        anyLdrSelected = true;

        int ldrIndex = Integer.parseInt(key);

        JSONObject ldrData = ldrJsonValues.getJSONObject(key);

        double passVal = ldrData.optDouble("pass",0);
        double tol = ldrData.optDouble("tolerance",0);
        double offset = ldrData.optDouble("offset",0);

        int measured = ldrValues.getOrDefault(ldrIndex,0);

        double adjusted = measured + offset;
        if(adjusted <= offset){
        adjusted = 0;
    }

        double low = passVal - (passVal * tol / 100.0);
        double high = passVal + (passVal * tol / 100.0);

        boolean pass = adjusted >= low && adjusted <= high;

        if(!pass) {
            lPass = false;
        }

        // UI update same as before
        String mapKey = index + "_" + ldrIndex;

        JTextField field = ldrDynamicFieldMap.get(mapKey);
        JLabel status = ldrDynamicStatusMap.get(mapKey);

        if(field != null)
            field.setText(String.format("%.2f", adjusted));

        if(status != null)
        {
            status.setText(pass ? "PASS" : "FAIL");
            status.setForeground(pass ? Color.GREEN.darker() : Color.RED);
        }
    }
    
    if(!anyLdrSelected){
        lPass = true;
    }
}
else
{
    //  agar LDR select hi nahi kiya user ne
    lPass = true; // ignore LDR
}
// ===== FINAL LAMP STATUS (CORRECT PLACE) =====
boolean finalLampPass = vPass && cPass && lPass;

if(!finalLampPass){
    totalFailed++;
}

        /* ================= UI UPDATE ================= */

       SwingUtilities.invokeLater(() ->
{
   showAndCompare(
    index,
    voltageFieldMap,
    voltageStatusMap,
    voltage,
    voltPass,
    voltTol,
    voltOffset,
    "V"
);

showAndCompare(
    index,
    currentFieldMap,
    currentStatusMap,
    current,
    currPass,
    currTol,
    currOffset,
    "A"
);
});


        /* ================= OVERALL STATUS ================= */

        boolean overallPass = vPass && cPass && lPass;
        // MPORTANT FIX
/*if(overallPass){
    totalPassed++;
}else{
    totalFailed++;
}*/

        String projectName = project.optString("name","Unknown Project");
        String tabName = tab.optString("tabName", tab.optString("name", "Tab"));
String labelName = label.optString("labelName", label.optString("name", "Label-" + index));

        ExcelLogger.logResult(
        currentUsername,currentQR,
        projectName,tabName,labelName,
        voltPass,voltage,
        currPass,current,
        ldrValues,
        voltTol,currTol,
        overallPass ? "PASS" : "FAIL",
        tabPassCount,tabFailCount,
        "Measured"
);

        //evaluateAndUpdateStatus(index, overallPass);

        return;
    }
    System.out.println("Index " + index + " not in active tab.");
    
}

private void resetTabStatus() {
    //tabPassCount = 0;
    //tabFailCount = 0;
    int[] stats = ExcelLogger.getTodayStats(project.optString("name"));

tabPassCount = stats[0];
tabFailCount = stats[1];
    totalPassed = 0;
    totalFailed = 0;
    evaluatedIndexes.clear();
    passStatus = false;

    SwingUtilities.invokeLater(() -> {
        passedLabel.setText("✔ Total Passed: 0");
        failedLabel.setText("✘ Total Failed: 0");
        statusLabel.setText("Final Status: -");
        statusLabel.setForeground(new Color(33, 33, 33)); // neutral color
    });
}

private Border createGlowBorder(Color color) {
    return BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(color, 2, true),
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(color.getRed(), color.getGreen(), color.getBlue(), 150), 4, true),
            BorderFactory.createLineBorder(new Color(color.getRed(), color.getGreen(), color.getBlue(), 80), 6, true)
        )
    );
}

    private void evaluateAndUpdateStatus(int index, boolean allPass) {

    if (evaluatedIndexes.contains(index)) return;

    evaluatedIndexes.add(index);

    if (allPass) {
        totalPassed++;
    } else {
        totalFailed++;
    }

    JSONArray tabs = project.getJSONArray("tabs");
    int activeTabIndex = tabbedPane.getSelectedIndex();
    JSONObject activeTab = tabs.getJSONObject(activeTabIndex);
    JSONArray labels = activeTab.optJSONArray("labels");

    //  ALL LABELS DONE?
    if (evaluatedIndexes.size() == labels.length()) {

        boolean finalPass = (totalFailed == 0);

if(finalPass){
    tabPassCount++;
} else {
    tabFailCount++;
}

        // Excel log
        String tabName = activeTab.optString("tabName", "Tab");
        String projectName = project.optString("name", "Project");

       ExcelLogger.logTabStatus(projectName, currentQR, finalPass);

        // Reset for next run
        totalPassed = 0;
        totalFailed = 0;
        evaluatedIndexes.clear();
    }
    
    

    // UI update
    SwingUtilities.invokeLater(() -> {
        statusLabel.setText("Status: " + (passStatus ? "PASS" : "FAIL"));
        statusLabel.setForeground(passStatus ? new Color(56,142,60) : new Color(211,47,47));
        //centerPanel.setBackground(passStatus ? new Color(123,244,196) : new Color(243,104,109));
        if (passStatus) {
    centerPanel.setBorder(createGlowBorder(new Color(76, 175, 80))); // green glow
} else {
    centerPanel.setBorder(createGlowBorder(new Color(244, 67, 54))); // red glow
}
        
        passedLabel.setText("✔ Total Passed: " + tabPassCount);
        failedLabel.setText("✘ Total Failed: " + tabFailCount);
    });
}

private void debugPrintTxPacket(byte[] p)
{
    System.out.println("=========== TX PACKET BREAKDOWN ===========");

    System.out.printf("Byte 0  : Start Symbol         : %c\n", (char)p[0]);

    int voltage = ((p[1] & 0xFF) << 8) | (p[2] & 0xFF);
    System.out.printf("Byte 1-2: Voltage ADC          : %d\n", voltage);

    int passVolt = ((p[3] & 0xFF) << 8) | (p[4] & 0xFF);
    System.out.printf("Byte 3-4: Pass Voltage ADC     : %d\n", passVolt);

    int voltTol = p[5] & 0xFF;
    System.out.printf("Byte 5  : Voltage Tolerance    : %d\n", voltTol);

    int current = ((p[6] & 0xFF) << 8) | (p[7] & 0xFF);
    System.out.printf("Byte 6-7: Current ADC          : %d\n", current);

    int passCurrent = ((p[8] & 0xFF) << 8) | (p[9] & 0xFF);
    System.out.printf("Byte 8-9: Pass Current ADC     : %d\n", passCurrent);

    int curTol = p[10] & 0xFF;
    System.out.printf("Byte 10 : Current Tolerance    : %d\n", curTol);

    System.out.println("----------- LDR VALUES -----------");

    for(int i=1;i<=30;i++)
    {
        int base = 11 + (i-1)*2;

        int val = ((p[base] & 0xFF) << 8) | (p[base+1] & 0xFF);

        System.out.printf("LDR %02d (Byte %d-%d): %d\n", i, base, base+1, val);
    }

    int ldrStatus = p[71] & 0xFF;
    System.out.printf("Byte 71 : LDR Status           : %d\n", ldrStatus);

    int lampPos = p[72] & 0xFF;
    System.out.printf("Byte 72 : Lamp Position        : %d\n", lampPos);

    int shortLimit = ((p[73] & 0xFF) << 8) | (p[74] & 0xFF);
    System.out.printf("Byte 73-74: Short Circuit Limit: %d\n", shortLimit);

    int ambTempRaw = ((p[75] & 0xFF) << 8) | (p[76] & 0xFF);
double ambTempC = intToTemp(ambTempRaw);

System.out.printf("Byte 75-76: Ambient Temp ADC   : %d | %.2f °C\n", ambTempRaw, ambTempC);

    int mosTempRaw = ((p[77] & 0xFF) << 8) | (p[78] & 0xFF);
double mosTempC = intToTemp(mosTempRaw);

System.out.printf("Byte 77-78: MOS Temp ADC       : %d | %.2f °C\n", mosTempRaw, mosTempC);

    int uvlo = ((p[79] & 0xFF) << 8) | (p[80] & 0xFF);
    System.out.printf("Byte 79-80: UVLO               : %d\n", uvlo);

    int ovlo = ((p[81] & 0xFF) << 8) | (p[82] & 0xFF);
    System.out.printf("Byte 81-82: OVLO               : %d\n", ovlo);

    int timeout = ((p[83] & 0xFF) << 8) | (p[84] & 0xFF);
    System.out.printf("Byte 83-84: Timeout            : %d\n", timeout);

    int error = p[85] & 0xFF;
    System.out.printf("Byte 85 : Error Code           : %d\n", error);

    int sysVolt = ((p[86] & 0xFF) << 8) | (p[87] & 0xFF);
    System.out.printf("Byte 86-87: System Voltage     : %d\n", sysVolt);

    System.out.printf("Byte 127: End Symbol           : %c\n",(char)p[127]);

    System.out.println("===========================================\n");
}

private void debugPrintRxPacket(byte[] p)
{
    System.out.println("=========== RX PACKET BREAKDOWN ===========");

    int voltage = ((p[1] & 0xFF) << 8) | (p[2] & 0xFF);
    int current = ((p[6] & 0xFF) << 8) | (p[7] & 0xFF);

    System.out.printf("Voltage ADC : %d\n", voltage);
    System.out.printf("Current ADC : %d\n", current);

    System.out.println("----------- LDR VALUES -----------");

    for(int i=1;i<=30;i++)
    {
        int base = 11 + (i-1)*2;
        int val = ((p[base] & 0xFF) << 8) | (p[base+1] & 0xFF);

        System.out.printf("LDR %02d : %d\n", i, val);
    }

    int ldrStatus = p[71] & 0xFF;
    System.out.printf("LDR Status : %d\n", ldrStatus);

    int lamp = p[72] & 0xFF;
    System.out.printf("Lamp Position : %d\n", lamp);

   int ambRaw = ((p[75] & 0xFF) << 8) | (p[76] & 0xFF);
double ambC = intToTemp(ambRaw);

System.out.printf("Ambient Temp ADC : %d | %.2f °C\n", ambRaw, ambC);

int mosRaw = ((p[77] & 0xFF) << 8) | (p[78] & 0xFF);
double mosC = intToTemp(mosRaw);

System.out.printf("MOS Temp ADC     : %d | %.2f °C\n", mosRaw, mosC);

    int error = p[85] & 0xFF;
    System.out.printf("Error Code   : %d\n", error);

    System.out.println("===========================================\n");
}
}
