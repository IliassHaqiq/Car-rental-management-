package ma.fstm.ilisi.location.repository;

import ma.fstm.ilisi.location.config.HibernateUtil;
import ma.fstm.ilisi.location.model.Vehicule;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.List;

public class VehiculeRepository {

    public Vehicule findById(Long id) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.get(Vehicule.class, id);
        }
    }

    public Vehicule findByMatricule(String matricule) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Vehicule v where v.matricule = :m", Vehicule.class)
                    .setParameter("m", matricule)
                    .uniqueResult();
        }
    }

    public List<Vehicule> findAll() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Vehicule v order by v.id desc", Vehicule.class).getResultList();
        }
    }

    public List<Vehicule> findDisponiblesPourPeriode(LocalDate debut, LocalDate fin) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery(
                    "select v from Vehicule v " +
                    "where v.disponible = true " +
                    "and not exists (" +
                    "  select 1 from Location l " +
                    "  where l.vehicule = v " +
                    "    and l.statut in (ma.fstm.ilisi.location.model.StatutLocation.RESERVEE, ma.fstm.ilisi.location.model.StatutLocation.EN_COURS) " +
                    "    and l.dateDebut <= :fin " +
                    "    and l.dateFin >= :debut" +
                    ") " +
                    "order by v.id desc",
                    Vehicule.class
            )
            .setParameter("debut", debut)
            .setParameter("fin", fin)
            .getResultList();
        }
    }

    public void save(Vehicule v) { Tx.inTxVoid(s -> s.persist(v)); }
    public void update(Vehicule v) { Tx.inTxVoid(s -> s.merge(v)); }

    public void deleteById(Long id) {
        Tx.inTxVoid(s -> {
            Vehicule v = s.get(Vehicule.class, id);
            if (v != null) s.remove(v);
        });
    }
}
