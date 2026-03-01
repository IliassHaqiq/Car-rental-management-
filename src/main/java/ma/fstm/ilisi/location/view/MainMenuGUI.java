package ma.fstm.ilisi.location.view;

import javax.swing.*;
import java.awt.*;

public class MainMenuGUI extends JFrame {

    public MainMenuGUI() {
        setTitle("Gestion Location (Hibernate+) - MVC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 270);
        setLocationRelativeTo(null);

        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel title = new JLabel("Menu principal (Hibernate+)", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        p.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1,3,12,12));
        JButton bClients = new JButton("Clients");
        bClients.addActionListener(e -> new GestionClientGUI().setVisible(true));

        JButton bVeh = new JButton("Véhicules");
        bVeh.addActionListener(e -> new GestionVehiculeGUI().setVisible(true));

        JButton bLoc = new JButton("Locations");
        bLoc.addActionListener(e -> new GestionLocationGUI().setVisible(true));

        center.add(bClients);
        center.add(bVeh);
        center.add(bLoc);

        p.add(center, BorderLayout.CENTER);
        add(p);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new MainMenuGUI().setVisible(true);
        });
    }
}
