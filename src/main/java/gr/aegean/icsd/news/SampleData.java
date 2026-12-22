package gr.aegean.icsd.news;

import java.util.List;

// Τα ίδια έξι παραδείγματα του Maven. Τα IDs παράγονται πλέον αυτόματα.
public class SampleData {
    public static List<News> createNews() {
        return List.of(
            new News("New technology lab in Samos",
                "A new laboratory supports student projects.",
                List.of(Category.TECHNOLOGY, Category.SCIENCE), NewsStatus.PUBLISHED),
            new News("Technology proposal for Samos schools",
                "A draft proposal awaiting completion.",
                List.of(Category.TECHNOLOGY), NewsStatus.DRAFT),
            new News("Cultural events in Samos",
                "Local cultural events for the coming weekend.",
                List.of(Category.CULTURE), NewsStatus.PUBLISHED),
            new News("Environmental research in the Aegean",
                "A research report awaiting editorial review.",
                List.of(Category.SCIENCE, Category.ENVIRONMENT), NewsStatus.UNDER_REVIEW),
            new News("Technology conference in Athens",
                "A conference on software and digital services.",
                List.of(Category.TECHNOLOGY, Category.SCIENCE), NewsStatus.PUBLISHED),
            new News("Technology workshop in Samos",
                "Students build a news project with Maven.",
                List.of(Category.TECHNOLOGY), NewsStatus.PUBLISHED)
        );
    }
}
