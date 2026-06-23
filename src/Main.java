import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    private static MainUI instance;         // reference to main UI
    private static final int PORT = 33333;  // unique port for single instance
    

    public static void main(String[] args) {
        FlatLightLaf.setup();
        try {
            UIManager.setLookAndFeel(
                "javax.swing.plaf.nimbus.NimbusLookAndFeel"
            );
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        try {
            // Try to open a server socket --- succeeds only for the first instance
            ServerSocket server = new ServerSocket(PORT);
            SplashScreen splash = new SplashScreen();
            splash.showSplash(2000);

            // First instance -- run normally
            SwingUtilities.invokeLater(() -> {
                // Show splash
               //SplashScreen splash = new SplashScreen();
                //splash.showSplash(2000);

                // Launch main UI
                instance = new MainUI();
                instance.setVisible(true);
            });

            // Listen for second instance attempts
            new Thread(() -> {
                while (true) {
                    try {
                        Socket socket = server.accept(); // triggered by second launch
                        socket.close();
                        bringToFront(); // bring already running window forward
                    } catch (IOException e) {
                        break;
                    }
                }
            }).start();

        } catch (IOException e) {
            // Second instance --- notify first instance, then exit
            try {
                new Socket("localhost", PORT).close();
            } catch (IOException ignored) {}
            System.exit(0);
        }
    }

    // Bring the running UI to front if already open
    private static void bringToFront() {
        if (instance != null) {
            SwingUtilities.invokeLater(() -> {
                instance.setExtendedState(JFrame.NORMAL); // restore if minimized
                instance.toFront();
                instance.requestFocus();
            });
        }
    }
}
