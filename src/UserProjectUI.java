import javax.swing.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.awt.*;
import java.util.*;
import java.io.File;
import java.util.Iterator;
import com.fazecast.jSerialComm.SerialPort;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;


public class UserProjectUI extends JPanel {
    private int currentIndex = 1;
    private JTextField usernameField;
    private JTextField qrField;
    private JLabel currentUserLabel;
    private JLabel usbLabel;
    private JLabel passedLabel;
    private JLabel failedLabel;
    private JLabel statusLabel;
    private JLabel temperatureLabel;
    private JLabel temperatureLabel1;
    private javax.swing.Timer usbCheckTimer;
private String lastDetectedPort = "";

private SerialPort selectedPort; // Used for reading/writing to serial
private java.util.List<SerialPort> detectedUSBPorts = new ArrayList<>(); // Holds available USB ports
private boolean portSelectionShown = false;
private JComboBox<String> portDropdown = new JComboBox<>();
private DefaultComboBoxModel<String> portModel = new DefaultComboBoxModel<>();



private int totalPassed = 0;
private int totalFailed = 0;
private final Set<Integer> evaluatedIndexes = new HashSet<>();  // ensures no double-counting

private int tabPassCount = 0;
private int tabFailCount = 0;

private boolean passStatus;
private String currentQR = "";



private Map<Integer, JTextField> voltageFieldMap = new HashMap<>();
private Map<Integer, JTextField> currentFieldMap = new HashMap<>();
private Map<Integer, JTextField> ldrFieldMap = new HashMap<>();
private Map<Integer, JTextField> falanaFieldMap = new HashMap<>();
private Map<Integer, JTextField> thikanaFieldMap = new HashMap<>();

private Map<Integer, JLabel> voltageStatusMap = new HashMap<>();
private Map<Integer, JLabel> currentStatusMap = new HashMap<>();
private Map<Integer, JLabel> ldrStatusMap = new HashMap<>();
private Map<Integer, JLabel> falanaStatusMap = new HashMap<>();
private Map<Integer, JLabel> thikanaStatusMap = new HashMap<>();



    private Map<Integer, Integer> passedMap = new HashMap<>();
    private Map<Integer, Integer> failedMap = new HashMap<>();
    private String currentUsername = "Not Set";
    private JSONObject project;
    private JTabbedPane tabbedPane; // <-- make it a field (not local)


    public UserProjectUI(String projectName) {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(52, 64, 85));

