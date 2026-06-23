import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class SplashScreen extends JWindow {

    public SplashScreen() {
        // Set transparent background
        setBackground(new Color(0, 0, 0, 0));
        getContentPane().setBackground(new Color(0, 0, 0, 0));

        BufferedImage image = null;
        try {
            image = ImageIO.read(getClass().getResource("/resources/splashScreen.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (image != null) {
            JLabel logoLabel = new JLabel(new ImageIcon(image));
            logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
            logoLabel.setVerticalAlignment(SwingConstants.CENTER);
            logoLabel.setOpaque(false); // Don't draw background

            getContentPane().add(logoLabel, BorderLayout.CENTER);
            setSize(image.getWidth(), image.getHeight());
            setLocationRelativeTo(null); // Center on screen
        }
    }

    public void showSplash(int duration) {
        setOpacity(0f); // Start invisible
        setVisible(true);

        Timer timer = new Timer(50, e -> {
            float opacity = getOpacity();
            if (opacity < 1f) {
                setOpacity(Math.min(opacity + 0.05f, 1f));
            } else {
                ((Timer) e.getSource()).stop();
            }
        });
        timer.start();

        try {
            Thread.sleep(duration);
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }

        setVisible(false);
        dispose();
    }
}
