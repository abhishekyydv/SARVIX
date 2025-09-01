public class Main {

    public static void main(String[] args) {
        SplashScreen splash = new SplashScreen();
        splash.showSplash(2000); // Show for 3 seconds
        javax.swing.SwingUtilities.invokeLater(() -> {
            new MainUI().setVisible(true);
        });
    }
}
