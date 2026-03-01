package ma.fstm.ilisi.location.view;

import ma.fstm.ilisi.location.controller.CtrClient;
import ma.fstm.ilisi.location.model.Client;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GestionClientGUI extends JFrame {

    private final CtrClient controller = new CtrClient();

    private JTextField tfId, tfName;
    private DefaultTableModel model;
    private JTable table;

    public GestionClientGUI() {
        setTitle("Gestion Clients (Hibernate+)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(850, 520);
        setLocationRelativeTo(null);

        initUI();
        loadClients();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(10,10));
        main.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx=0; gbc.gridy=0;
        form.add(new JLabel("ID (modif/supp):"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        tfId = new JTextField(10);
        form.add(tfId, gbc);

        gbc.gridx=0; gbc.gridy=1; gbc.fill=GridBagConstraints.NONE; gbc.weightx=0;
        form.add(new JLabel("Nom:"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        tfName = new JTextField(20);
        form.add(tfName, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        JButton bAdd = new JButton("Ajouter");
        bAdd.addActionListener(e -> addClient());
        JButton bUpd = new JButton("Modifier");
        bUpd.addActionListener(e -> updateClient());
        JButton bDel = new JButton("Supprimer");
        bDel.addActionListener(e -> deleteClient());
        JButton bRef = new JButton("Actualiser");
        bRef.addActionListener(e -> loadClients());

        btns.add(bAdd); btns.add(bUpd); btns.add(bDel); btns.add(bRef);

        gbc.gridx=0; gbc.gridy=2; gbc.gridwidth=2;
        form.add(btns, gbc);

        model = new DefaultTableModel(new String[]{"ID","Nom"},0) {
            @Override public boolean isCellEditable(int r, int c){ return false; }
        };
        table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(e -> fillFromTable());

        main.add(form, BorderLayout.NORTH);
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        add(main);
    }

    private void fillFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        tfId.setText(String.valueOf(model.getValueAt(row,0)));
        tfName.setText(String.valueOf(model.getValueAt(row,1)));
    }

    private void loadClients() {
        model.setRowCount(0);
        for (Client c : controller.afficher()) {
            model.addRow(new Object[]{c.getId(), c.getName()});
        }
    }

    private void addClient() {
        try {
            controller.ajouter(tfName.getText());
            tfId.setText(""); tfName.setText("");
            loadClients();
            JOptionPane.showMessageDialog(this, "Client ajouté!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateClient() {
        try {
            Long id = Long.parseLong(tfId.getText().trim());
            controller.modifier(id, tfName.getText());
            tfId.setText(""); tfName.setText("");
            loadClients();
            JOptionPane.showMessageDialog(this, "Client modifié!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteClient() {
        try {
            Long id = Long.parseLong(tfId.getText().trim());
            int confirm = JOptionPane.showConfirmDialog(this, "Supprimer ce client ?", "Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                controller.supprimer(id);
                tfId.setText(""); tfName.setText("");
                loadClients();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
