package ma.fstm.ilisi.location.repository;

import ma.fstm.ilisi.location.config.HibernateUtil;
import ma.fstm.ilisi.location.model.Client;
import org.hibernate.Session;

import java.util.List;

public class ClientRepository {

    public Client findById(Long id) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.get(Client.class, id);
        }
    }

    public List<Client> findAll() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Client c order by c.id desc", Client.class).getResultList();
        }
    }

    public void save(Client c) { Tx.inTxVoid(s -> s.persist(c)); }

    public void update(Client c) { Tx.inTxVoid(s -> s.merge(c)); }

    public void deleteById(Long id) {
        Tx.inTxVoid(s -> {
            Client c = s.get(Client.class, id);
            if (c != null) s.remove(c);
        });
    }
}
