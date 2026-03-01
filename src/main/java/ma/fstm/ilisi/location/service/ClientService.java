package ma.fstm.ilisi.location.service;

import ma.fstm.ilisi.location.model.Client;
import ma.fstm.ilisi.location.repository.ClientRepository;

import java.util.List;

public class ClientService {
    private final ClientRepository repo = new ClientRepository();

    public void ajouter(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Nom obligatoire");
        repo.save(new Client(name.trim()));
    }

    public void modifier(Long id, String name) {
        if (id == null) throw new IllegalArgumentException("ID obligatoire");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Nom obligatoire");
        Client c = repo.findById(id);
        if (c == null) throw new IllegalArgumentException("Client introuvable");
        c.setName(name.trim());
        repo.update(c);
    }

    public void supprimer(Long id) { repo.deleteById(id); }

    public List<Client> afficher() { return repo.findAll(); }
}
