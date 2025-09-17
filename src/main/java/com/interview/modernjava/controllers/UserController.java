package com.interview.modernjava.controllers;

import com.interview.modernjava.models.Result;
import com.interview.modernjava.models.User;
import com.interview.modernjava.models.UserRole;
import com.interview.modernjava.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping
    public CompletableFuture<List<User>> getAllUsers() {
        return userService.getAllUsersAsync();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Result<User> result = userService.findUserById(id);
        
        return switch (result) {
            case Result.Success<User> success -> ResponseEntity.ok(success.value());
            case Result.Failure<User> failure -> ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(failure.error());
        };
    }
    
    @PostMapping
    public CompletableFuture<ResponseEntity<User>> createUser(@Valid @RequestBody UserRequest request) {
        return userService.createUserAsync(request)
            .thenApply(user -> ResponseEntity.status(HttpStatus.CREATED).body(user));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        var result = userService.updateUser(id, request);
        
        result.handle(
            user -> System.out.println("User updated: " + user.email()),
            error -> System.err.println("Update failed: " + error)
        );
        
        return result.isSuccess() 
            ? ResponseEntity.ok(((Result.Success<User>) result).value())
            : ResponseEntity.badRequest().body(((Result.Failure<User>) result).error());
    }
    
    @DeleteMapping("/{id}")
    public CompletableFuture<ResponseEntity<Void>> deleteUser(@PathVariable Long id) {
        return userService.deleteUserAsync(id)
            .thenApply(deleted -> deleted 
                ? ResponseEntity.noContent().<Void>build()
                : ResponseEntity.notFound().<Void>build());
    }
    
    @GetMapping("/search")
    public CompletableFuture<List<User>> searchUsers(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) UserRole role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        return userService.searchUsersAsync(email, role, page, size);
    }
    
    @PostMapping("/{id}/permissions")
    public ResponseEntity<User> updatePermissions(
            @PathVariable Long id,
            @RequestBody List<String> permissions) {
        
        return userService.updateUserPermissions(id, permissions)
            .map(ResponseEntity::ok)
            .getOrElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/active")
    public CompletableFuture<List<User>> getActiveUsers() {
        return userService.getActiveUsersVirtualThread();
    }
    
    public record UserRequest(
        String firstName,
        String lastName,
        String email,
        UserRole role,
        List<String> permissions
    ) {}
}