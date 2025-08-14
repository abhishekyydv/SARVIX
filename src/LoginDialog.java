import javax.swing.*;

public class LoginDialog {
    public static boolean authenticate(JFrame parent) {
        String user = JOptionPane.showInputDialog(parent, "Enter username:");
        String pass = JOptionPane.showInputDialog(parent, "Enter password:");

        return "admin".equals(user) && "123".equals(pass);
    }
}