        this.project = ProjectManager.loadProject(projectName);
        if (project == null) {
            add(new JLabel("Failed to load project."), BorderLayout.CENTER);
            return;
        }

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(52, 64, 85));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton homeBtn = new JButton("🏠");
        homeBtn.setFocusPainted(false);
        homeBtn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        homeBtn.setBackground(new Color(148, 176, 218));
        homeBtn.setForeground(Color.WHITE);
        homeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        homeBtn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        homeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        JLabel heading = new JLabel("Project: " + project.getString("name"), JLabel.CENTER);
        heading.setFont(new Font("Times New Roman", Font.BOLD, 27));
        heading.setForeground(Color.WHITE);

        topPanel.add(homeBtn, BorderLayout.WEST);
        topPanel.add(heading, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane(); // use the field

        JSONArray tabs = project.getJSONArray("tabs");

        for (int i = 0; i < tabs.length(); i++) {
            JSONObject tab = tabs.getJSONObject(i);
            String tabName = tab.getString("tabName");

            JPanel tabContent;
            if (tab.has("labels")) {
                tabContent = createTabPanelWithLabels(tab.getJSONArray("labels"), i);
            } else {
                JSONArray fields = tab.optJSONArray("fields");
                if (fields == null) fields = new JSONArray();
                tabContent = createTabPanel(fields, i);
            }

            tabbedPane.addTab(tabName, tabContent);
        }
        
        // Reset status when tab is switched
tabbedPane.addChangeListener(new ChangeListener() {
    @Override
    public void stateChanged(ChangeEvent e) {
        resetTabStatus();
    }
});


        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.add(tabbedPane, BorderLayout.CENTER);
        centerWrapper.add(createBottomPanel(), BorderLayout.SOUTH);
        add(centerWrapper, BorderLayout.CENTER);
        startUSBDetectionTimer();

    }

    private JPanel createTabPanelWithLabels(JSONArray labelsArray, int tabIndex) {
    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBackground(new Color(245, 248, 255));

    JPanel gridPanel = new JPanel(new GridLayout(0, 3, 20, 20));
    gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    gridPanel.setBackground(new Color(245, 248, 255));

    if (labelsArray != null) {
        for (int i = 0; i < labelsArray.length(); i++) {
            JSONObject labelObj = labelsArray.getJSONObject(i);
            String labelName = labelObj.optString("labelName", "Label");
            int index = labelObj.optInt("index", -1); // 👈 Ye important hai

            JPanel singleLabelPanel = new JPanel(new GridBagLayout());
            singleLabelPanel.setBackground(Color.WHITE);
            singleLabelPanel.setBorder(BorderFactory.createTitledBorder(labelName));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 10, 5, 10);
            gbc.anchor = GridBagConstraints.WEST;

            String[] outputFields = {"Voltage", "Current", "LDR", "Falana", "Thikana"};

            for (int j = 0; j < outputFields.length; j++) {
                gbc.gridx = 0;
                gbc.gridy = j;

                JLabel outLabel = new JLabel(outputFields[j] + ":");
                outLabel.setFont(new Font("Times New Roman", Font.BOLD, 13));
                singleLabelPanel.add(outLabel, gbc);

                gbc.gridx = 1;
                JTextField valueField = new JTextField(8);
                valueField.setEditable(false);
                valueField.setBackground(new Color(250, 250, 250));
                valueField.setFont(new Font("Monospaced", Font.PLAIN, 14));
                singleLabelPanel.add(valueField, gbc);

                gbc.gridx = 2;
                JLabel statusLabel = new JLabel("—");
                statusLabel.setFont(new Font("Times New Roman", Font.BOLD, 12));
                singleLabelPanel.add(statusLabel, gbc);

                // 👉 Save in maps
                switch (outputFields[j]) {
                    case "Voltage" -> {
                        voltageFieldMap.put(index, valueField);
                        voltageStatusMap.put(index, statusLabel);
                    }
                    case "Current" -> {
                        currentFieldMap.put(index, valueField);
                        currentStatusMap.put(index, statusLabel);
                    }
                    case "LDR" -> {
                        ldrFieldMap.put(index, valueField);
                        ldrStatusMap.put(index, statusLabel);
                    }
                    case "Falana" -> {
                        falanaFieldMap.put(index, valueField);
                        falanaStatusMap.put(index, statusLabel);
                    }
                    case "Thikana" -> {
                        thikanaFieldMap.put(index, valueField);
                        thikanaStatusMap.put(index, statusLabel);
                    }
                }

                gbc.gridx = 0; // Reset column
            }

            gridPanel.add(singleLabelPanel);
        }
    }

    JScrollPane scrollPane = new JScrollPane(gridPanel);
    scrollPane.setBorder(null);
    scrollPane.getVerticalScrollBar().setUnitIncrement(15);
    mainPanel.add(scrollPane, BorderLayout.CENTER);

    return mainPanel;
}

    private JPanel createTabPanel(JSONArray fields, int tabIndex) {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(245, 248, 255));

        JPanel fieldPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        fieldPanel.setBackground(Color.WHITE);

        for (int i = 0; i < fields.length(); i++) {
            String name = fields.getString(i);
            JPanel container = new JPanel(new BorderLayout(5, 5));
            container.setBackground(new Color(250, 250, 250));

            JLabel label = new JLabel(name + ":");
            label.setFont(new Font("Times New Roman", Font.BOLD, 14));

            JTextField valueLabel = new JTextField("0.00");
            valueLabel.setEditable(false);
            valueLabel.setFont(new Font("Monospaced", Font.PLAIN, 16));
            valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
            valueLabel.setBackground(Color.WHITE);
            valueLabel.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

            container.add(label, BorderLayout.NORTH);
            container.add(valueLabel, BorderLayout.CENTER);
            fieldPanel.add(container);
        }

        JScrollPane scrollPane = new JScrollPane(fieldPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout(25, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
       bottomPanel.setBackground(new Color(253, 232, 233)); 



        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JPanel userRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        userRow.setOpaque(false);

        usernameField = new JTextField(15);
        JButton enterBtn = new JButton("Enter");
        userRow.add(new JLabel("Username:"));
        userRow.add(usernameField);
        userRow.add(enterBtn);

        currentUserLabel = new JLabel("Current User: Not Set");
         currentUserLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usbLabel = new JLabel("USB: Not Connected");
        usbLabel.setForeground(Color.RED);
        usbLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        
        portDropdown.setModel(portModel);
portDropdown.setVisible(false);  // initially hidden

// Compact fixed size
Dimension size = new Dimension(210, 25);  // reasonable small size
portDropdown.setPreferredSize(size);
portDropdown.setMaximumSize(size);
portDropdown.setMinimumSize(size);

// Prevent stretch
portDropdown.setPrototypeDisplayValue("COMxx");
 portDropdown.setAlignmentX(Component.LEFT_ALIGNMENT);// forces compact width, ignores text length


        


        leftPanel.add(userRow);
        leftPanel.add(currentUserLabel);
        leftPanel.add(usbLabel);
        leftPanel.add(portDropdown);  
        
        
        bottomPanel.add(leftPanel, BorderLayout.WEST);

        // Create modern styled center panel with card-like look
JPanel centerPanel = new JPanel();
centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
centerPanel.setBackground(Color.WHITE);
centerPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 225, 230), 2),
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
));
centerPanel.setPreferredSize(new Dimension(290, 180));

