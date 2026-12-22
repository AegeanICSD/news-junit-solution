package gr.aegean.icsd.news;

import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Παρέχεται πλήρες. Δεδομένα για τη δημιουργία μιας νέας πρόχειρης είδησης.
public record CreateDraftRequest(
        @NotBlank(message = "Title must not be blank.")
        @Size(max = 200, message = "Title must contain at most 200 characters.")
        String title,
        @NotBlank(message = "Content must not be blank.")
        @Size(max = 5000, message = "Content must contain at most 5000 characters.")
        String content,
        @NotEmpty(message = "Select at least one category.")
        List<@NotNull(message = "Category must not be null.") Category> categories) {
}
