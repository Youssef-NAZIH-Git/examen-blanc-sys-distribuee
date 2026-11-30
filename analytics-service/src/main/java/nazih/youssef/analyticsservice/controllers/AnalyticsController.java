package nazih.youssef.analyticsservice.controllers;

import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.springframework.cloud.stream.binder.kafka.streams.InteractiveQueryService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
public class AnalyticsController {
    private final InteractiveQueryService interactiveQueryService;

    public AnalyticsController(InteractiveQueryService interactiveQueryService) {
        this.interactiveQueryService = interactiveQueryService;
    }

    @GetMapping(path = "/analytics", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Map<String, Double>> analytics() {
        return Flux.interval(Duration.ofSeconds(1))
                .map(sequence -> {
                    Map<String, Double> stats = new HashMap<>();
                    stats.put("count", lastValue("count-store"));
                    stats.put("total", lastValue("total-store"));
                    return stats;
                });
    }

    // valeur de la fenetre des 5 dernieres secondes, 0 si aucune commande
    private double lastValue(String storeName) {
        double value = 0;
        try {
            ReadOnlyWindowStore<String, Number> windowStore =
                    interactiveQueryService.getQueryableStore(storeName, QueryableStoreTypes.windowStore());
            Instant now = Instant.now();
            // la derniere fenetre de 5 secondes terminee
            Instant from = now.minusMillis(6000);
            Instant to = now.minusMillis(5000);
            try (KeyValueIterator<Windowed<String>, Number> fetchAll = windowStore.fetchAll(from, to)) {
                while (fetchAll.hasNext()) {
                    KeyValue<Windowed<String>, Number> next = fetchAll.next();
                    value = next.value.doubleValue();
                }
            }
        } catch (RuntimeException e) {
            // le store n'est pas encore pret au demarrage
            return 0;
        }
        return value;
    }
}