// Start Button with modern look
JButton startBtn = new JButton("▶ Start Test");
startBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 16));
startBtn.setBackground(new Color(56, 142, 60));
startBtn.setForeground(Color.WHITE);
startBtn.setFocusPainted(false);
startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
startBtn.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(46, 125, 50)),
        BorderFactory.createEmptyBorder(10, 30, 10, 30)
));

startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);



// Status Label
statusLabel = new JLabel("Status: --");
statusLabel.setFont(new Font("Times New Roman", Font.BOLD, 24));
statusLabel.setForeground(new Color(33, 33, 33));
statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

// Passed / Failed Labels
passedLabel = new JLabel("✔ Total Passed: 0");
passedLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 15));
passedLabel.setForeground(new Color(56, 142, 60));
passedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

failedLabel = new JLabel("✘ Total Failed: 0");
failedLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 15));
failedLabel.setForeground(new Color(211, 47, 47));
failedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

// Add to panel with spacing
centerPanel.add(startBtn);
centerPanel.add(Box.createVerticalStrut(10));
centerPanel.add(statusLabel);
centerPanel.add(Box.createVerticalStrut(15));
centerPanel.add(passedLabel);
centerPanel.add(Box.createVerticalStrut(5));
centerPanel.add(failedLabel);

bottomPanel.add(centerPanel, BorderLayout.CENTER);


        // Right Panel Container with vertical layout
JPanel rightPanel = new JPanel();
rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
rightPanel.setOpaque(false);
rightPanel.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(new Color(200, 200, 200)),
    BorderFactory.createEmptyBorder(10, 10, 10, 10)
));

// 1️⃣ QR Code Row (label + text field in same line)
JPanel qrRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
qrRow.setOpaque(false);

JLabel qrLabel = new JLabel("QR Code:");
qrField = new JTextField(17);  // Set to 10 columns for tighter look

qrRow.add(qrLabel);
qrRow.add(qrField);

// 2️⃣ Temperature Label (on next line)
temperatureLabel = new JLabel("AMBIENT Temp: -- °C");
temperatureLabel.setFont(new Font("Times New Roman", Font.BOLD, 14));
temperatureLabel.setForeground(new Color(25, 200, 194));  // A highlighted color
temperatureLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

temperatureLabel1 = new JLabel("MOSFET Temp: -- °C");
temperatureLabel1.setFont(new Font("Times New Roman", Font.BOLD, 14));
temperatureLabel1.setForeground(new Color(233, 30, 99));  // A highlighted pink/red color
temperatureLabel1.setAlignmentX(Component.CENTER_ALIGNMENT);

