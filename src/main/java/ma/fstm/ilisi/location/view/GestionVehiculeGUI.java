package ma.fstm.ilisi.location.view;

import ma.fstm.ilisi.location.controller.CtrVehicule;
import ma.fstm.ilisi.location.model.Vehicule;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GestionVehiculeGUI extends JFrame {

    private final CtrVehicule controller = new CtrVehicule();

    private JTextField tfId, tfMatricule, tfMarque, tfModele, tfPrixJour;
    private JCheckBox cbDisponible;
    private DefaultTableModel model;
    private JTable table;

    public GestionVehiculeGUI() {
        setTitle("Gestion Véhicules (Hibernate+)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1050, 560);
        setLocationRelativeTo(null);

        initUI();
        loadVehicules();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(10,10));
        main.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;

        int y=0;
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("ID (modif/supp):"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        tfId = new JTextField(10);
        form.add(tfId, gbc);

        y++;
        gbc.gridx=0; gbc.gridy=y; gbc.fill=GridBagConstraints.NONE; gbc.weightx=0;
        form.add(new JLabel("Matricule:"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        tfMatricule = new JTextField(20);
        form.add(tfMatricule, gbc);

        y++;
        gbc.gridx=0; gbc.gridy=y;
        form.add(new JLabel("Marque:"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        tfMarque = new JTextField(20);
        form.add(tfMarque, gbc);

        y++;
        gbc.gridx=0; gbc.gridy=y;
        form.add(new JLabel("Modèle:"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        tfModele = new JTextField(20);
        form.add(tfModele, gbc);

        y++;
        gbc.gridx=0; gbc.gridy=y;
        form.add(new JLabel("Prix/jour:"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        tfPrixJour = new JTextField(20);
        form.add(tfPrixJour, gbc);

        y++;
        gbc.gridx=0; gbc.gridy=y;
        form.add(new JLabel("Disponible:"), gbc);
        gbc.gridx=1;
        cbDisponible = new JCheckBox("Oui", true);
        form.add(cbDisponible, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        JButton bAdd = new JButton("Ajouter");
        bAdd.addActionListener(e -> addVehicule());
        JButton bUpd = new JButton("Modifier");
        bUpd.addActionListener(e -> updateVehicule());
        JButton bDel = new JButton("Supprimer");
        bDel.addActionListener(e -> deleteVehicule());
        JButton bRef = new JButton("Actualiser");
        bRef.addActionListener(e -> loadVehicules());

        btns.add(bAdd); btns.add(bUpd); btns.add(bDel); btns.add(bRef);

        gbc.gridx=0; gbc.gridy=y+1; gbc.gridwidth=2;
        form.add(btns, gbc);

        model = new DefaultTableModel(new String[]{"ID","Matricule","Marque","Modèle","Prix/jour","Disponible"},0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(e -> fillFromTable());

        main.add(form, BorderLayout.NORTH);
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        add(main);
    }

    private void fillFromTable(){
        int row = table.getSelectedRow();
        if(row<0) return;
        tfId.setText(String.valueOf(model.getValueAt(row,0)));
        tfMatricule.setText(String.valueOf(model.getValueAt(row,1)));
        tfMarque.setText(String.valueOf(model.getValueAt(row,2)));
        tfModele.setText(String.valueOf(model.getValueAt(row,3)));
        tfPrixJour.setText(String.valueOf(model.getValueAt(row,4)));
        cbDisponible.setSelected("Oui".equals(String.valueOf(model.getValueAt(row,5))));
    }

    private void loadVehicules(){
        model.setRowCount(0);
        for(Vehicule v: controller.afficher()){
            model.addRow(new Object[]{
                    v.getId(), v.getMatricule(), v.getMarque(), v.getModele(), v.getPrixJour(),
                    v.isDisponible() ? "Oui" : "Non"
            });
        }
    }

    private void addVehicule(){
        try{
            controller.ajouter(tfMatricule.getText(), tfMarque.getText(), tfModele.getText(),
                    Double.parseDouble(tfPrixJour.getText()));
            clearFields();
            loadVehicules();
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this, ex.getMessage(),"Erreur",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateVehicule(){
        try{
            Long id = Long.parseLong(tfId.getText().trim());
            controller.modifier(id, tfMatricule.getText(), tfMarque.getText(), tfModele.getText(),
                    Double.parseDouble(tfPrixJour.getText()), cbDisponible.isSelected());
            clearFields();
            loadVehicules();
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this, ex.getMessage(),"Erreur",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteVehicule(){
        try{
            Long id = Long.parseLong(tfId.getText().trim());
            int confirm = JOptionPane.showConfirmDialog(this, "Supprimer ce véhicule ?", "Confirmation", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION){
                controller.supprimer(id);
                clearFields();
                loadVehicules();
            }
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this, ex.getMessage(),"Erreur",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields(){
        tfId.setText("");
        tfMatricule.setText("");
        tfMarque.setText("");
        tfModele.setText("");
        tfPrixJour.setText("");
        cbDisponible.setSelected(true);
    }
}
