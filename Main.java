package main;

import javax.swing.SwingUtilities;
import ui.LibraryManagementGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LibraryManagementGUI();
        });
    }
}
