package com.interview.modernjava.services;

import com.interview.modernjava.models.Event;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class ReactiveEventService {
    
    private final Random random = new Random();
    private final String[] actions = {"LOGIN", "LOGOUT", "CREATE", "UPDATE", "DELETE", "VIEW"};
    private final String[] components = {"API", "DATABASE", "CACHE", "QUEUE", "SERVICE"};
    
    public Flux<Event> generateEventStream() {
        return Flux.interval(Duration.ofSeconds(1))
            .map(i -> generateRandomEvent())
            .onBackpressureBuffer(100)
            .share();
    }
    
    private Event generateRandomEvent() {
        int eventType = random.nextInt(3);
        String id = UUID.randomUUID().toString();
        LocalDateTime timestamp = LocalDateTime.now();
        
        return switch (eventType) {
            case 0 -> new Event.UserEvent(
                id,
                timestamp,
                "User action performed",
                "user-" + random.nextInt(100),
                actions[random.nextInt(actions.length)]
            );
            case 1 -> new Event.SystemEvent(
                id,
                timestamp,
                "System event occurred",
                components[random.nextInt(components.length)],
                Event.EventSeverity.values()[random.nextInt(Event.EventSeverity.values().length)]
            );
            default -> new Event.SecurityEvent(
                id,
                timestamp,
                "Security event detected",
                generateRandomIp(),
                Event.SecurityEventType.values()[random.nextInt(Event.SecurityEventType.values().length)],
                random.nextBoolean()
            );
        };
    }
    
    private String generateRandomIp() {
        return String.format("%d.%d.%d.%d",
            random.nextInt(256),
            random.nextInt(256),
            random.nextInt(256),
            random.nextInt(256)
        );
    }
    
    public Mono<String> fetchDataAsync(String id) {
        return Mono.fromCallable(() -> {
                Thread.sleep(random.nextInt(1000));
                return "Data for ID: " + id + " (fetched on " + Thread.currentThread().getName() + ")";
            })
            .subscribeOn(Schedulers.boundedElastic())
            .onErrorReturn("Error fetching data for ID: " + id);
    }
    
    public Mono<String> processData(String data) {
        return Mono.just(data)
            .map(String::toUpperCase)
            .delayElement(Duration.ofMillis(500))
            .flatMap(this::validateData)
            .map(validData -> "Processed: " + validData)
            .subscribeOn(Schedulers.parallel());
    }
    
    private Mono<String> validateData(String data) {
        return Mono.fromCallable(() -> {
            if (data.length() < 3) {
                throw new IllegalArgumentException("Data too short");
            }
            return data;
        });
    }
    
    public Flux<String> processInBatches(Flux<String> input) {
        return input
            .buffer(5)
            .delayElements(Duration.ofSeconds(1))
            .flatMap(batch -> Flux.fromIterable(batch)
                .parallel()
                .runOn(Schedulers.parallel())
                .map(item -> "Batch processed: " + item)
                .sequential()
            );
    }
    
    public Mono<String> combineMultipleSources(String id) {
        Mono<String> source1 = fetchFromSource1(id);
        Mono<String> source2 = fetchFromSource2(id);
        Mono<String> source3 = fetchFromSource3(id);
        
        return Mono.zip(source1, source2, source3)
            .map(tuple -> String.format("Combined: %s | %s | %s", 
                tuple.getT1(), tuple.getT2(), tuple.getT3()))
            .timeout(Duration.ofSeconds(3))
            .retry(2);
    }
    
    private Mono<String> fetchFromSource1(String id) {
        return Mono.delay(Duration.ofMillis(300))
            .map(i -> "Source1-" + id);
    }
    
    private Mono<String> fetchFromSource2(String id) {
        return Mono.delay(Duration.ofMillis(500))
            .map(i -> "Source2-" + id);
    }
    
    private Mono<String> fetchFromSource3(String id) {
        return Mono.delay(Duration.ofMillis(700))
            .map(i -> "Source3-" + id);
    }
    
    public Flux<Integer> generateBackpressureExample() {
        return Flux.range(1, 1000)
            .onBackpressureBuffer(10, 
                i -> System.out.println("Dropped: " + i))
            .delayElements(Duration.ofMillis(10));
    }
    
    public Mono<String> asyncWithCompletableFuture(String input) {
        return Mono.fromFuture(() -> 
            CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Async result: " + input;
            })
        );
    }
}