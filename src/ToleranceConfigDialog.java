import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

public class ToleranceConfigDialog extends JDialog {                                                            //Threshold 
    public ToleranceConfigDialog(Window parent, JSONObject targetJson) {                                        //Threshold
        super(parent, "Configure Parameters", Dialog.ModalityType.APPLICATION_MODAL);
        
        setSize(600, 550);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(245, 248, 255));

        String[] parameters = {"Voltage(V)", "Current(A)", "LDR"};//, "Falana", "Thikana"};
        Map<String, JTextField> valueFields = new HashMap<>();
        Map<String, JTextField> toleranceFields = new HashMap<>();
        Map<String, JRadioButton> enableDisableMap = new HashMap<>();
        Map<String, JTextField> ldrStartFields = new HashMap<>();
        Map<String, JTextField> ldrEndFields = new HashMap<>();



        // Heading
        JLabel title = new JLabel("Set Parameter Values and Tolerance", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(title, BorderLayout.NORTH);

        // Table Panel
        JPanel tablePanel = new JPanel(new GridBagLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 210, 210)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 12, 10, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Table Headers
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel paramLabel = new JLabel("Parameter");
        paramLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablePanel.add(paramLabel, gbc);

        gbc.gridx = 1;
        JLabel valueLabel = new JLabel("      Value      ");
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablePanel.add(valueLabel, gbc);

        gbc.gridx = 2;
        JLabel tolLabel = new JLabel("Tolerance(%)");
        tolLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablePanel.add(tolLabel, gbc);

        // Rows for parameters
        for (int i = 0; i < parameters.length; i++) {
            String key = parameters[i].toLowerCase();
            
            if (parameters[i].equalsIgnoreCase("LDR")) {
    // Row label
    gbc.gridx = 0;
    gbc.gridy = i + 1;
    JLabel ldrLabel = new JLabel("LDR (Enable/Disable):");
    ldrLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tablePanel.add(ldrLabel, gbc);

    // Radio Buttons
    gbc.gridx = 1;
    JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    JRadioButton enableBtn = new JRadioButton("Enable");
    JRadioButton disableBtn = new JRadioButton("Disable");
    ButtonGroup group = new ButtonGroup();
    group.add(enableBtn);
    group.add(disableBtn);
    radioPanel.add(enableBtn);
    radioPanel.add(disableBtn);
    radioPanel.setBackground(Color.WHITE);
    tablePanel.add(radioPanel, gbc);

    // LDR Start Label
    gbc.gridx = 0;
    gbc.gridy = i + 2;
    JLabel startLabel = new JLabel("LDR Start Index:");
    startLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tablePanel.add(startLabel, gbc);

    // LDR Start Field
    gbc.gridx = 1;
    JTextField startField = new JTextField(8);
    startField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tablePanel.add(startField, gbc);
    ldrStartFields.put("ldr", startField);

    // LDR End Label
    gbc.gridx = 0;
    gbc.gridy = i + 3;
    JLabel endLabel = new JLabel("LDR End Index:");
    endLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tablePanel.add(endLabel, gbc);

    // LDR End Field
    gbc.gridx = 1;
    JTextField endField = new JTextField(8);
    endField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tablePanel.add(endField, gbc);
    ldrEndFields.put("ldr", endField);

    // LDR Value Label
    gbc.gridx = 0;
    gbc.gridy = i + 4;
    JLabel valLabel = new JLabel("LDR Value:");
    valLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tablePanel.add(valLabel, gbc);

    // LDR Value Field
    gbc.gridx = 1;
    JTextField valField = new JTextField(8);
    valField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tablePanel.add(valField, gbc);
    valueFields.put("ldr", valField);

    // LDR Tolerance Label
    gbc.gridx = 0;
    gbc.gridy = i + 5;
    JLabel tolLabel2 = new JLabel("LDR Tolerance (%):");
    tolLabel2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tablePanel.add(tolLabel2, gbc);

    // LDR Tolerance Field
    gbc.gridx = 1;
    JTextField tolField = new JTextField(8);
    tolField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    tablePanel.add(tolField, gbc);
    toleranceFields.put("ldr", tolField);

    // Set from JSON if available
    if (targetJson.has("ldr")) {
        JSONObject ldrObj = targetJson.getJSONObject("ldr");

        int enabled = ldrObj.optInt("enabled", 1);
        if (enabled == 1) enableBtn.setSelected(true);
        else disableBtn.setSelected(true);

        startField.setText(String.valueOf(ldrObj.optInt("start", 0)));
        endField.setText(String.valueOf(ldrObj.optInt("end", 0)));
        valField.setText(String.valueOf(ldrObj.optDouble("value", 0.0)));
        tolField.setText(String.valueOf(ldrObj.optDouble("tolerance", 0.0)));

        boolean isEnabled = enabled == 1;
        startField.setEnabled(isEnabled);
        endField.setEnabled(isEnabled);
        valField.setEnabled(isEnabled);
        tolField.setEnabled(isEnabled);
    } else {
        enableBtn.setSelected(true); // default
    }

    // Enable/Disable logic
    enableBtn.addActionListener(e -> {
        startField.setEnabled(true);
        endField.setEnabled(true);
        valField.setEnabled(true);
        tolField.setEnabled(true);
    });

    disableBtn.addActionListener(e -> {
        startField.setText("0");
        endField.setText("0");
        valField.setText("0");
        tolField.setText("0");

        startField.setEnabled(false);
        endField.setEnabled(false);
        valField.setEnabled(false);
        tolField.setEnabled(false);
    });

    enableDisableMap.put("ldr", enableBtn);
    continue; // Skip regular row creation
}



            gbc.gridy = i + 1;
            gbc.gridx = 0;
            JLabel paramName = new JLabel(parameters[i] + ":");
            paramName.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            tablePanel.add(paramName, gbc);

            gbc.gridx = 1;
            JTextField valField = new JTextField(8);
valField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
if (targetJson.has(key)) {
    JSONObject obj = targetJson.getJSONObject(key);
    valField.setText(String.valueOf(obj.optDouble("value", 0.0)));
}
tablePanel.add(valField, gbc);
valueFields.put(key, valField);

gbc.gridx = 2;

JTextField tolField = new JTextField(8);
tolField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
if (targetJson.has(key)) {
    JSONObject obj = targetJson.getJSONObject(key);
    tolField.setText(String.valueOf(obj.optDouble("tolerance", 0.0)));
}
tablePanel.add(tolField, gbc);
toleranceFields.put(key, tolField);

        }

        add(tablePanel, BorderLayout.CENTER);

        // Bottom Panel with Save Button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(new Color(245, 248, 255));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton saveBtn = new JButton("💾 Save");
        saveBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
        saveBtn.setBackground(new Color(33, 150, 243));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveBtn.setBorder(BorderFactory.createEmptyBorder(8, 30, 8, 30));

        saveBtn.addActionListener(e -> {
    try {
        for (String param : parameters) {
    String key = param.toLowerCase();
    JSONObject obj = new JSONObject();

    if (key.equals("ldr")) {
        int enabled = enableDisableMap.get("ldr").isSelected() ? 1 : 0;
        obj.put("enabled", enabled);

        if (enabled == 1) {
            int start = Integer.parseInt(ldrStartFields.get("ldr").getText().trim());
            int end = Integer.parseInt(ldrEndFields.get("ldr").getText().trim());
            double val = Double.parseDouble(valueFields.get("ldr").getText().trim());
            double tol = Double.parseDouble(toleranceFields.get("ldr").getText().trim());

            obj.put("start", start);
            obj.put("end", end);
            obj.put("value", val);
            obj.put("tolerance", tol);
        } else {
            obj.put("start", 0);
            obj.put("end", 0);
            obj.put("value", 0);
            obj.put("tolerance", 0);
        }

        targetJson.put("ldr", obj);
        continue;
    }

    // For voltage/current
    double val = Double.parseDouble(valueFields.get(key).getText().trim());
    double tol = Double.parseDouble(toleranceFields.get(key).getText().trim());
    obj.put("value", val);
    obj.put("tolerance", tol);
    targetJson.put(key, obj);
}



        JOptionPane.showMessageDialog(this, "Parameters saved successfully.");
        dispose();

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Please enter valid numeric values (integer or decimal) or leave fields empty.");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
    }
});



        bottomPanel.add(saveBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
}
