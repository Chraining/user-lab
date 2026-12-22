package com.example.userlab;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

    private final UserMapper mapper;

    public UserService(UserMapper mapper) {
        this.mapper = mapper;
    }

    public List<User> listAll() {
        return mapper.findAll();
    }

    public User getOne(Long id) {
        User found = mapper.findById(id);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id);
        }
        return found;
    }

    public User create(User payload) {
        payload.setId(null);
        mapper.insert(payload);
        return payload;
    }

    public User update(Long id, User payload) {
        payload.setId(id);
        int affected = mapper.update(payload);
        if (affected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id);
        }
        return mapper.findById(id);
    }

    public void remove(Long id) {
        int affected = mapper.deleteById(id);
        if (affected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id);
        }
    }
}
