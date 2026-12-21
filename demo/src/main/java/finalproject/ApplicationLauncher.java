package finalproject;

import java.awt.Window;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.SwingUtilities;

public final class ApplicationLauncher {

    public static void main(String[] args) {
        launchAll();
    }
    private ApplicationLauncher() {
    }

    public static void launchAll() {
        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {
            ReceivingUI.createAndShowGui();
            KioskAlphaMain.createAndShowGui();
            LoginUI.createAndShowGui();
        });
    }

    static void closeAllWindows() {
        for (Window window : Window.getWindows()) {
            window.dispose();
        }
    }
}
