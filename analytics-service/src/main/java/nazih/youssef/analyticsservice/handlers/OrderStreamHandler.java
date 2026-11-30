package nazih.youssef.analyticsservice.handlers;

import nazih.youssef.commonapi.events.OrderEvent;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.function.Function;

@Component
public class OrderStreamHandler {

    // nombre et total des commandes sur une fenetre de 5 secondes
    @Bean
    public Function<KStream<String, OrderEvent>, KStream<String, Long>> kStream() {
        return (stream) -> {
            TimeWindowedKStream<String, Double> windowed = stream
                    .map((k, v) -> new KeyValue<>("orders", v.total()))
                    .groupByKey(Grouped.with(Serdes.String(), Serdes.Double()))
                    // la fenetre avance chaque seconde pour suivre les 5 dernieres secondes
                    .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)).advanceBy(Duration.ofSeconds(1)));

            windowed.aggregate(() -> 0.0, (k, v, total) -> total + v,
                    Materialized.<String, Double, WindowStore<Bytes, byte[]>>as("total-store")
                            .withKeySerde(Serdes.String())
                            .withValueSerde(Serdes.Double()));

            return windowed
                    .count(Materialized.as("count-store"))
                    .toStream()
                    .map((k, v) -> new KeyValue<>(k.key(), v));
        };
    }
}
