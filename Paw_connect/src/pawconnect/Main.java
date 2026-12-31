package pawconnect;

import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import pawconnect.data.DataPersistence;
import pawconnect.data.DataStore;
import pawconnect.view.MainFrame;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            DataStore store = new DataStore();
            if (DataPersistence.hasSavedData()) {
                try {
                    DataPersistence.loadAll(store);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null,
                            "Could not read saved data (IOException): " + ex.getMessage()
                                    + "\nLoading the built-in sample records instead.",
                            "Data Load Warning", JOptionPane.WARNING_MESSAGE);
                    store.resetToSampleData();
                }
            }
            MainFrame frame = new MainFrame(store);
            frame.setVisible(true);
            frame.showStartupLogin();
        });
    }
}
