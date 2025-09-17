package com.interview.modernjava.functional;

import com.interview.modernjava.models.User;
import com.interview.modernjava.models.UserRole;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FunctionalService {
    
    private final Function<String, String> sanitize = String::trim;
    private final Function<String, String> toLowerCase = String::toLowerCase;
    private final Function<String, String> removeSpecialChars = s -> s.replaceAll("[^a-zA-Z0-9]", "");
    
    private final Function<String, String> processString = 
        sanitize.andThen(toLowerCase).andThen(removeSpecialChars);
    
    public String demonstrateComposition(String input) {
        return processString.apply(input);
    }
    
    public List<User> demonstrateStreamPipeline(List<User> users) {
        return users.stream()
            .filter(user -> user.role() != UserRole.GUEST)
            .filter(User::isActive)
            .sorted(Comparator.comparing(User::lastName)
                .thenComparing(User::firstName))
            .map(user -> new User(
                user.id(),
                user.firstName().toUpperCase(),
                user.lastName().toUpperCase(),
                user.email(),
                user.role(),
                user.permissions(),
                user.createdAt(),
                user.lastLoginAt()
            ))
            .collect(Collectors.toList());
    }
    
    public Map<UserRole, List<String>> demonstrateGrouping(List<User> users) {
        return users.stream()
            .collect(Collectors.groupingBy(
                User::role,
                Collectors.mapping(User::email, Collectors.toList())
            ));
    }
    
    public Optional<User> demonstrateOptionalChaining(List<User> users, Long id) {
        return users.stream()
            .filter(user -> user.id().equals(id))
            .findFirst()
            .filter(User::isActive)
            .map(user -> new User(
                user.id(),
                user.firstName(),
                user.lastName(),
                user.email(),
                user.role(),
                user.permissions(),
                user.createdAt(),
                LocalDateTime.now()
            ));
    }
    
    public CompletableFuture<String> demonstrateAsyncComposition(String input) {
        CompletableFuture<String> future1 = CompletableFuture
            .supplyAsync(() -> "Processing: " + input);
        
        CompletableFuture<Integer> future2 = CompletableFuture
            .supplyAsync(() -> input.length());
        
        return future1.thenCombine(future2, (str, len) -> str + " (length: " + len + ")");
    }
    
    public <T> List<T> demonstrateCustomCollector(Stream<T> stream, int limit) {
        return stream.collect(
            Collector.of(
                ArrayList::new,
                (list, item) -> {
                    if (list.size() < limit) {
                        list.add(item);
                    }
                },
                (list1, list2) -> {
                    list1.addAll(list2);
                    return list1;
                },
                Collector.Characteristics.IDENTITY_FINISH
            )
        );
    }
    
    public Function<Integer, Integer> demonstrateCurrying(int multiplier) {
        return FunctionalPatterns.Curry.curry((Integer a, Integer b) -> a * b).apply(multiplier);
    }
    
    public int demonstrateMemoization(int n) {
        return FunctionalPatterns.Memoization.fibonacci(n);
    }
    
    public <T> T demonstrateMonad(T value, Function<T, T> operation1, Function<T, T> operation2) {
        return FunctionalPatterns.Monad.of(value)
            .map(operation1)
            .map(operation2)
            .get();
    }
    
    public List<Integer> demonstrateLazyEvaluation(int limit) {
        Supplier<Stream<Integer>> lazyStream = () -> Stream
            .iterate(2, n -> n + 1)
            .filter(this::isPrime);
        
        return lazyStream.get()
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    private boolean isPrime(int n) {
        if (n <= 1) return false;
        return Stream.iterate(2, i -> i * i <= n, i -> i + 1)
            .noneMatch(i -> n % i == 0);
    }
    
    public <T> Predicate<T> demonstratePredicateComposition(
            Predicate<T> p1, Predicate<T> p2, Predicate<T> p3) {
        return p1.and(p2).or(p3.negate());
    }
    
    public int demonstrateTailRecursion(int n, int accumulator) {
        return FunctionalPatterns.TailRecursion.execute(factorial(n, accumulator));
    }
    
    private FunctionalPatterns.TailRecursion.TailCall<Integer> factorial(int n, int accumulator) {
        if (n == 0) {
            return FunctionalPatterns.TailRecursion.TailCall.done(accumulator);
        }
        return () -> factorial(n - 1, n * accumulator);
    }
    
    public <T> List<T> demonstrateUnfold(T seed, Function<T, Optional<T>> generator, int limit) {
        return FunctionalPatterns.StreamOperations.unfold(seed, generator)
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    public Map<String, Long> demonstrateParallelStream(List<String> words) {
        return words.parallelStream()
            .filter(word -> word.length() > 3)
            .map(String::toLowerCase)
            .collect(Collectors.groupingByConcurrent(
                Function.identity(),
                Collectors.counting()
            ));
    }
    
    public <T, R> List<R> demonstrateFlatMap(List<List<T>> nested, Function<T, Stream<R>> mapper) {
        return nested.stream()
            .flatMap(List::stream)
            .flatMap(mapper)
            .distinct()
            .collect(Collectors.toList());
    }
}