package ma.fstm.ilisi.location.view;

import ma.fstm.ilisi.location.controller.CtrClient;
import ma.fstm.ilisi.location.controller.CtrLocation;
import ma.fstm.ilisi.location.controller.CtrVehicule;
import ma.fstm.ilisi.location.model.Client;
import ma.fstm.ilisi.location.model.Location;
import ma.fstm.ilisi.location.model.StatutLocation;
import ma.fstm.ilisi.location.model.Vehicule;
import ma.fstm.ilisi.location.service.FactureService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;

public class GestionLocationGUI extends JFrame {

    private final CtrLocation ctrLocation = new CtrLocation();
    private final CtrClient ctrClient = new CtrClient();
    private final CtrVehicule ctrVehicule = new CtrVehicule();
    private final FactureService factureService = new FactureService();

    private JComboBox<Client> cbClients;
    private JComboBox<Vehicule> cbVehicules;
    private JTextField tfDateDebut, tfDateFin;

    private JTextField tfLocationIdAction, tfDateRetour, tfCoefRetard;

    private JComboBox<Client> cbFiltreClient;
    private JComboBox<Vehicule> cbFiltreVehicule;
    private JComboBox<StatutLocation> cbFiltreStatut;
    private JTextField tfFiltreDateFrom, tfFiltreDateTo;

    private DefaultTableModel model;
    private JTable table;

    public GestionLocationGUI() {
        setTitle("Gestion Locations (Hibernate+) - Réservation / Pénalité / PDF / Filtres");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1300, 760);
        setLocationRelativeTo(null);

