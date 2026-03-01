package ma.fstm.ilisi.location.controller;

import ma.fstm.ilisi.location.model.Location;
import ma.fstm.ilisi.location.model.StatutLocation;
import ma.fstm.ilisi.location.service.LocationService;

import java.time.LocalDate;
import java.util.List;

public class CtrLocation {
    private final LocationService service = new LocationService();

    public void reserver(Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin){
        service.reserver(clientId, vehiculeId, debut, fin);
    }
    public void louer(Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin){
        service.louer(clientId, vehiculeId, debut, fin);
    }
    public void confirmerReservation(Long locationId){
        service.confirmerReservation(locationId);
    }
    public void retourner(Long locationId, LocalDate dateRetour, double coef){
        service.retourner(locationId, dateRetour, coef);
    }

    public List<Location> afficher(){ return service.afficher(); }

    public List<Location> rechercher(Long clientId, Long vehiculeId, StatutLocation statut,
                                     LocalDate dateFrom, LocalDate dateTo){
        return service.rechercher(clientId, vehiculeId, statut, dateFrom, dateTo);
    }

    public Location getByIdFetch(Long id){ return service.getByIdFetch(id); }
}
