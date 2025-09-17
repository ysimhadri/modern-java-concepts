package com.interview.modernjava.controllers;

import com.interview.modernjava.models.Event;
import com.interview.modernjava.services.ReactiveEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/reactive")
@RequiredArgsConstructor
public class ReactiveController {
    
    private final ReactiveEventService reactiveEventService;
    private final Sinks.Many<Event> eventSink = Sinks.many().multicast().onBackpressureBuffer();
    
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Event> streamEvents() {
        return reactiveEventService.generateEventStream()
            .delayElements(Duration.ofSeconds(1))
            .take(10);
    }
    
    @GetMapping(value = "/numbers", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Integer> streamNumbers() {
        return Flux.range(1, 100)
            .delayElements(Duration.ofMillis(100))
            .map(i -> i * 2)
            .filter(i -> i % 4 == 0)
            .take(20);
    }
    
    @GetMapping("/data/{id}")
    public Mono<DataResponse> getReactiveData(@PathVariable String id) {
        return reactiveEventService.fetchDataAsync(id)
            .map(data -> new DataResponse(id, data, LocalDateTime.now()))
            .defaultIfEmpty(new DataResponse(id, "No data found", LocalDateTime.now()))
            .timeout(Duration.ofSeconds(5));
    }
    
    @PostMapping("/process")
    public Mono<ProcessResult> processReactiveData(@RequestBody Mono<ProcessRequest> request) {
        return request
            .flatMap(req -> reactiveEventService.processData(req.data()))
            .map(result -> new ProcessResult(result, "SUCCESS"))
            .onErrorReturn(new ProcessResult("Error occurred", "FAILURE"));
    }
    
    @GetMapping(value = "/combine", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<CombinedData> combineStreams() {
        Flux<String> stream1 = Flux.interval(Duration.ofSeconds(1))
            .map(i -> "Stream1-" + i);
        
        Flux<String> stream2 = Flux.interval(Duration.ofMillis(1500))
            .map(i -> "Stream2-" + i);
        
        return Flux.zip(stream1, stream2, CombinedData::new)
            .take(10);
    }
    
    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> serverSentEvents() {
        return Flux.interval(Duration.ofSeconds(1))
            .map(sequence -> ServerSentEvent.<String>builder()
                .id(String.valueOf(sequence))
                .event("periodic-event")
                .data("SSE Event " + sequence + " at " + LocalDateTime.now())
                .build())
            .take(20);
    }
    
    @PostMapping("/publish")
    public Mono<String> publishEvent(@RequestBody EventRequest request) {
        Event.UserEvent event = new Event.UserEvent(
            UUID.randomUUID().toString(),
            LocalDateTime.now(),
            request.description(),
            request.userId(),
            request.action()
        );
        
        eventSink.tryEmitNext(event);
        return Mono.just("Event published: " + event.id());
    }
    
    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Event> subscribeToEvents() {
        return eventSink.asFlux()
            .doOnSubscribe(subscription -> 
                System.out.println("New subscription: " + Thread.currentThread().getName()))
            .doOnCancel(() -> 
                System.out.println("Subscription cancelled"));
    }
    
    @GetMapping("/parallel")
    public Flux<String> parallelProcessing() {
        return Flux.range(1, 10)
            .parallel(4)
            .runOn(reactor.core.scheduler.Schedulers.parallel())
            .map(i -> {
                System.out.println("Processing " + i + " on thread: " + Thread.currentThread().getName());
                return "Processed: " + i;
            })
            .sequential();
    }
    
    public record DataResponse(String id, String data, LocalDateTime timestamp) {}
    public record ProcessRequest(String data) {}
    public record ProcessResult(String result, String status) {}
    public record CombinedData(String data1, String data2) {}
    public record EventRequest(String userId, String action, String description) {}
}