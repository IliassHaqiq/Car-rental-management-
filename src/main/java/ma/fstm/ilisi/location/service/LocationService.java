package ma.fstm.ilisi.location.service;

import ma.fstm.ilisi.location.model.*;
import ma.fstm.ilisi.location.repository.ClientRepository;
import ma.fstm.ilisi.location.repository.LocationRepository;
import ma.fstm.ilisi.location.repository.Tx;
import ma.fstm.ilisi.location.repository.VehiculeRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class LocationService {

    private final ClientRepository clientRepo = new ClientRepository();
    private final VehiculeRepository vehiculeRepo = new VehiculeRepository();
    private final LocationRepository locationRepo = new LocationRepository();

    public void reserver(Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin) {
        validateDates(debut, fin);

        Client c = mustClient(clientId);
        Vehicule v = mustVehicule(vehiculeId);

        if (!v.isDisponible())
            throw new IllegalArgumentException("Véhicule indisponible (en cours de location)");

        if (locationRepo.existeChevauchement(vehiculeId, debut, fin))
            throw new IllegalArgumentException("Véhicule déjà réservé/loué sur cette période");

        long jours = ChronoUnit.DAYS.between(debut, fin) + 1;
        double montant = jours * v.getPrixJour();

        Location l = new Location();
        l.setClient(c);
        l.setVehicule(v);
        l.setDateDebut(debut);
        l.setDateFin(fin);
        l.setDateRetour(null);
        l.setStatut(StatutLocation.RESERVEE);
        l.setMontantTotal(montant);
        l.setPenaliteRetard(0);
        l.setTotalAPayer(montant);

        locationRepo.save(l);
    }

    public void louer(Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin) {
        validateDates(debut, fin);

        Client c = mustClient(clientId);
        Vehicule v = mustVehicule(vehiculeId);

        if (!v.isDisponible()) throw new IllegalArgumentException("Véhicule non disponible");
        if (locationRepo.existeChevauchement(vehiculeId, debut, fin))
            throw new IllegalArgumentException("Véhicule déjà réservé/loué sur cette période");

        long jours = ChronoUnit.DAYS.between(debut, fin) + 1;
        double montant = jours * v.getPrixJour();

        Tx.inTxVoid(s -> {
            Client mc = s.get(Client.class, c.getId());
            Vehicule mv = s.get(Vehicule.class, v.getId());

            Location l = new Location();
            l.setClient(mc);
            l.setVehicule(mv);
            l.setDateDebut(debut);
            l.setDateFin(fin);
            l.setDateRetour(null);
            l.setStatut(StatutLocation.EN_COURS);
            l.setMontantTotal(montant);
            l.setPenaliteRetard(0);
            l.setTotalAPayer(montant);

            s.persist(l);

            mv.setDisponible(false);
            s.merge(mv);
        });
    }

    public void confirmerReservation(Long locationId) {
        if (locationId == null) throw new IllegalArgumentException("ID location obligatoire");

        Tx.inTxVoid(s -> {
            Location l = s.get(Location.class, locationId);
            if (l == null) throw new IllegalArgumentException("Location introuvable");
            if (l.getStatut() != StatutLocation.RESERVEE)
                throw new IllegalArgumentException("Statut doit être RESERVEE");

            if (LocalDate.now().isBefore(l.getDateDebut()))
                throw new IllegalArgumentException("Confirmer seulement à partir de la date de début");

            Vehicule v = l.getVehicule();
            if (!v.isDisponible())
                throw new IllegalArgumentException("Véhicule déjà indisponible");

            l.setStatut(StatutLocation.EN_COURS);
            v.setDisponible(false);

            s.merge(v);
            s.merge(l);
        });
    }

    public void retourner(Long locationId, LocalDate dateRetour, double coefficient) {
        if (locationId == null) throw new IllegalArgumentException("ID location obligatoire");
        if (dateRetour == null) dateRetour = LocalDate.now();
        if (coefficient <= 0) throw new IllegalArgumentException("Coefficient doit être > 0");

        LocalDate finalDateRetour = dateRetour;
        Tx.inTxVoid(s -> {
            Location l = s.get(Location.class, locationId);
            if (l == null) throw new IllegalArgumentException("Location introuvable");
            if (l.getStatut() != StatutLocation.EN_COURS)
                throw new IllegalArgumentException("Location pas en cours (statut=" + l.getStatut() + ")");

            Vehicule v = l.getVehicule();

            long retard = Math.max(0, ChronoUnit.DAYS.between(l.getDateFin(), finalDateRetour));
            double penalite = retard * v.getPrixJour() * coefficient;

            l.setDateRetour(finalDateRetour);
            l.setCoefRetard(coefficient);
            l.setPenaliteRetard(penalite);
            l.setTotalAPayer(l.getMontantTotal() + penalite);
            l.setStatut(StatutLocation.RETOURNE);

            v.setDisponible(true);

            s.merge(v);
            s.merge(l);
        });
    }

    public List<Location> afficher() { return locationRepo.findAll(); }

    public List<Location> rechercher(Long clientId, Long vehiculeId, StatutLocation statut,
                                     LocalDate dateFrom, LocalDate dateTo) {
        return locationRepo.search(clientId, vehiculeId, statut, dateFrom, dateTo);
    }

    public Location getByIdFetch(Long id) { return locationRepo.findByIdFetch(id); }

    private void validateDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) throw new IllegalArgumentException("Dates obligatoires");
        if (fin.isBefore(debut)) throw new IllegalArgumentException("dateFin doit être >= dateDebut");
    }

    private Client mustClient(Long id) {
        if (id == null) throw new IllegalArgumentException("Client obligatoire");
        Client c = clientRepo.findById(id);
        if (c == null) throw new IllegalArgumentException("Client introuvable");
        return c;
    }

    private Vehicule mustVehicule(Long id) {
        if (id == null) throw new IllegalArgumentException("Véhicule obligatoire");
        Vehicule v = vehiculeRepo.findById(id);
        if (v == null) throw new IllegalArgumentException("Véhicule introuvable");
        return v;
    }
}
