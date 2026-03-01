package ma.fstm.ilisi.location.repository;

import ma.fstm.ilisi.location.config.HibernateUtil;
import ma.fstm.ilisi.location.model.Location;
import ma.fstm.ilisi.location.model.StatutLocation;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.List;

public class LocationRepository {

    public Location findByIdFetch(Long id) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery(
                    "select l from Location l join fetch l.client join fetch l.vehicule where l.id = :id",
                    Location.class
            ).setParameter("id", id).uniqueResult();
        }
    }

    public List<Location> findAll() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery(
                    "select l from Location l join fetch l.client join fetch l.vehicule order by l.id desc",
                    Location.class
            ).getResultList();
        }
    }

    public List<Location> search(Long clientId, Long vehiculeId, StatutLocation statut,
                                LocalDate dateFrom, LocalDate dateTo) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            StringBuilder jpql = new StringBuilder("select l from Location l join fetch l.client join fetch l.vehicule where 1=1");
            if (clientId != null) jpql.append(" and l.client.id = :cid");
            if (vehiculeId != null) jpql.append(" and l.vehicule.id = :vid");
            if (statut != null) jpql.append(" and l.statut = :st");
            if (dateFrom != null) jpql.append(" and l.dateDebut >= :df");
            if (dateTo != null) jpql.append(" and l.dateFin <= :dt");
            jpql.append(" order by l.id desc");

            var q = s.createQuery(jpql.toString(), Location.class);
            if (clientId != null) q.setParameter("cid", clientId);
            if (vehiculeId != null) q.setParameter("vid", vehiculeId);
            if (statut != null) q.setParameter("st", statut);
            if (dateFrom != null) q.setParameter("df", dateFrom);
            if (dateTo != null) q.setParameter("dt", dateTo);
            return q.getResultList();
        }
    }

    public boolean existeChevauchement(Long vehiculeId, LocalDate debut, LocalDate fin) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Long count = s.createQuery(
                    "select count(l) from Location l " +
                            "where l.vehicule.id = :vid " +
                            "and l.statut in (:s1, :s2) " +
                            "and l.dateDebut <= :fin " +
                            "and l.dateFin >= :debut",
                    Long.class
            )
            .setParameter("vid", vehiculeId)
            .setParameter("s1", StatutLocation.RESERVEE)
            .setParameter("s2", StatutLocation.EN_COURS)
            .setParameter("debut", debut)
            .setParameter("fin", fin)
            .getSingleResult();

            return count != null && count > 0;
        }
    }

    public void save(Location l) { Tx.inTxVoid(s -> s.persist(l)); }
}
