package com.interview.modernjava.functional;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FunctionalPatterns {
    
    @FunctionalInterface
    public interface TriFunction<T, U, V, R> {
        R apply(T t, U u, V v);
    }
    
    public static class Monad<T> {
        private final T value;
        
        private Monad(T value) {
            this.value = value;
        }
        
        public static <T> Monad<T> of(T value) {
            return new Monad<>(Objects.requireNonNull(value));
        }
        
        public <R> Monad<R> map(Function<T, R> mapper) {
            return Monad.of(mapper.apply(value));
        }
        
        public <R> Monad<R> flatMap(Function<T, Monad<R>> mapper) {
            return mapper.apply(value);
        }
        
        public T get() {
            return value;
        }
    }
    
    public static class Curry {
        public static Function<Integer, Function<Integer, Integer>> add = 
            x -> y -> x + y;
        
        public static Function<Integer, Function<Integer, Function<Integer, Integer>>> addThree = 
            x -> y -> z -> x + y + z;
        
        public static <T, U, R> Function<T, Function<U, R>> curry(BiFunction<T, U, R> biFunction) {
            return t -> u -> biFunction.apply(t, u);
        }
        
        public static <T, U, V, R> Function<T, Function<U, Function<V, R>>> curry(TriFunction<T, U, V, R> triFunction) {
            return t -> u -> v -> triFunction.apply(t, u, v);
        }
    }
    
    public static class Memoization {
        private static final Map<Integer, Integer> fibCache = new HashMap<>();
        
        public static <T, R> Function<T, R> memoize(Function<T, R> function) {
            Map<T, R> cache = new HashMap<>();
            return input -> cache.computeIfAbsent(input, function);
        }
        
        public static int fibonacci(int n) {
            if (n <= 1) return n;
            return fibCache.computeIfAbsent(n, k -> fibonacci(k - 1) + fibonacci(k - 2));
        }
    }
    
    public static class Composition {
        public static <T, R, U> Function<T, U> compose(Function<T, R> f1, Function<R, U> f2) {
            return f1.andThen(f2);
        }
        
        public static <T> Function<T, T> composeAll(List<Function<T, T>> functions) {
            return functions.stream()
                .reduce(Function.identity(), Function::andThen);
        }
    }
    
    public static class HigherOrderFunctions {
        public static <T> Predicate<T> not(Predicate<T> predicate) {
            return predicate.negate();
        }
        
        public static <T> Predicate<T> and(Predicate<T> p1, Predicate<T> p2) {
            return p1.and(p2);
        }
        
        public static <T> Predicate<T> or(Predicate<T> p1, Predicate<T> p2) {
            return p1.or(p2);
        }
        
        public static <T, R> Function<T, R> partial(BiFunction<T, T, R> biFunction, T firstArg) {
            return secondArg -> biFunction.apply(firstArg, secondArg);
        }
        
        public static <T> Supplier<T> lazy(Supplier<T> supplier) {
            return new Supplier<T>() {
                private T value;
                private boolean computed = false;
                
                @Override
                public T get() {
                    if (!computed) {
                        value = supplier.get();
                        computed = true;
                    }
                    return value;
                }
            };
        }
    }
    
    public static class StreamOperations {
        public static <T> Stream<T> unfold(T seed, Function<T, Optional<T>> generator) {
            return Stream.iterate(seed, t -> generator.apply(t).orElse(null))
                .takeWhile(Objects::nonNull);
        }
        
        public static <T> List<List<T>> partition(List<T> list, int size) {
            return Stream.iterate(0, i -> i < list.size(), i -> i + size)
                .map(i -> list.subList(i, Math.min(i + size, list.size())))
                .collect(Collectors.toList());
        }
        
        public static <T, K> Map<K, List<T>> groupByWithLimit(
                List<T> list, 
                Function<T, K> keyExtractor, 
                int limit) {
            return list.stream()
                .collect(Collectors.groupingBy(
                    keyExtractor,
                    Collectors.collectingAndThen(
                        Collectors.toList(),
                        l -> l.stream().limit(limit).collect(Collectors.toList())
                    )
                ));
        }
    }
    
    public static class Lens<T, R> {
        private final Function<T, R> getter;
        private final BiFunction<T, R, T> setter;
        
        public Lens(Function<T, R> getter, BiFunction<T, R, T> setter) {
            this.getter = getter;
            this.setter = setter;
        }
        
        public R get(T target) {
            return getter.apply(target);
        }
        
        public T set(T target, R value) {
            return setter.apply(target, value);
        }
        
        public T modify(T target, Function<R, R> modifier) {
            return set(target, modifier.apply(get(target)));
        }
        
        public <S> Lens<T, S> andThen(Lens<R, S> other) {
            return new Lens<>(
                t -> other.get(this.get(t)),
                (t, s) -> this.set(t, other.set(this.get(t), s))
            );
        }
    }
    
    public static class TailRecursion<T> {
        public static <T> T execute(TailCall<T> tailCall) {
            while (tailCall.isNotComplete()) {
                tailCall = tailCall.nextCall();
            }
            return tailCall.result();
        }
        
        @FunctionalInterface
        public interface TailCall<T> {
            TailCall<T> nextCall();
            
            default boolean isNotComplete() {
                return true;
            }
            
            default T result() {
                throw new UnsupportedOperationException("Not completed yet");
            }
            
            static <T> TailCall<T> done(T result) {
                return new TailCall<T>() {
                    @Override
                    public TailCall<T> nextCall() {
                        throw new UnsupportedOperationException("Completed");
                    }
                    
                    @Override
                    public boolean isNotComplete() {
                        return false;
                    }
                    
                    @Override
                    public T result() {
                        return result;
                    }
                };
            }
        }
    }
    
    public static class Combinators {
        public static <T> Function<T, T> identity() {
            return t -> t;
        }
        
        public static <T> Function<T, T> constant(T value) {
            return ignored -> value;
        }
        
        public static <T, R> Function<Function<T, R>, R> flip(T arg) {
            return f -> f.apply(arg);
        }
        
        public static <T, U, R> BiFunction<U, T, R> flip(BiFunction<T, U, R> biFunction) {
            return (u, t) -> biFunction.apply(t, u);
        }
    }
}