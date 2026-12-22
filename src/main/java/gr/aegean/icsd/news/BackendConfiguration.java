package gr.aegean.icsd.news;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Παρέχεται πλήρης. Συνδέει το Spring με τις υπάρχουσες κλάσεις.
@Configuration
public class BackendConfiguration {
    private static final Logger LOG = LoggerFactory.getLogger(BackendConfiguration.class);

    @Bean(destroyMethod = "close")
    public PersistenceManager database(@Value("${news.db.url}") String databaseUrl) {
        return new PersistenceManager(databaseUrl);
    }

    @Bean
    public NewsService newsService(PersistenceManager database) {
        return new NewsService(database);
    }

    @Bean
    public ApplicationRunner seedDatabase(NewsService service,
            @Value("${news.seed-enabled:true}") boolean seedEnabled) {
        return args -> {
            if (seedEnabled) {
                boolean inserted = service.seedIfEmpty();
                LOG.info("SEED={} TOTAL={}", inserted ? "INSERTED" : "SKIPPED", service.count());
            }
        };
    }
}