// Add both components to rightPanel
rightPanel.add(qrRow);
rightPanel.add(Box.createVerticalStrut(10));
rightPanel.add(temperatureLabel);
rightPanel.add(temperatureLabel1);
// Add to bottomPanel
bottomPanel.add(rightPanel, BorderLayout.EAST);

        

        enterBtn.addActionListener(e -> {
            String name = usernameField.getText().trim();
            if (!name.isEmpty()) {
                currentUsername = name;
                currentUserLabel.setText("Current User: " + currentUsername);
            } else {
                JOptionPane.showMessageDialog(bottomPanel, "Please enter a username.");
            }
        });

        
        
        portDropdown.addActionListener(e -> {
    int selectedIndex = portDropdown.getSelectedIndex();
    if (selectedIndex >= 0 && selectedIndex < detectedUSBPorts.size()) {
        selectedPort = detectedUSBPorts.get(selectedIndex);
        usbLabel.setText("USB Connected: " + selectedPort.getSystemPortName());
        usbLabel.setForeground(new Color(56, 142, 60));
    }
});

        
        
        
        
        
        
 
        startBtn.addActionListener(e -> {
            totalPassed = 0;
totalFailed = 0;
evaluatedIndexes.clear();

passedLabel.setText("✔ Total Passed: 0");
failedLabel.setText("✘ Total Failed: 0");
statusLabel.setText("Status: --");
statusLabel.setForeground(new Color(33, 33, 33));
    String enteredUsername = usernameField.getText().trim();
    String qrText = qrField.getText().trim();

    if (enteredUsername.isEmpty()) {
        JOptionPane.showMessageDialog(bottomPanel, "Please enter a username.");
        return;
    }

    if (qrText.isEmpty()) {
        JOptionPane.showMessageDialog(bottomPanel, "Please enter the QR code.");
        return;
    }
    
    currentQR = qrField.getText().trim();

    currentUsername = enteredUsername;
    currentUserLabel.setText("Current User: " + currentUsername);

    currentIndex = 1;
    sendNextLabelToMCU(); // Start testing process
});


        return bottomPanel;
    }
    
    
    
