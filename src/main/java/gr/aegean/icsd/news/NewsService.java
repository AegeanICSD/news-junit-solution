package gr.aegean.icsd.news;

import java.util.List;
import java.util.Locale;

public class NewsService {
    private final PersistenceManager database;
    private final NewsRepository repository = new NewsRepository();

    public NewsService(PersistenceManager database) {
        this.database = database;
    }

    // Καλείται στην εκκίνηση. Εισάγει τα παραδείγματα μόνο όταν η βάση είναι κενή.
    public boolean seedIfEmpty() {
        return database.inTransaction(em -> {
            if (repository.count(em) != 0) {
                return false;
            }
            for (News news : SampleData.createNews()) {
                repository.persist(em, news);
            }
            return true;
        });
    }

    public long count() {
        return database.inTransaction(em -> repository.count(em));
    }

    public News findById(Long id) {
        return database.inTransaction(em -> repository.findById(em, id));
    }

    // Για δημόσια ανάγνωση επιτρέπονται μόνο δημοσιευμένες ειδήσεις.
    public News getPublishedById(Long id) {
        News news = findById(id);
        if (news == null || news.getStatus() != NewsStatus.PUBLISHED) {
            throw new NewsNotFoundException("Published news not found: " + id);
        }
        return news;
    }

    // Βοηθητικό endpoint της τοπικής επίδειξης για έλεγχο δημιουργίας/ενημέρωσης.
    public News getDraftById(Long id) {
        News news = findById(id);
        if (news == null || news.getStatus() != NewsStatus.DRAFT) {
            throw new NewsNotFoundException("Draft not found: " + id);
        }
        return news;
    }

    public List<News> getPublishedNews() {
        return database.inTransaction(em -> repository.findPublished(em));
    }

    public List<News> searchPublishedByTitle(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);
        return database.inTransaction(em -> repository.searchPublishedByTitle(em, normalizedKeyword));
    }

    public News createDraft(String title, String content, List<Category> categories) {
        News news = News.createDraft(title, content, categories);
        return database.inTransaction(em -> {
            repository.persist(em, news);
            return news;
        });
    }

    public News updateDraftTitle(Long id, String title) {
        return database.inTransaction(em -> {
            News news = repository.findById(em, id);
            if (news == null) {
                throw new NewsNotFoundException("News not found: " + id);
            }
            news.changeTitle(title);
            // Η οντότητα (entity) είναι διαχειριζόμενη (managed). Το Hibernate ανιχνεύει την αλλαγή στο commit.
            return news;
        });
    }

    // Προαιρετική επίδειξη: η εξαίρεση (exception) ενεργοποιεί το rollback του helper.
    public boolean demonstrateRollback(Long id) {
        News before = findById(id);
        if (before == null || before.getStatus() != NewsStatus.DRAFT) {
            throw new IllegalArgumentException("Rollback demo needs an existing DRAFT news item.");
        }
        String originalTitle = before.getTitle();
        try {
            database.inTransaction(em -> {
                News news = repository.findById(em, id);
                news.changeTitle("This title must be rolled back");
                em.flush(); // Ακόμη και αφού σταλεί UPDATE, η δοσοληψία μπορεί να αναιρεθεί.
                throw new IllegalStateException("DEMO_ROLLBACK");
            });
            throw new IllegalStateException("Demo transaction unexpectedly committed.");
        } catch (IllegalStateException error) {
            if (!"DEMO_ROLLBACK".equals(error.getMessage())) {
                throw error;
            }
        }
        return originalTitle.equals(findById(id).getTitle());
    }
}
