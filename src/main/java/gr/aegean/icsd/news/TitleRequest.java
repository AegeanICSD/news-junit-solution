package gr.aegean.icsd.news;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Παρέχεται πλήρες. JSON σώμα για την αλλαγή μόνο του τίτλου μιας πρόχειρης.
public record TitleRequest(
        @NotBlank(message = "Title must not be blank.")
        @Size(max = 200, message = "Title must contain at most 200 characters.")
        String title) {
}