private void sendNextLabelToMCU() {
    JSONArray tabs = project.getJSONArray("tabs");
    byte[] packet = new byte[16];

    // --- Only work with the currently selected tab ---
    int activeTabIndex = tabbedPane.getSelectedIndex();
    if (activeTabIndex < 0 || activeTabIndex >= tabs.length()) {
        JOptionPane.showMessageDialog(this, "No active tab selected.");
        return;
    }

    JSONObject activeTab = tabs.getJSONObject(activeTabIndex);
    JSONArray labels = activeTab.optJSONArray("labels");
    if (labels == null || labels.length() == 0) {
        JOptionPane.showMessageDialog(this, "Active tab has no labels to test.");
        return;
    }
    // --------------------------------------------------

    if (selectedPort == null || !selectedPort.openPort()) {
        JOptionPane.showMessageDialog(this, "Could not open COM port.");
        return;
    }

    selectedPort.setBaudRate(9600);
    try {
        Thread.sleep(500); // Wait for port to settle
    } catch (InterruptedException e) {
        e.printStackTrace();
    }

    try {
        for (int i = 0; i < labels.length(); i++) {
            JSONObject label = labels.getJSONObject(i);

            int index = label.optInt("index", -1);
            if (evaluatedIndexes.contains(index)) continue; // Skip already processed

            try {
                JSONObject tol = label.optJSONObject("tolerance");
                int voltage = tol != null && tol.has("voltage") ? tol.getJSONObject("voltage").optInt("value", 0) : 0;
                int current = tol != null && tol.has("current") ? tol.getJSONObject("current").optInt("value", 0) : 0;
                int ldr = tol != null && tol.has("ldr") ? tol.getJSONObject("ldr").optInt("value", 0) : 0;
                int ldrStart = label.optInt("ldrStart", 0);
                int ldrEnd = label.optInt("ldrEnd", 0);

                int voltageADC = (int) (voltage * 143.7193);
                double vShunt = current * 0.033;
                double voltageGain = vShunt * 11;
                int currentADC = (int) (voltageGain * 819.2);

                voltageADC = Math.max(0, Math.min(4096, voltageADC));
                currentADC = Math.max(0, Math.min(4096, currentADC));

                // Construct packet
                packet[0] = '$';
                packet[1] = (byte) (voltageADC & 0xFF);
                packet[2] = (byte) ((voltageADC >> 8) & 0xFF);
                packet[3] = (byte) (currentADC & 0xFF);
                packet[4] = (byte) ((currentADC >> 8) & 0xFF);
                packet[5] = (byte) index;
                packet[6] = (byte) ldr;
                packet[7] = (byte) ldrStart;
                packet[8] = (byte) ldrEnd;
                for (int j = 9; j < 15; j++) packet[j] = 0;
                packet[15] = '~';

                System.out.print("Sending packet: ");
                for (byte b : packet) {
                    System.out.printf("0x%02X ", b);
                }
                System.out.println();

                // Send packet
                selectedPort.writeBytes(packet, packet.length);
                Thread.sleep(500); // Delay before response
                selectedPort.flushIOBuffers();

                // Read response
                byte[] response = new byte[16];
                while (true) {
                    byte[] startByte = new byte[1];
                    if (selectedPort.readBytes(startByte, 1) == 1 && startByte[0] == '$') {
                        response[0] = startByte[0];
                        break;
                    }
                }

                int bytesRead = 1;
                while (bytesRead < 16) {
                    byte[] temp = new byte[16 - bytesRead];
                    int n = selectedPort.readBytes(temp, temp.length);
                    if (n > 0) {
                        System.arraycopy(temp, 0, response, bytesRead, n);
                        bytesRead += n;
                    }
                }

                // Validate response
                System.out.print("Received packet: ");
                for (byte b : response) { System.out.printf("0x%02X ", b); }
                System.out.println();
                System.out.printf("Start byte: 0x%02X, End byte: 0x%02X\n", response[0], response[15]);

                if (response[0] == '$' && response[15] == '~') {
                    int respIndex = response[5] & 0xFF;
                    if (respIndex == index) {
    processMCUResponse(index, response);
} else {
    // Show popup
    JOptionPane.showMessageDialog(this, "Index mismatch! Sent: " + index + " Received: " + respIndex);

    // Mark all parameters of this label as FAIL
    SwingUtilities.invokeLater(() -> markParametersAsFail(index));
}

                } else {
                    JOptionPane.showMessageDialog(this, "Invalid response from MCU");
                }

                Thread.sleep(200); // small delay
                currentIndex++;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error at index " + index + ": " + ex.getMessage());
            }
        }
    } finally {
        selectedPort.closePort();
    }

    SwingUtilities.invokeLater(() ->
        JOptionPane.showMessageDialog(this, "All tests completed.")
    );
    qrField.setText("");
}



private void markParametersAsFail(int index) {
    JLabel vLabel = voltageStatusMap.get(index);
    JLabel cLabel = currentStatusMap.get(index);
    JLabel lLabel = ldrStatusMap.get(index);
    JLabel fLabel = falanaStatusMap.get(index);
    JLabel tLabel = thikanaStatusMap.get(index);

    if (vLabel != null) { vLabel.setText("FAIL"); vLabel.setForeground(Color.RED.darker()); }
    if (cLabel != null) { cLabel.setText("FAIL"); cLabel.setForeground(Color.RED.darker()); }
    if (lLabel != null) { lLabel.setText("FAIL"); lLabel.setForeground(Color.RED.darker()); }
    if (fLabel != null) { fLabel.setText("FAIL"); fLabel.setForeground(Color.RED.darker()); }
    if (tLabel != null) { tLabel.setText("FAIL"); tLabel.setForeground(Color.RED.darker()); }

    // Also update evaluation counters
    evaluateAndUpdateStatus(index);
}



   


