package com.interview.modernjava.services;

import com.interview.modernjava.controllers.UserController.UserRequest;
import com.interview.modernjava.models.Result;
import com.interview.modernjava.models.User;
import com.interview.modernjava.models.UserRole;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class UserService {
    
    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final Executor virtualThreadExecutor;
    
    public UserService(@Qualifier("virtualThreadExecutor") Executor virtualThreadExecutor) {
        this.virtualThreadExecutor = virtualThreadExecutor;
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        createUser("John", "Doe", "john.doe@example.com", UserRole.ADMIN);
        createUser("Jane", "Smith", "jane.smith@example.com", UserRole.USER);
        createUser("Bob", "Johnson", "bob.johnson@example.com", UserRole.MODERATOR);
    }
    
    private User createUser(String firstName, String lastName, String email, UserRole role) {
        Long id = idGenerator.getAndIncrement();
        User user = new User(
            id,
            firstName,
            lastName,
            email,
            role,
            getDefaultPermissions(role),
            LocalDateTime.now(),
            LocalDateTime.now()
        );
        users.put(id, user);
        return user;
    }
    
    private List<String> getDefaultPermissions(UserRole role) {
        return switch (role) {
            case ADMIN -> List.of("READ", "WRITE", "DELETE", "ADMIN");
            case MODERATOR -> List.of("READ", "WRITE", "MODERATE");
            case USER -> List.of("READ", "WRITE");
            case GUEST -> List.of("READ");
        };
    }
    
    @Async("virtualThreadExecutor")
    public CompletableFuture<List<User>> getAllUsersAsync() {
        return CompletableFuture.supplyAsync(() -> {
            simulateDelay();
            return new ArrayList<>(users.values());
        }, virtualThreadExecutor);
    }
    
    public Result<User> findUserById(Long id) {
        return Optional.ofNullable(users.get(id))
            .map(Result::<User>success)
            .orElse(Result.failure("User not found with id: " + id));
    }
    
    @Async("virtualThreadExecutor")
    public CompletableFuture<User> createUserAsync(UserRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            Long id = idGenerator.getAndIncrement();
            User user = new User(
                id,
                request.firstName(),
                request.lastName(),
                request.email(),
                request.role(),
                request.permissions() != null ? request.permissions() : getDefaultPermissions(request.role()),
                LocalDateTime.now(),
                null
            );
            users.put(id, user);
            return user;
        }, virtualThreadExecutor);
    }
    
    public Result<User> updateUser(Long id, UserRequest request) {
        return Optional.ofNullable(users.get(id))
            .map(existingUser -> {
                User updatedUser = new User(
                    id,
                    request.firstName(),
                    request.lastName(),
                    request.email(),
                    request.role(),
                    request.permissions() != null ? request.permissions() : existingUser.permissions(),
                    existingUser.createdAt(),
                    LocalDateTime.now()
                );
                users.put(id, updatedUser);
                return Result.<User>success(updatedUser);
            })
            .orElse(Result.failure("User not found with id: " + id));
    }
    
    @Async("virtualThreadExecutor")
    public CompletableFuture<Boolean> deleteUserAsync(Long id) {
        return CompletableFuture.supplyAsync(() -> users.remove(id) != null, virtualThreadExecutor);
    }
    
    @Async("virtualThreadExecutor")
    public CompletableFuture<List<User>> searchUsersAsync(String email, UserRole role, int page, int size) {
        return CompletableFuture.supplyAsync(() -> {
            var stream = users.values().stream();
            
            if (email != null && !email.isEmpty()) {
                stream = stream.filter(user -> user.email().contains(email));
            }
            
            if (role != null) {
                stream = stream.filter(user -> user.role() == role);
            }
            
            return stream
                .skip((long) page * size)
                .limit(size)
                .collect(Collectors.toList());
        }, virtualThreadExecutor);
    }
    
    public Result<User> updateUserPermissions(Long id, List<String> permissions) {
        return findUserById(id)
            .flatMap(user -> {
                User updatedUser = new User(
                    user.id(),
                    user.firstName(),
                    user.lastName(),
                    user.email(),
                    user.role(),
                    permissions,
                    user.createdAt(),
                    LocalDateTime.now()
                );
                users.put(id, updatedUser);
                return Result.success(updatedUser);
            });
    }
    
    public CompletableFuture<List<User>> getActiveUsersVirtualThread() {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("Running on Virtual Thread: " + Thread.currentThread());
            
            return users.values().parallelStream()
                .filter(User::isActive)
                .collect(Collectors.toList());
        }, virtualThreadExecutor);
    }
    
    private void simulateDelay() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}