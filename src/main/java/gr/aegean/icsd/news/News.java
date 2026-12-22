package gr.aegean.icsd.news;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "news")
public class News {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 5000)
    private String content;

    // Έτοιμη αντιστοίχιση της υπάρχουσας λίστας (list) τιμών απαρίθμησης (enumeration, enum), όχι σχέση δύο οντοτήτων (entities).
    // EAGER: οι λίγες κατηγορίες είναι διαθέσιμες και μετά το κλείσιμο του EntityManager.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "news_categories", joinColumns = @JoinColumn(name = "news_id"))
    @OrderColumn(name = "category_order")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private List<Category> categories = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NewsStatus status;

    // Το Hibernate χρειάζεται προσβάσιμο δομητή (constructor) χωρίς παραμέτρους (parameters).
    protected News() {
    }

    // Χρησιμοποιείται στο ίδιο πακέτο για αρχικά δεδομένα και δοκιμές σε διαφορετικές καταστάσεις.
    News(String title, String content, List<Category> categories, NewsStatus status) {
        this.title = checkTitle(title);
        this.content = checkContent(content);
        this.categories = checkCategories(categories);
        this.status = java.util.Objects.requireNonNull(status);
    }

    // Η εφαρμογή δημιουργεί κάθε νέα είδηση ως πρόχειρη. Το id αποδίδεται κατά την αποθήκευση.
    public static News createDraft(String title, String content, List<Category> categories) {
        return new News(title, content, categories, NewsStatus.DRAFT);
    }

    public void changeTitle(String title) {
        if (status != NewsStatus.DRAFT) {
            throw new NewsConflictException("Only DRAFT news can be renamed in this workshop.");
        }
        this.title = checkTitle(title);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public List<Category> getCategories() { return List.copyOf(categories); }
    public NewsStatus getStatus() { return status; }

    // Ελέγχουμε το μήκος της εισόδου πριν από το trim(), όπως στο REST API.
    private static String checkTitle(String title) {
        if (title == null || title.isBlank() || title.length() > 200) {
            throw new IllegalArgumentException("Title must contain 1 to 200 characters.");
        }
        return title.trim();
    }

    private static String checkContent(String content) {
        if (content == null || content.isBlank() || content.length() > 5000) {
            throw new IllegalArgumentException("Content must contain 1 to 5000 characters.");
        }
        return content.trim();
    }

    private static List<Category> checkCategories(List<Category> categories) {
        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException("Select at least one category.");
        }
        for (Category category : categories) {
            if (category == null) {
                throw new IllegalArgumentException("Category must not be null.");
            }
        }
        return new ArrayList<>(categories);
    }
}