private void processMCUResponse(int index, byte[] response) {
    if (response.length != 16 || response[0] != '$' || response[15] != '~') {
        JOptionPane.showMessageDialog(this, "Invalid packet format from MCU");
        return;
    }

 
   
   int respVoltage  = ((response[1] & 0xFF) << 8) | (response[2] & 0xFF);
    int respCurrent  = ((response[3] & 0xFF) << 8) | (response[4] & 0xFF);
    int respIndex    = response[5] & 0xFF;
    int respLdr      = response[6] & 0xFF;
    int respError    = response[7] & 0xFF; 
    int respAmbTemp  = ((response[9] & 0xFF) << 8) | (response[10] & 0xFF);
    int respMosTemp  = ((response[11] & 0xFF) << 8) | (response[12] & 0xFF);  
 
    if (respIndex != index) {
        JOptionPane.showMessageDialog(this, "Index mismatch! Sent " + index + ", got " + respIndex);
        return;
    }

    //double vReal = respVoltage / 143.7193;
    double vReal = respVoltage;
    //double vShuntIn = (respCurrent / 819.2) / 11.0;
    double currentReal = respCurrent;
    //double currentReal = vShuntIn / 0.033;

    SwingUtilities.invokeLater(() -> {
        displayOutputForLabel(index, vReal, currentReal, respLdr);
        temperatureLabel.setText("Ambient Temp: " + respAmbTemp + " °C");
        temperatureLabel1.setText("MOS Temp: " + respMosTemp + " °C");
    });

    //if (respError != 0) {
     //   JOptionPane.showMessageDialog(this, "MCU reported error code: " + respError);
    //}
}


//new version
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
    if (detectedUSBPorts.isEmpty()) {
        usbLabel.setText("USB: Not Connected");
        usbLabel.setForeground(Color.RED);
        selectedPort = null;
        portDropdown.setVisible(false);
        portModel.removeAllElements();
    } else if (detectedUSBPorts.size() == 1) {
        SerialPort onlyPort = detectedUSBPorts.get(0);

        // If selectedPort is different, update it
        if (selectedPort == null || !selectedPort.getSystemPortName().equals(onlyPort.getSystemPortName())) {
            selectedPort = onlyPort;
            usbLabel.setText("USB Connected: " + selectedPort.getSystemPortName());
            usbLabel.setForeground(new Color(56, 142, 60));
        }

        portDropdown.setVisible(false);
        portModel.removeAllElements();
    } else {
        // Multiple ports detected
        usbLabel.setText("Multiple USB ports detected:");
        usbLabel.setForeground(Color.ORANGE);

        // Save current selection string (to restore it)
        String currentSelection = (String) portDropdown.getSelectedItem();

        // Repopulate dropdown **only if the port list changed**
        portModel.removeAllElements();
        for (SerialPort port : detectedUSBPorts) {
            portModel.addElement(port.getSystemPortName() + " - " + port.getDescriptivePortName());
        }

        portDropdown.setVisible(true);

        // Try to preserve selection
        if (currentSelection != null) {
            portDropdown.setSelectedItem(currentSelection);
        }

        // Update selectedPort from dropdown (if nothing was selected before)
        if (selectedPort == null || !detectedUSBPorts.stream().anyMatch(p -> p.getSystemPortName().equals(selectedPort.getSystemPortName()))) {
            // Auto select first if previously selected port is gone
            selectedPort = detectedUSBPorts.get(0);
            portDropdown.setSelectedIndex(0);
            usbLabel.setText("USB Connected: " + selectedPort.getSystemPortName());
            usbLabel.setForeground(new Color(56, 142, 60));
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

    // Don't reset portSelectionShown here. It stays true until timer restarts.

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
        // User cancelled dialog - you may want to clear selection or handle this case
        selectedPort = null;
        usbLabel.setText("USB: Not Connected");
        usbLabel.setForeground(Color.RED);
    }
}





/**
 * Updates the text field and status label for the given index.
 * Compares the actual value against a minimum threshold to set PASS/FAIL.
 */
private void showAndCompare(int index, Map<Integer, JTextField> fieldMap, Map<Integer, JLabel> statusMap, double value, double min,String unit) {
    JTextField field = fieldMap.get(index);
    JLabel status = statusMap.get(index);

    if (field != null) {
        field.setText(String.format("%.2f %s", value, unit));
    }
    if (status != null) {
        boolean pass = value >= min;
        status.setText(pass ? "PASS" : "FAIL");
        status.setForeground(pass ? Color.GREEN.darker() : Color.RED.darker());
    }
}

