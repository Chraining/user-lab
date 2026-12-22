package com.example.userlab;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper mapper;

    @InjectMocks
    private UserService service;

    @Test
    void listAllReturnsMapperRows() {
        when(mapper.findAll()).thenReturn(List.of(new User(1L, "Alice", "alice@example.com")));
        List<User> rows = service.listAll();
        assertEquals(1, rows.size());
        assertEquals("Alice", rows.get(0).getName());
    }

    @Test
    void getOneThrows404WhenMissing() {
        when(mapper.findById(99L)).thenReturn(null);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.getOne(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void createClearsIncomingIdBeforeInsert() {
        User incoming = new User(777L, "Bob", "bob@example.com");
        doAnswer(inv -> {
            User arg = inv.getArgument(0);
            assertNull(arg.getId());
            arg.setId(10L);
            return 1;
        }).when(mapper).insert(any(User.class));

        User created = service.create(incoming);
        assertEquals(10L, created.getId());
        verify(mapper).insert(incoming);
    }

    @Test
    void updateThrows404WhenNoRowUpdated() {
        when(mapper.update(any(User.class))).thenReturn(0);
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.update(55L, new User(null, "Carl", "carl@example.com"))
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void removeThrows404WhenNoRowDeleted() {
        when(mapper.deleteById(88L)).thenReturn(0);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.remove(88L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
