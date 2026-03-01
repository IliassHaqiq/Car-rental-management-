package ma.fstm.ilisi.location.service;

import ma.fstm.ilisi.location.model.Vehicule;
import ma.fstm.ilisi.location.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;

public class VehiculeService {
    private final VehiculeRepository repo = new VehiculeRepository();

    public void ajouter(String matricule, String marque, String modele, double prixJour) {
        if (matricule == null || matricule.trim().isEmpty()) throw new IllegalArgumentException("Matricule obligatoire");
        if (marque == null || marque.trim().isEmpty()) throw new IllegalArgumentException("Marque obligatoire");
        if (modele == null || modele.trim().isEmpty()) throw new IllegalArgumentException("Modèle obligatoire");
        if (prixJour <= 0) throw new IllegalArgumentException("Prix/jour doit être > 0");
        if (repo.findByMatricule(matricule.trim()) != null) throw new IllegalArgumentException("Matricule déjà existant");

        Vehicule v = new Vehicule();
        v.setMatricule(matricule.trim());
        v.setMarque(marque.trim());
        v.setModele(modele.trim());
        v.setPrixJour(prixJour);
        v.setDisponible(true);
        repo.save(v);
    }

    public void modifier(Long id, String matricule, String marque, String modele, double prixJour, boolean dispo) {
        Vehicule v = repo.findById(id);
        if (v == null) throw new IllegalArgumentException("Véhicule introuvable");

        Vehicule same = repo.findByMatricule(matricule.trim());
        if (same != null && !same.getId().equals(id)) throw new IllegalArgumentException("Matricule déjà existant");

        v.setMatricule(matricule.trim());
        v.setMarque(marque.trim());
        v.setModele(modele.trim());
        v.setPrixJour(prixJour);
        v.setDisponible(dispo);
        repo.update(v);
    }

    public void supprimer(Long id) { repo.deleteById(id); }

    public List<Vehicule> afficher() { return repo.findAll(); }

    public List<Vehicule> disponiblesPourPeriode(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) throw new IllegalArgumentException("Dates obligatoires");
        if (fin.isBefore(debut)) throw new IllegalArgumentException("dateFin doit être >= dateDebut");
        return repo.findDisponiblesPourPeriode(debut, fin);
    }
}