        initUI();
        refreshAll();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(10,10));
        main.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel north = new JPanel(new GridLayout(3,1,10,10));

        JPanel pCreate = new JPanel(new GridBagLayout());
        pCreate.setBorder(BorderFactory.createTitledBorder("Créer: Réserver ou Louer (véhicules filtrés par période)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;

        int y=0;
        gbc.gridx=0; gbc.gridy=y; pCreate.add(new JLabel("Client:"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        cbClients = new JComboBox<>();
        pCreate.add(cbClients, gbc);

        y++;
        gbc.gridx=0; gbc.gridy=y; gbc.fill=GridBagConstraints.NONE; gbc.weightx=0;
        pCreate.add(new JLabel("Date début (YYYY-MM-DD):"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        tfDateDebut = new JTextField(12);
        tfDateDebut.setText(LocalDate.now().toString());
        pCreate.add(tfDateDebut, gbc);

        y++;
        gbc.gridx=0; gbc.gridy=y;
        pCreate.add(new JLabel("Date fin (YYYY-MM-DD):"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        tfDateFin = new JTextField(12);
        tfDateFin.setText(LocalDate.now().plusDays(1).toString());
        pCreate.add(tfDateFin, gbc);

        y++;
        gbc.gridx=0; gbc.gridy=y;
        pCreate.add(new JLabel("Véhicule (disponibles sur période):"), gbc);
        gbc.gridx=1; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        cbVehicules = new JComboBox<>();
        pCreate.add(cbVehicules, gbc);

        y++;
        gbc.gridx=0; gbc.gridy=y; gbc.gridwidth=2;
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));

        JButton bReloadVeh = new JButton("Charger véhicules");
        bReloadVeh.addActionListener(e -> reloadVehiculesForDates());

        JButton bReserver = new JButton("Réserver");
        bReserver.addActionListener(e -> reserver());

        JButton bLouer = new JButton("Louer");
        bLouer.addActionListener(e -> louer());

        JButton bRefresh = new JButton("Actualiser tout");
        bRefresh.addActionListener(e -> refreshAll());

        btns.add(bReloadVeh);
        btns.add(bReserver);
        btns.add(bLouer);
        btns.add(bRefresh);
        pCreate.add(btns, gbc);

        JPanel pActions = new JPanel(new GridBagLayout());
        pActions.setBorder(BorderFactory.createTitledBorder("Actions: Confirmer réservation / Retour + Pénalité / Facture PDF"));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(5,5,5,5);
        gbc2.anchor = GridBagConstraints.WEST;

        int y2=0;
        gbc2.gridx=0; gbc2.gridy=y2; pActions.add(new JLabel("ID Location:"), gbc2);
        gbc2.gridx=1; gbc2.fill=GridBagConstraints.HORIZONTAL; gbc2.weightx=1;
        tfLocationIdAction = new JTextField(10);
        pActions.add(tfLocationIdAction, gbc2);

        y2++;
        gbc2.gridx=0; gbc2.gridy=y2;
        pActions.add(new JLabel("Date retour (YYYY-MM-DD):"), gbc2);
        gbc2.gridx=1; gbc2.fill=GridBagConstraints.HORIZONTAL; gbc2.weightx=1;
        tfDateRetour = new JTextField(12);
        tfDateRetour.setText(LocalDate.now().toString());
        pActions.add(tfDateRetour, gbc2);

        y2++;
        gbc2.gridx=0; gbc2.gridy=y2;
        pActions.add(new JLabel("Coef retard (ex: 1.5):"), gbc2);
        gbc2.gridx=1;
        tfCoefRetard = new JTextField(12);
        tfCoefRetard.setText("1.5");
        pActions.add(tfCoefRetard, gbc2);

        y2++;
        gbc2.gridx=0; gbc2.gridy=y2; gbc2.gridwidth=2;
        JPanel btns2 = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));

        JButton bConfirmer = new JButton("Confirmer réservation");
        bConfirmer.addActionListener(e -> confirmer());

        JButton bRetour = new JButton("Retourner (calc pénalité)");
        bRetour.addActionListener(e -> retourner());

        JButton bPDF = new JButton("Exporter facture PDF");
        bPDF.addActionListener(e -> exporterPdf());

        btns2.add(bConfirmer);
        btns2.add(bRetour);
        btns2.add(bPDF);

        pActions.add(btns2, gbc2);

        JPanel pFiltres = new JPanel(new GridBagLayout());
        pFiltres.setBorder(BorderFactory.createTitledBorder("Recherche & filtres"));
        GridBagConstraints gbc3 = new GridBagConstraints();
        gbc3.insets = new Insets(5,5,5,5);
        gbc3.anchor = GridBagConstraints.WEST;

        int y3=0;
        gbc3.gridx=0; gbc3.gridy=y3; pFiltres.add(new JLabel("Client:"), gbc3);
        gbc3.gridx=1; gbc3.fill=GridBagConstraints.HORIZONTAL; gbc3.weightx=1;
        cbFiltreClient = new JComboBox<>();
        pFiltres.add(cbFiltreClient, gbc3);

        gbc3.gridx=2; gbc3.gridy=y3;
        pFiltres.add(new JLabel("Véhicule:"), gbc3);
        gbc3.gridx=3; gbc3.fill=GridBagConstraints.HORIZONTAL; gbc3.weightx=1;
        cbFiltreVehicule = new JComboBox<>();
        pFiltres.add(cbFiltreVehicule, gbc3);

        y3++;
        gbc3.gridx=0; gbc3.gridy=y3;
        pFiltres.add(new JLabel("Statut:"), gbc3);
        gbc3.gridx=1; gbc3.fill=GridBagConstraints.HORIZONTAL; gbc3.weightx=1;
        cbFiltreStatut = new JComboBox<>(StatutLocation.values());
        cbFiltreStatut.insertItemAt(null, 0);
        cbFiltreStatut.setSelectedIndex(0);
        pFiltres.add(cbFiltreStatut, gbc3);

        gbc3.gridx=2; gbc3.gridy=y3;
        pFiltres.add(new JLabel("DateDebut >= "), gbc3);
        gbc3.gridx=3; gbc3.fill=GridBagConstraints.HORIZONTAL; gbc3.weightx=1;
        tfFiltreDateFrom = new JTextField(10);
        pFiltres.add(tfFiltreDateFrom, gbc3);

        y3++;
        gbc3.gridx=2; gbc3.gridy=y3;
        pFiltres.add(new JLabel("DateFin <= "), gbc3);
        gbc3.gridx=3; gbc3.fill=GridBagConstraints.HORIZONTAL; gbc3.weightx=1;
        tfFiltreDateTo = new JTextField(10);
        pFiltres.add(tfFiltreDateTo, gbc3);

        gbc3.gridx=0; gbc3.gridy=y3; gbc3.gridwidth=2;
        JPanel btns3 = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        JButton bSearch = new JButton("Rechercher");
        bSearch.addActionListener(e -> rechercher());
        JButton bReset = new JButton("Reset filtres");
        bReset.addActionListener(e -> { resetFiltres(); refreshAll(); });
        btns3.add(bSearch);
        btns3.add(bReset);
        pFiltres.add(btns3, gbc3);

        north.add(pCreate);
        north.add(pActions);
        north.add(pFiltres);

        model = new DefaultTableModel(
                new String[]{"ID","Client","Véhicule","Début","Fin","Retour","Statut","Montant","Pénalité","Total"}, 0
        ) { @Override public boolean isCellEditable(int r,int c){ return false; } };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillIdFromTable());

        main.add(north, BorderLayout.NORTH);
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        add(main);
    }

    private void refreshAll() {
        loadClientsCombos();
        reloadVehiculesForDates();
        loadLocations(ctrLocation.afficher());
    }

    private void loadClientsCombos() {
        cbClients.removeAllItems();
        cbFiltreClient.removeAllItems();
        cbFiltreClient.addItem(null);

        for (Client c : ctrClient.afficher()) {
            cbClients.addItem(c);
            cbFiltreClient.addItem(c);
        }

        cbFiltreVehicule.removeAllItems();
        cbFiltreVehicule.addItem(null);
        try {
            LocalDate d = LocalDate.parse(tfDateDebut.getText().trim());
            LocalDate f = LocalDate.parse(tfDateFin.getText().trim());
            for (Vehicule v : ctrVehicule.disponiblesPourPeriode(d, f)) cbFiltreVehicule.addItem(v);
        } catch (Exception ignored) {}
    }

    private void reloadVehiculesForDates() {
        cbVehicules.removeAllItems();
        try {
            LocalDate d = LocalDate.parse(tfDateDebut.getText().trim());
            LocalDate f = LocalDate.parse(tfDateFin.getText().trim());
            for (Vehicule v : ctrVehicule.disponiblesPourPeriode(d, f)) cbVehicules.addItem(v);
        } catch (Exception ignored) {}
    }

    private void loadLocations(java.util.List<Location> locations) {
        model.setRowCount(0);
        for (Location l : locations) {
            String vehInfo = l.getVehicule().getMatricule() + " - " + l.getVehicule().getMarque() + " " + l.getVehicule().getModele();
            model.addRow(new Object[]{
                    l.getId(),
                    l.getClient().getName(),
                    vehInfo,
                    l.getDateDebut(),
                    l.getDateFin(),
                    l.getDateRetour() == null ? "" : l.getDateRetour().toString(),
                    l.getStatut(),
                    String.format("%.2f", l.getMontantTotal()),
                    String.format("%.2f", l.getPenaliteRetard()),
                    String.format("%.2f", l.getTotalAPayer())
            });
        }
    }

    private void fillIdFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        tfLocationIdAction.setText(String.valueOf(model.getValueAt(row, 0)));
    }

    private void reserver() {
        try {
            Client c = (Client) cbClients.getSelectedItem();
            Vehicule v = (Vehicule) cbVehicules.getSelectedItem();
            if (c == null) throw new IllegalArgumentException("Aucun client sélectionné");
            if (v == null) throw new IllegalArgumentException("Aucun véhicule disponible sur cette période");

            LocalDate debut = LocalDate.parse(tfDateDebut.getText().trim());
            LocalDate fin = LocalDate.parse(tfDateFin.getText().trim());

            ctrLocation.reserver(c.getId(), v.getId(), debut, fin);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Réservation créée (RESERVEE)!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void louer() {
        try {
            Client c = (Client) cbClients.getSelectedItem();
            Vehicule v = (Vehicule) cbVehicules.getSelectedItem();
            if (c == null) throw new IllegalArgumentException("Aucun client sélectionné");
            if (v == null) throw new IllegalArgumentException("Aucun véhicule disponible sur cette période");

            LocalDate debut = LocalDate.parse(tfDateDebut.getText().trim());
            LocalDate fin = LocalDate.parse(tfDateFin.getText().trim());

            ctrLocation.louer(c.getId(), v.getId(), debut, fin);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Location créée (EN_COURS)!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmer() {
        try {
            Long idLoc = Long.parseLong(tfLocationIdAction.getText().trim());
            ctrLocation.confirmerReservation(idLoc);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Réservation confirmée (EN_COURS).");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void retourner() {
        try {
            Long idLoc = Long.parseLong(tfLocationIdAction.getText().trim());
            LocalDate dr = LocalDate.parse(tfDateRetour.getText().trim());
            double coef = Double.parseDouble(tfCoefRetard.getText().trim());

            ctrLocation.retourner(idLoc, dr, coef);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Retour enregistré. Pénalité calculée.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exporterPdf() {
        try {
            Long idLoc = Long.parseLong(tfLocationIdAction.getText().trim());
            Location l = ctrLocation.getByIdFetch(idLoc);
            if (l == null) throw new IllegalArgumentException("Location introuvable");

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Enregistrer la facture PDF");
            chooser.setSelectedFile(new File("facture_location_" + idLoc + ".pdf"));

            int r = chooser.showSaveDialog(this);
            if (r == JFileChooser.APPROVE_OPTION) {
                File out = chooser.getSelectedFile();
                factureService.exporterFacturePdf(l, out);
                JOptionPane.showMessageDialog(this, "PDF exporté: " + out.getAbsolutePath());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rechercher() {
        try {
            Client c = (Client) cbFiltreClient.getSelectedItem();
            Vehicule v = (Vehicule) cbFiltreVehicule.getSelectedItem();
            StatutLocation st = (StatutLocation) cbFiltreStatut.getSelectedItem();

            LocalDate df = tfFiltreDateFrom.getText().trim().isEmpty() ? null : LocalDate.parse(tfFiltreDateFrom.getText().trim());
            LocalDate dt = tfFiltreDateTo.getText().trim().isEmpty() ? null : LocalDate.parse(tfFiltreDateTo.getText().trim());

            var res = ctrLocation.rechercher(
                    c == null ? null : c.getId(),
                    v == null ? null : v.getId(),
                    st,
                    df,
                    dt
            );
            loadLocations(res);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetFiltres() {
        cbFiltreClient.setSelectedIndex(0);
        cbFiltreVehicule.setSelectedIndex(0);
        cbFiltreStatut.setSelectedIndex(0);
        tfFiltreDateFrom.setText("");
        tfFiltreDateTo.setText("");
    }
}
