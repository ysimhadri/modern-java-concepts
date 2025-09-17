package com.interview.modernjava.models;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public sealed interface Result<T> permits Result.Success, Result.Failure {
    
    record Success<T>(T value) implements Result<T> {}
    
    record Failure<T>(String error, Optional<Exception> exception) implements Result<T> {
        public Failure(String error) {
            this(error, Optional.empty());
        }
        
        public Failure(Exception exception) {
            this(exception.getMessage(), Optional.of(exception));
        }
    }
    
    static <T> Result<T> success(T value) {
        return new Success<>(value);
    }
    
    static <T> Result<T> failure(String error) {
        return new Failure<>(error);
    }
    
    static <T> Result<T> failure(Exception exception) {
        return new Failure<>(exception);
    }
    
    default boolean isSuccess() {
        return this instanceof Success;
    }
    
    default boolean isFailure() {
        return this instanceof Failure;
    }
    
    default <U> Result<U> map(Function<T, U> mapper) {
        return switch (this) {
            case Success<T> success -> Result.success(mapper.apply(success.value()));
            case Failure<T> failure -> Result.failure(failure.error());
        };
    }
    
    default <U> Result<U> flatMap(Function<T, Result<U>> mapper) {
        return switch (this) {
            case Success<T> success -> mapper.apply(success.value());
            case Failure<T> failure -> Result.failure(failure.error());
        };
    }
    
    default T getOrElse(T defaultValue) {
        return switch (this) {
            case Success<T> success -> success.value();
            case Failure<T> _ -> defaultValue;
        };
    }
    
    default void handle(Consumer<T> onSuccess, Consumer<String> onFailure) {
        switch (this) {
            case Success<T> success -> onSuccess.accept(success.value());
            case Failure<T> failure -> onFailure.accept(failure.error());
        }
    }
}