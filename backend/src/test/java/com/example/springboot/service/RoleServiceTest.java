package com.example.springboot.service;

import com.example.springboot.exceptions.ResourceNotFoundException;
import com.example.springboot.model.Role;
import com.example.springboot.repository.RoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @Mock
    private RoleRepository repository;

    @InjectMocks
    private RoleService service;

    @Test
    void findAllReturnsRepositoryResults() {
        List<Role> roles = List.of(new Role("Admin"));
        when(repository.findAll()).thenReturn(roles);

        assertSame(roles, service.findAll());
    }

    @Test
    void findByIdReturnsMatchingRole() {
        Role role = new Role("Admin");
        when(repository.findById(3)).thenReturn(Optional.of(role));

        assertSame(role, service.findById(3));
    }

    @Test
    void findByIdThrowsWhenRoleDoesNotExist() {
        when(repository.findById(3)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.findById(3));

        assertEquals("Role with ID 3 could not be found", exception.getBody().getDetail());
    }
}
