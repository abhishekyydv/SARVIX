import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.*;
import org.json.JSONObject;

public class ToleranceConfigDialog extends JDialog {
	
	private java.util.List<LdrRow> ldrRows = new ArrayList<>();
	private JButton addBtn;

    private JTextField voltValue, cvOff;
    private JTextField currValue, ccOff;
    private JTextField iterationValue, iterationOff;

    private JTextField outVoltPass, outVoltTol, outVoltOffset;
    private JTextField outCurrPass, outCurrTol, outCurrOffset;
    private JTextField effPass, effTol, effOffset;

    //private JComboBox<Integer> startBox;
    //private JComboBox<Integer> endBox;

    private JPanel ldrSection;
    private JPanel ldrRowsPanel;

    private JRadioButton enableBtn;
    private JRadioButton disableBtn;

    private Map<Integer,JTextField> passMap=new HashMap<>();
    private Map<Integer,JTextField> tolMap=new HashMap<>();
    private Map<Integer,JTextField> offsetMap=new HashMap<>();

    private Color bg = new Color(235, 240, 248);   
private Color card = Color.WHITE;
private Color accent = new Color(79, 140, 255);

    public ToleranceConfigDialog(Window parent,JSONObject json){

    super(parent,"Set Parameters",ModalityType.APPLICATION_MODAL);

    setSize(1100,650);
    setLocationRelativeTo(parent);
    setLayout(new BorderLayout());
    getContentPane().setBackground(bg);

    JLabel title=new JLabel("Set Parameters",SwingConstants.CENTER);
    title.setFont(new Font("Segoe UI",Font.BOLD,26));
title.setForeground(new Color(30,30,30));
title.setBorder(BorderFactory.createEmptyBorder(15,0,10,0));
    add(title,BorderLayout.NORTH);

    JPanel center=new JPanel();
    center.setLayout(new BoxLayout(center,BoxLayout.Y_AXIS));
    center.setBackground(bg);

    center.add(createTopSections());
    center.add(createLdrStatus());
    //center.add(createLdrIndex());
    center.add(createLdrRowsPanel());

    JScrollPane scroll = new JScrollPane(center);
scroll.setBorder(null);
scroll.getVerticalScrollBar().setUnitIncrement(12);
add(scroll, BorderLayout.CENTER);

    JButton save=new JButton("Save");
    save.setBackground(accent);
save.setForeground(Color.WHITE);
save.setFont(new Font("Segoe UI", Font.BOLD,14));
save.setFocusPainted(false);
save.setBorder(BorderFactory.createEmptyBorder(10,25,10,25));
save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    save.addActionListener(e->save(json));

    JPanel bottom=new JPanel();
    bottom.setBackground(bg);
    bottom.add(save);

    add(bottom,BorderLayout.SOUTH);

    //  IMPORTANT
    loadExistingValues(json);

    setVisible(true);
}

