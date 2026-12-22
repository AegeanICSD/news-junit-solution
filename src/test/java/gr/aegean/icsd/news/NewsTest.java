package gr.aegean.icsd.news;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class NewsTest {
    private List<Category> categories;
    private News draft;

    @BeforeEach
    void setUp() {
        categories = List.of(Category.TECHNOLOGY, Category.SCIENCE);
        draft = News.createDraft("Αρχικός τίτλος", "Κείμενο είδησης", categories);
    }

    @Test
    @DisplayName("Η νέα είδηση είναι πρόχειρη")
    void shouldCreateNewsAsDraft() {
        assertEquals(NewsStatus.DRAFT, draft.getStatus());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Η δημιουργία απαιτεί τίτλο με κείμενο")
    void shouldRejectMissingOrBlankTitle(String title) {
        assertThrows(IllegalArgumentException.class,
                () -> News.createDraft(title, "Κείμενο", categories));
    }

    @Test
    @DisplayName("Αφαιρούνται τα κενά στα άκρα και διατηρείται η σειρά των κατηγοριών")
    void shouldTrimTextAndKeepCategories() {
        News news = News.createDraft("  Νέα από τη Σάμο  ", "  Νέο εργαστήριο  ", categories);

        assertEquals("Νέα από τη Σάμο", news.getTitle());
        assertEquals("Νέο εργαστήριο", news.getContent());
        assertEquals(categories, news.getCategories());
    }

    @ParameterizedTest(name = "Αποδεκτό μήκος τίτλου {0}")
    @ValueSource(ints = {1, 199, 200})
    void shouldAcceptValidTitleLengths(int length) {
        String title = "α".repeat(length);
        News news = News.createDraft(title, "Κείμενο", categories);

        assertEquals(title, news.getTitle());
    }

    @Test
    @DisplayName("Απορρίπτεται τίτλος μήκους 201")
    void shouldRejectTooLongTitle() {
        String title = "α".repeat(201);
        assertThrows(IllegalArgumentException.class,
                () -> News.createDraft(title, "Κείμενο", categories));
    }

    @Test
    @DisplayName("Η δημιουργία απαιτεί τουλάχιστον μία κατηγορία")
    void shouldRejectEmptyCategories() {
        assertThrows(IllegalArgumentException.class,
                () -> News.createDraft("Τίτλος", "Κείμενο", List.of()));
    }

    @ParameterizedTest(name = "Αλλαγή τίτλου σε {1}")
    @CsvSource({
        "Νέα της ημέρας, Νέα της ημέρας",
        "'  Εκδηλώσεις στη Σάμο  ', Εκδηλώσεις στη Σάμο"
    })
    void shouldChangeOnlyDraftTitle(String input, String expected) {
        draft.changeTitle(input);

        assertEquals(expected, draft.getTitle());
        assertEquals("Κείμενο είδησης", draft.getContent());
        assertEquals(categories, draft.getCategories());
        assertEquals(NewsStatus.DRAFT, draft.getStatus());
    }

    @ParameterizedTest(name = "Δεν αλλάζει ο τίτλος σε κατάσταση {0}")
    @EnumSource(value = NewsStatus.class, names = {"UNDER_REVIEW", "REJECTED", "PUBLISHED"})
    void shouldPreventRenamingNonDraftNews(NewsStatus status) {
        News news = new News("Αρχικός τίτλος", "Κείμενο", categories, status);

        assertThrows(NewsConflictException.class, () -> news.changeTitle("Νέος τίτλος"));
        assertEquals("Αρχικός τίτλος", news.getTitle());
    }
}
