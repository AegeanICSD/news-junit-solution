package gr.aegean.icsd.news;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

// Παρέχεται πλήρες. Μία factory ανά εκτέλεση (execution) και νέος EntityManager ανά πράξη.
public class PersistenceManager implements AutoCloseable {
    private final EntityManagerFactory factory;

    public PersistenceManager() {
        this(System.getProperty("news.db.url"));
    }

    public PersistenceManager(String databaseUrl) {
        Map<String, Object> overrides = new HashMap<>();
        // Το URL παρέχεται από τις ρυθμίσεις της εφαρμογής ή των ελέγχων.
        if (databaseUrl != null && !databaseUrl.isBlank()) {
            overrides.put("jakarta.persistence.jdbc.url", databaseUrl);
        }
        factory = Persistence.createEntityManagerFactory("newsPU", overrides);
    }

    // Η lambda operation περιγράφει την εργασία που θα εκτελεστεί στη δοσοληψία (transaction).
    public <T> T inTransaction(Function<EntityManager, T> operation) {
        // Δημιουργείται ο EntityManager για αυτή την εργασία.
        EntityManager em = factory.createEntityManager();
        // Παίρνουμε το αντικείμενο ελέγχου της δοσοληψίας.
        EntityTransaction transaction = em.getTransaction();
        try {
            // Ξεκινά η δοσοληψία.
            transaction.begin();
            // Εκτελείται η lambda με αυτόν τον EntityManager και αποθηκεύεται το αποτέλεσμά της.
            T result = operation.apply(em);
            // Οριστικοποιείται η δοσοληψία και οι αλλαγές της στη βάση.
            transaction.commit();
            // Επιστρέφεται το αποτέλεσμα, εφόσον το commit πέτυχε.
            return result;
        } catch (RuntimeException error) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw error;
        } finally {
            em.close();
        }
    }

    @Override
    public void close() {
        factory.close();
    }
}
