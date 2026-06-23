import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.text.DecimalFormat;
import org.json.JSONObject;

public class JigSettingsDialog extends JDialog {

    private JFormattedTextField shortCircuitLimit;
    private JFormattedTextField ambientTemp;
    private JFormattedTextField mosTemp;
    private JFormattedTextField uvloLimit;
    private JFormattedTextField ovloLimit;
    private JFormattedTextField testingTimeout;
    
    private JFormattedTextField betaValue;
    private JFormattedTextField vddValue;
    private JFormattedTextField resolutionValue;
    private JFormattedTextField r2_resValue;
    private JFormattedTextField ntcNomRes;
    private JFormattedTextField sysErrVol;
    private JFormattedTextField sysErrCurr;
    
    
    
    public JigSettingsDialog(Window parent) {

        super((Frame)parent,"JIG Settings",true);

        setSize(480,550);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        DecimalFormat decimalFormat = new DecimalFormat("#0.00");

        JPanel panel = new JPanel(new GridLayout(14,2,6,6));
        panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        
 

        shortCircuitLimit = new JFormattedTextField(decimalFormat);
        ambientTemp = new JFormattedTextField(decimalFormat);
        mosTemp = new JFormattedTextField(decimalFormat);
        uvloLimit = new JFormattedTextField(decimalFormat);
        ovloLimit = new JFormattedTextField(decimalFormat);
        testingTimeout = new JFormattedTextField(decimalFormat);
        
        JLabel temperature = new JLabel("Temperature Parameters");
        temperature.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        betaValue = new JFormattedTextField(decimalFormat);
        vddValue = new JFormattedTextField(decimalFormat);
        resolutionValue = new JFormattedTextField(decimalFormat);
        r2_resValue = new JFormattedTextField(decimalFormat);
        ntcNomRes = new JFormattedTextField(decimalFormat);
        sysErrVol = new JFormattedTextField(decimalFormat);
        sysErrCurr = new JFormattedTextField(decimalFormat);
        
        
        JSONObject settings = loadSettings();

shortCircuitLimit.setValue(settings.optDouble("shortCircuitLimit", 3));
ambientTemp.setValue(settings.optDouble("ambientTemp", 55));
mosTemp.setValue(settings.optDouble("mosTemp", 55));
uvloLimit.setValue(settings.optDouble("uvloLimit", 10));
ovloLimit.setValue(settings.optDouble("ovloLimit", 24));
testingTimeout.setValue(settings.optDouble("testingTimeout", 5000));
betaValue.setValue(settings.optDouble("beta", 3455));
vddValue.setValue(settings.optDouble("vddValue", 5));
resolutionValue.setValue(settings.optDouble("resolutionValue", 4096));
r2_resValue.setValue(settings.optDouble("r2_resValue", 10));
ntcNomRes.setValue(settings.optDouble("ntcNomRes", 10));
sysErrVol.setValue(settings.optDouble("sysErrVol", 0.04));
sysErrCurr.setValue(settings.optDouble("sysErrCurr", 0.04));

        panel.add(new JLabel("Short Circuit Limit (A):"));
        panel.add(shortCircuitLimit);

        panel.add(new JLabel("Jig Ambient Temp (°C):"));
        panel.add(ambientTemp);

        panel.add(new JLabel("Power MOS Temp (°C):"));
        panel.add(mosTemp);

        panel.add(new JLabel("UVLO Limit (V):"));
        panel.add(uvloLimit);

        panel.add(new JLabel("OVLO Limit (V):"));
        panel.add(ovloLimit);

        panel.add(new JLabel("Testing Timeout (ms):"));
        panel.add(testingTimeout);
        
        panel.add(temperature);
        panel.add(new JLabel(""));
        
        
        panel.add(new JLabel("Beta Value:"));
        panel.add(betaValue);

        panel.add(new JLabel("MCU Vdd Voltage (V):"));
        panel.add(vddValue);
        
        panel.add(new JLabel("MCU ADC Reso.:"));
        panel.add(resolutionValue);
        
        panel.add(new JLabel("R2 Resistance (K):"));
        panel.add(r2_resValue);
        panel.add(new JLabel("NTC Nom. Res.(K):"));
        panel.add(ntcNomRes);
        
         panel.add(new JLabel("Voltage Error(V):"));
        panel.add(sysErrVol);
         panel.add(new JLabel("Current Error(A):"));
        panel.add(sysErrCurr);
        add(panel, BorderLayout.CENTER);

        JButton saveBtn = new JButton("Save Settings");

        saveBtn.addActionListener(e -> saveSettings());

        JPanel bottom = new JPanel();
        bottom.add(saveBtn);

        add(bottom, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void saveSettings() {

        try {

            JSONObject json = new JSONObject();

            json.put("shortCircuitLimit", ((Number)shortCircuitLimit.getValue()).doubleValue());
json.put("ambientTemp", ((Number)ambientTemp.getValue()).doubleValue());
json.put("mosTemp", ((Number)mosTemp.getValue()).doubleValue());
json.put("uvloLimit", ((Number)uvloLimit.getValue()).doubleValue());
json.put("ovloLimit", ((Number)ovloLimit.getValue()).doubleValue());
json.put("testingTimeout", ((Number)testingTimeout.getValue()).doubleValue());
json.put("beta", ((Number)betaValue.getValue()).doubleValue());
json.put("vddValue", ((Number)vddValue.getValue()).doubleValue());
json.put("resolutionValue", ((Number)resolutionValue.getValue()).doubleValue());
json.put("r2_resValue", ((Number)r2_resValue.getValue()).doubleValue());
json.put("ntcNomRes", ((Number)ntcNomRes.getValue()).doubleValue());
json.put("sysErrVol", ((Number)sysErrVol.getValue()).doubleValue());
json.put("sysErrCurr", ((Number)sysErrCurr.getValue()).doubleValue());

            FileWriter file = new FileWriter("jig_settings.json");
            file.write(json.toString(4));
            file.close();

            JOptionPane.showMessageDialog(this, "JIG Settings Saved Successfully");

            dispose();

        } catch (Exception ex) {

            ex.printStackTrace();

        }
    }
    
    public static JSONObject loadSettings() {

    try {

        java.io.File file = new java.io.File("jig_settings.json");

        if (!file.exists()) {
            return new JSONObject();
        }

        java.nio.file.Path path = file.toPath();

        String content = new String(
                java.nio.file.Files.readAllBytes(path),
                java.nio.charset.StandardCharsets.UTF_8
        );

        return new JSONObject(content);
//panel.add(temperature);
//panel.add(new JLabel(""));
    } catch (Exception e) {

        e.printStackTrace();
        return new JSONObject();

    }
}
}