    private JPanel createTopSections(){

        JPanel main=new JPanel(new GridLayout(1,2,30,10));
        main.setBackground(bg);
        main.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));

        main.add(createGuiToHardware());
        main.add(createHardwareToGui());

        return main;
    }

    private JPanel createGuiToHardware(){

        JPanel p=new JPanel(new GridLayout(4,2,8,8));
        p.setBorder(BorderFactory.createTitledBorder("POWER SUPPLY CONFIGURATION"));

        p.add(new JLabel(""));
        p.add(new JLabel("Value", SwingConstants.CENTER));
        p.add(new JLabel("CC/CV Offset", SwingConstants.CENTER));

        p.add(new JLabel("Voltage(V)"));
        voltValue=createField();
        cvOff=createField();
        p.add(voltValue);
        p.add(cvOff);

        p.add(new JLabel("Current(A)"));
        currValue=createField();
        ccOff=createField();
        p.add(currValue);
        p.add(ccOff);
        
        p.add(new JLabel("No. of Iterations"));
        iterationValue=createField();
        iterationOff=createField();
        p.add(iterationValue);
        p.add(iterationOff);
        
        return p;
    }

    private JPanel createHardwareToGui(){

        JPanel p=new JPanel(new GridLayout(4,4,8,8));
        p.setBorder(BorderFactory.createTitledBorder("VALIDATION CRITERIA"));

        p.add(new JLabel(""));
        p.add(new JLabel("Pass Value", SwingConstants.CENTER));
        p.add(new JLabel("Tolerance(%)", SwingConstants.CENTER));
        p.add(new JLabel("Offset", SwingConstants.CENTER));

        p.add(new JLabel("Output Voltage(V)"));
        outVoltPass=createField();
        outVoltTol=createField();
        outVoltOffset=createField();
        p.add(outVoltPass); p.add(outVoltTol); p.add(outVoltOffset);

        p.add(new JLabel("Output Current(A)"));
        outCurrPass=createField();
        outCurrTol=createField();
        outCurrOffset=createField();
        p.add(outCurrPass); p.add(outCurrTol); p.add(outCurrOffset);

        p.add(new JLabel("Efficiency"));
        effPass=createField();
        effTol=createField();
        effOffset=createField();
        p.add(effPass); p.add(effTol); p.add(effOffset);

        return p;
    }

    private JTextField createField(){
        JTextField f=new JTextField();
        f.setPreferredSize(new Dimension(70,24));
        return f;
    }

    private JPanel createLdrStatus(){
    	

        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBackground(bg);

        p.add(new JLabel("LDR Status"));

        enableBtn=new JRadioButton("Enable");
        disableBtn=new JRadioButton("Disable",true);

        ButtonGroup g=new ButtonGroup();
        g.add(enableBtn);
        g.add(disableBtn);

        p.add(enableBtn);
        p.add(disableBtn);

        enableBtn.addActionListener(e -> {

            ldrRowsPanel.setVisible(true);
            addBtn.setVisible(true);

            ldrRowsPanel.removeAll();
            ldrRowsPanel.add(createHeader());
            ldrRowsPanel.add(addBtn);
            ldrRows.clear();
        });

        disableBtn.addActionListener(e -> {
            addBtn.setVisible(false);

            ldrRowsPanel.removeAll();
            ldrRowsPanel.add(createHeader());
            ldrRowsPanel.add(addBtn);
            ldrRows.clear();

            ldrRowsPanel.revalidate();
            ldrRowsPanel.repaint();
        });

        return p;
    }
    
   class LdrRow {

    JTextField nameField;   //  NEW
    JComboBox<Integer> indexBox;
    JTextField passField;
    JTextField tolField;
    JTextField offsetField;
    JPanel rowPanel;

    public LdrRow(ToleranceConfigDialog parent, Set<Integer> used){

    rowPanel = new JPanel(new GridLayout(1,6,10,5));

    // NAME FIELD WITH PLACEHOLDER
    nameField = new JTextField();
    nameField.setForeground(Color.GRAY);
    nameField.setPreferredSize(new Dimension(120,26));
    nameField.setToolTipText("Enter LDR Name");

    // Rounded modern border
    nameField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(200,200,200),1,true),
        BorderFactory.createEmptyBorder(5,8,5,8)
    ));

    nameField.addFocusListener(new FocusAdapter() {

        @Override
        public void focusGained(FocusEvent e) {
            if (nameField.getText().equals("e.g. High Beam LDR")) {
                nameField.setText("");
                nameField.setForeground(Color.BLACK);
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            if (nameField.getText().trim().isEmpty()) {
                nameField.setText("e.g. High Beam LDR");
                nameField.setForeground(Color.GRAY);
            }
        }
    });

    //  INDEX DROPDOWN
    indexBox = new JComboBox<>();
    for(int i=1;i<=30;i++){
        if(!used.contains(i)){
            indexBox.addItem(i);
        }
    }

    //  INPUT FIELDS
    passField = parent.createField();
    tolField = parent.createField();
    offsetField = parent.createField();

    //  REMOVE BUTTON (MODERN RED)
    JButton removeBtn = new JButton("✖");
    removeBtn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));

    removeBtn.setBackground(new Color(220, 53, 69));
    removeBtn.setForeground(Color.WHITE);
    removeBtn.setFocusPainted(false);
    removeBtn.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));
    removeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    // Hover effect 
    removeBtn.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            removeBtn.setBackground(new Color(200, 35, 51));
        }
        public void mouseExited(java.awt.event.MouseEvent evt) {
            removeBtn.setBackground(new Color(220, 53, 69));
        }
    });

    // Remove action
    removeBtn.addActionListener(e -> {
        parent.ldrRowsPanel.remove(rowPanel);
        parent.ldrRows.remove(this);
        parent.ldrRowsPanel.revalidate();
        parent.ldrRowsPanel.repaint();
    });

    //  ADD COMPONENTS
    rowPanel.add(nameField);
    rowPanel.add(indexBox);
    rowPanel.add(passField);
    rowPanel.add(tolField);
    rowPanel.add(offsetField);
    rowPanel.add(removeBtn);
}
}
    
    

 /*   private JPanel createLdrIndex(){

        ldrSection=new JPanel(new FlowLayout(FlowLayout.LEFT));
        ldrSection.setBackground(bg);

        startBox=new JComboBox<>();
        for(int i=01;i<=30;i++) startBox.addItem(i);

        endBox=new JComboBox<>();

        startBox.addActionListener(e->updateEndDropdown());
        endBox.addActionListener(e->createLdrRows());

        ldrSection.add(new JLabel("Start"));
        ldrSection.add(startBox);

        ldrSection.add(new JLabel("End"));
        ldrSection.add(endBox);

        return ldrSection;
    } */

  /*  private JPanel createLdrRowsPanel(){

        ldrRowsPanel=new JPanel();
        ldrRowsPanel.setLayout(new BoxLayout(ldrRowsPanel,BoxLayout.Y_AXIS));
        ldrRowsPanel.setBackground(bg);

        return ldrRowsPanel;
    }*/
    private JPanel createHeader(){

    JPanel header = new JPanel(new GridLayout(1,6,10,5)); // 5 → 6

    header.add(new JLabel("LDR Name", SwingConstants.CENTER)); // CHANGE
    header.add(new JLabel("Index", SwingConstants.CENTER));
    header.add(new JLabel("Pass Value", SwingConstants.CENTER));
    header.add(new JLabel("Tolerance(%)", SwingConstants.CENTER));
    header.add(new JLabel("Offset Value", SwingConstants.CENTER));
    //header.add(new JLabel("")); // for button alignment
    header.add(new JLabel("Remove", SwingConstants.CENTER));

    return header;
}
    
    private JPanel createLdrRowsPanel(){

        ldrRowsPanel=new JPanel();
        ldrRowsPanel.setLayout(new BoxLayout(ldrRowsPanel,BoxLayout.Y_AXIS));
        ldrRowsPanel.setBackground(bg);

        // Header
        ldrRowsPanel.add(createHeader());

        // Add Button (BOTTOM)
        addBtn = new JButton("Add LDR");

        addBtn.setVisible(false); // YAHI ADD KARNA HAI

        addBtn.addActionListener(e -> addLdrRow());

        ldrRowsPanel.add(addBtn);

        return ldrRowsPanel;
    }
    private void addLdrRow(){

        // Duplicate check
        Set<Integer> used = new HashSet<>();
        for(LdrRow r : ldrRows){
            used.add((int) r.indexBox.getSelectedItem());
        }

        // YAHI MAIN FIX HAI
        LdrRow row = new LdrRow(this, used);

        ldrRows.add(row);

        // insert above button
        ldrRowsPanel.add(row.rowPanel, ldrRowsPanel.getComponentCount()-1);

        ldrRowsPanel.revalidate();
        ldrRowsPanel.repaint();
    }

  /*  private void updateEndDropdown(){

        endBox.removeAllItems();

        int start=(int)startBox.getSelectedItem();

        for(int i=start+1;i<=30;i++)
            endBox.addItem(i);
    } */

 /*   private void createLdrRows(){

        ldrRowsPanel.removeAll();

        if(endBox.getSelectedItem()==null) return;

        int start=(int)startBox.getSelectedItem();
        int end=(int)endBox.getSelectedItem();

        JPanel header=new JPanel(new GridLayout(1,4));
        header.add(new JLabel(""));
        header.add(new JLabel("Pass"));
        header.add(new JLabel("Tolerance"));
        header.add(new JLabel("Offset"));

        ldrRowsPanel.add(header);

        for(int i=start;i<=end;i++){

            JPanel row=new JPanel(new GridLayout(1,4));

            JTextField pass=createField();
            JTextField tol=createField();
            JTextField off=createField();

            passMap.put(i,pass);
            tolMap.put(i,tol);
            offsetMap.put(i,off);

            row.add(new JLabel("LDR "+i));
            row.add(pass);
            row.add(tol);
            row.add(off);

            ldrRowsPanel.add(row);
        } */

        
    private void loadExistingValues(JSONObject json){

    if(!json.has("tolerance")) return;

    JSONObject tol = json.getJSONObject("tolerance");

    if(tol.has("voltage(v)")){
        JSONObject o = tol.getJSONObject("voltage(v)");
        voltValue.setText(String.valueOf(o.optDouble("value",0)));
        cvOff.setText(String.valueOf(o.optDouble("cv Offset",0)));
    }

    if(tol.has("current(a)")){
        JSONObject o = tol.getJSONObject("current(a)");
        currValue.setText(String.valueOf(o.optDouble("value",0)));
        ccOff.setText(String.valueOf(o.optDouble("cc Offset",0)));
    }
    
    if(tol.has("No. of Iterations")){
        JSONObject o = tol.getJSONObject("No. of Iterations");
        iterationValue.setText(String.valueOf(o.optDouble("value",0)));
        iterationOff.setText(String.valueOf(o.optDouble("Iteration Offset",0)));
    }

    if(tol.has("output voltage")){
        JSONObject o = tol.getJSONObject("output voltage");
        outVoltPass.setText(String.valueOf(o.optDouble("pass",0)));
        outVoltTol.setText(String.valueOf(o.optDouble("tolerance",0)));
        outVoltOffset.setText(String.valueOf(o.optDouble("offset",0)));
    }

    if(tol.has("output current")){
        JSONObject o = tol.getJSONObject("output current");
        outCurrPass.setText(String.valueOf(o.optDouble("pass",0)));
        outCurrTol.setText(String.valueOf(o.optDouble("tolerance",0)));
        outCurrOffset.setText(String.valueOf(o.optDouble("offset",0)));
    }

    if(tol.has("efficiency")){
        JSONObject o = tol.getJSONObject("efficiency");
        effPass.setText(String.valueOf(o.optDouble("pass",0)));
        effTol.setText(String.valueOf(o.optDouble("tolerance",0)));
        effOffset.setText(String.valueOf(o.optDouble("offset",0)));
    }

    if(tol.has("ldr")){

        JSONObject ldr = tol.getJSONObject("ldr");

        int enabled = ldr.optInt("enabled",0);

        if(enabled==1){
    enableBtn.setSelected(true);

    
    ldrRowsPanel.setVisible(true);
    addBtn.setVisible(true);

}else{
    disableBtn.setSelected(true);
    return;
}

        int start = ldr.optInt("start",1);
        int end = ldr.optInt("end",start);

     //   startBox.setSelectedItem(start);

     //   updateEndDropdown();

     //   endBox.setSelectedItem(end);

     //   createLdrRows();

        if(ldr.has("values")){

        	JSONObject values = ldr.getJSONObject("values");

        	for(String key:values.keySet()){

        	    int index=Integer.parseInt(key);

        	    JSONObject obj=values.getJSONObject(key);

        	    LdrRow row = new LdrRow(this, new HashSet<>());

        	    row.indexBox.setSelectedItem(index);
                    row.nameField.setText(obj.optString("name","")); //New
        	    row.passField.setText(String.valueOf(obj.optDouble("pass",0)));
        	    row.tolField.setText(String.valueOf(obj.optDouble("tolerance",0)));
        	    row.offsetField.setText(String.valueOf(obj.optDouble("offset",0)));

        	    ldrRows.add(row);
        	    ldrRowsPanel.add(row.rowPanel, ldrRowsPanel.getComponentCount()-1);
        	}

        	ldrRowsPanel.revalidate();
        	ldrRowsPanel.repaint();
        }
    }
}

    private void save(JSONObject json){

        JSONObject tolerance=new JSONObject();

        JSONObject voltage=new JSONObject();
        voltage.put("value",parse(voltValue));
        voltage.put("cv Offset", (float) parse(cvOff));
        voltage.put("tolerance",0);
        tolerance.put("voltage(v)",voltage);

        JSONObject current=new JSONObject();
        current.put("value",parse(currValue));
        current.put("cc Offset", (float) parse(ccOff));
        current.put("tolerance",0);
        tolerance.put("current(a)",current);

        JSONObject iteration=new JSONObject();
        iteration.put("value",parse(iterationValue));
        iteration.put("iteration Offset", (float) parse(iterationOff));
        iteration.put("tolerance",0);
        tolerance.put("No. of Iterations",iteration);
        
        JSONObject outVolt=new JSONObject();
        outVolt.put("pass",parse(outVoltPass));
        outVolt.put("tolerance",parse(outVoltTol));
        outVolt.put("offset",parse(outVoltOffset));
        tolerance.put("output voltage",outVolt);

        JSONObject outCurr=new JSONObject();
        outCurr.put("pass",parse(outCurrPass));
        outCurr.put("tolerance",parse(outCurrTol));
        outCurr.put("offset",parse(outCurrOffset));
        tolerance.put("output current",outCurr);

        JSONObject eff=new JSONObject();
        eff.put("pass",parse(effPass));
        eff.put("tolerance",parse(effTol));
        eff.put("offset",parse(effOffset));
        tolerance.put("efficiency",eff);

        JSONObject ldr=new JSONObject();

        if(enableBtn.isSelected()){

            JSONObject values = new JSONObject();
            Set<Integer> used = new HashSet<>();

            for(LdrRow row : ldrRows){

                int index = (int) row.indexBox.getSelectedItem();

                if(used.contains(index)){
                    JOptionPane.showMessageDialog(this,"Duplicate LDR "+index);
                    return;
                }

                used.add(index);

                JSONObject obj = new JSONObject();
                obj.put("name", row.nameField.getText()); //NEW
                obj.put("pass", parse(row.passField));
                obj.put("tolerance", parse(row.tolField));
                obj.put("offset", parse(row.offsetField));

                values.put(String.valueOf(index), obj);
            }

            ldr.put("enabled",1);
            ldr.put("values",values);
        }
        else{

            ldr.put("enabled",0);
            ldr.put("start",0);
            ldr.put("end",0);
        }

        tolerance.put("ldr",ldr);

        json.put("tolerance",tolerance);

        JOptionPane.showMessageDialog(this,"Saved Successfully");
        dispose();
    }

    private double parse(JTextField f){

        if(f.getText()==null || f.getText().trim().isEmpty())
            return 0.0;

        return Double.parseDouble(f.getText());
    }
}