/**
 * Matches MCU response index with JSON label index and updates GUI accordingly.
 * 
 * @param index - label index sent by MCU
 * @param voltage - measured voltage value (real-world)
 * @param current - measured current value (real-world)
 * @param ldr - LDR value from MCU
 */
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

            double vMin = tolerance.optJSONObject("voltage") != null ? tolerance.optJSONObject("voltage").optDouble("value", 0) : 0;
            double cMin = tolerance.optJSONObject("current") != null ? tolerance.optJSONObject("current").optDouble("value", 0) : 0;
            int ldrMin   = tolerance.optJSONObject("ldr")     != null ? tolerance.optJSONObject("ldr").optInt("value", 0) : 0;
            double fMin = tolerance.optJSONObject("falana")  != null ? tolerance.optJSONObject("falana").optDouble("value", 0) : 0;
            double tMin = tolerance.optJSONObject("thikana") != null ? tolerance.optJSONObject("thikana").optDouble("value", 0) : 0;

            // ✅ Fetch project and tab info
String projectName = project.optString("name", "Unknown Project");
// Corrected version - use fallback to "name" if custom key not found
String tabName = tab.optString("tabName", tab.optString("name", "Tab"));
String labelName = label.optString("labelName", label.optString("name", "Label"));


// ✅ Extract input values from tolerance
double inputVoltage = vMin;
double inputCurrent = cMin;
double inputLDR = ldrMin;

// ✅ Output values are from MCU
double outputVoltage = voltage;
double outputCurrent = current;
double outputLDR = ldr;

// ✅ Determine PASS/FAIL for entire label
boolean vPass = "PASS".equalsIgnoreCase(voltageStatusMap.get(index).getText());
boolean cPass = "PASS".equalsIgnoreCase(currentStatusMap.get(index).getText());
boolean lPass = "PASS".equalsIgnoreCase(ldrStatusMap.get(index).getText());
String status = (vPass && cPass && lPass) ? "PASS" : "FAIL";

// ✅ Call Excel Logger
ExcelLogger.logResult(currentUsername, currentQR,
        projectName, tabName, labelName,
        inputVoltage, outputVoltage,
        inputCurrent, outputCurrent,
        inputLDR, outputLDR,
        status, tabPassCount, tabFailCount);


            
            SwingUtilities.invokeLater(() -> {
                // Update only the components for this index (these are the same maps you already fill in createTabPanelWithLabels)
                showAndCompare(index, voltageFieldMap, voltageStatusMap, voltage, vMin, "V");
                showAndCompare(index, currentFieldMap, currentStatusMap, current, cMin, "A");
                showAndCompare(index, ldrFieldMap,     ldrStatusMap,     ldr,     ldrMin, " ");

                // Replace 25.6 and 9.8 with real values if/when available
                showAndCompare(index, falanaFieldMap,  falanaStatusMap,  25.6,    fMin, "x");
                showAndCompare(index, thikanaFieldMap, thikanaStatusMap, 9.8,     tMin, "y");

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
    boolean fPass = "PASS".equalsIgnoreCase(falanaStatusMap.get(index).getText());
    boolean tPass = "PASS".equalsIgnoreCase(thikanaStatusMap.get(index).getText());

    boolean allPass = vPass && cPass && lPass && fPass && tPass;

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
        /*if (totalPassed == labels.length()) {
            tabPassCount++;
            passStatus=true;
            //JOptionPane.showMessageDialog(null, "Tab " + (activeTabIndex + 1) + " PASSED!");
        } else {
            tabFailCount++;
            passStatus=false;
            //JOptionPane.showMessageDialog(null, "Tab " + (activeTabIndex + 1) + " FAILED!");
        }*/
        if (totalFailed == 0) {   // all labels passed
            tabPassCount++;
            passStatus = true;
        } else {
            tabFailCount++;
            passStatus = false;
        }
        // ✅ Reset counters for next tab or re-run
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
