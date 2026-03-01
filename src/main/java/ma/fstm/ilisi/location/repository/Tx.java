package ma.fstm.ilisi.location.repository;

import ma.fstm.ilisi.location.config.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.function.Function;

public class Tx {
    public static <T> T inTx(Function<Session, T> work) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                T result = work.apply(session);
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                tx.rollback();
                throw e;
            }
        }
    }

    public static void inTxVoid(java.util.function.Consumer<Session> work) {
        inTx(s -> { work.accept(s); return null; });
    }
}
