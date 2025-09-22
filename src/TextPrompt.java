import java.awt.*;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.event.*;
import javax.swing.text.*;

public class TextPrompt extends JLabel implements FocusListener, DocumentListener {
    private final JTextComponent component;
    private final Document document;

    public TextPrompt(String text, JTextComponent component) {
        this.component = component;
        this.document = component.getDocument();

        setText(text);
        setFont(component.getFont());
        setForeground(Color.GRAY);
        setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        setHorizontalAlignment(LEADING);

        component.addFocusListener(this);
        document.addDocumentListener(this);

        component.setLayout(new BorderLayout());
        component.add(this);
        checkForPrompt();
    }

    private void checkForPrompt() {
        setVisible(component.getText().isEmpty());
    }

    @Override public void focusGained(FocusEvent e) { checkForPrompt(); }
    @Override public void focusLost(FocusEvent e) { checkForPrompt(); }
    @Override public void insertUpdate(DocumentEvent e) { checkForPrompt(); }
    @Override public void removeUpdate(DocumentEvent e) { checkForPrompt(); }
    @Override public void changedUpdate(DocumentEvent e) {}
}
