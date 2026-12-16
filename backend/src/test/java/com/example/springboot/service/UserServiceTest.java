package com.example.springboot.service;

import com.example.springboot.exceptions.ResourceNotFoundException;
import com.example.springboot.model.User;
import com.example.springboot.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserService service;

    @Test
    void findAllReturnsRepositoryResults() {
        List<User> users = List.of(new User("Ada"));
        when(repository.findAll()).thenReturn(users);

        assertSame(users, service.findAll());
    }

    @Test
    void findByIdReturnsMatchingUser() {
        User user = new User("Ada");
        when(repository.findById(7)).thenReturn(Optional.of(user));

        assertSame(user, service.findById(7));
    }

    @Test
    void findByIdThrowsWhenUserDoesNotExist() {
        when(repository.findById(7)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.findById(7));

        assertEquals("User with ID 7 could not found", exception.getBody().getDetail());
    }

    @Test
    void delegatesRoleExistenceCheck() {
        when(repository.existsByIdAndUserRolesIsEmpty(7)).thenReturn(true);

        assertTrue(service.existsByIdAndUserRolesIsEmpty(7));
        verify(repository).existsByIdAndUserRolesIsEmpty(7);
    }

    @Test
    void savesAndDeletesThroughRepository() {
        User user = new User("Ada");
        when(repository.save(user)).thenReturn(user);

        assertSame(user, service.save(user));
        service.deleteById(7);

        verify(repository).deleteById(7);
    }
}
