package ma.fstm.ilisi.location.controller;

import ma.fstm.ilisi.location.model.Vehicule;
import ma.fstm.ilisi.location.service.VehiculeService;

import java.time.LocalDate;
import java.util.List;

public class CtrVehicule {
    private final VehiculeService service = new VehiculeService();

    public void ajouter(String matricule, String marque, String modele, double prixJour){
        service.ajouter(matricule, marque, modele, prixJour);
    }
    public void modifier(Long id, String matricule, String marque, String modele, double prixJour, boolean dispo){
        service.modifier(id, matricule, marque, modele, prixJour, dispo);
    }
    public void supprimer(Long id){ service.supprimer(id); }
    public List<Vehicule> afficher(){ return service.afficher(); }
    public List<Vehicule> disponiblesPourPeriode(LocalDate debut, LocalDate fin){ return service.disponiblesPourPeriode(debut, fin); }
}
