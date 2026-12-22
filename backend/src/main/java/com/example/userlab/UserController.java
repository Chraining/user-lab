package com.example.userlab;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public List<User> list() {
        return service.listAll();
    }

    @GetMapping("/{id}")
    public User detail(@PathVariable("id") Long id) {
        return service.getOne(id);
    }

    @PostMapping
    public ResponseEntity<User> add(@Valid @RequestBody User body) {
        User saved = service.create(body);
        return ResponseEntity
                .created(URI.create("/api/users/" + saved.getId()))
                .body(saved);
    }

    @PutMapping("/{id}")
    public User modify(@PathVariable("id") Long id, @Valid @RequestBody User body) {
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> erase(@PathVariable("id") Long id) {
        service.remove(id);
        return ResponseEntity.noContent().build();
    }
}
