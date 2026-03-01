package ma.fstm.ilisi.location.controller;

import ma.fstm.ilisi.location.model.Client;
import ma.fstm.ilisi.location.service.ClientService;
import java.util.List;

public class CtrClient {
    private final ClientService service = new ClientService();
    public void ajouter(String name){ service.ajouter(name); }
    public void modifier(Long id, String name){ service.modifier(id, name); }
    public void supprimer(Long id){ service.supprimer(id); }
    public List<Client> afficher(){ return service.afficher(); }
}
