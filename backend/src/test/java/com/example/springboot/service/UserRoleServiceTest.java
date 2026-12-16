package com.example.springboot.service;

import com.example.springboot.exceptions.ResourceNotFoundException;
import com.example.springboot.model.UserRole;
import com.example.springboot.repository.UserRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRoleServiceTest {

    @Mock
    private UserRoleRepository repository;

    @InjectMocks
    private UserRoleService service;

    @Test
    void findAllReturnsRepositoryResults() {
        List<UserRole> userRoles = List.of();
        when(repository.findAll()).thenReturn(userRoles);

        assertSame(userRoles, service.findAll());
    }

    @Test
    void findByIdReturnsMatchingUserRole() {
        UserRole userRole = mock(UserRole.class);
        when(repository.findById(5)).thenReturn(Optional.of(userRole));

        assertSame(userRole, service.findById(5));
    }

    @Test
    void findByIdThrowsWhenUserRoleDoesNotExist() {
        when(repository.findById(5)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.findById(5));

        assertEquals("User role with ID 5 could not be found", exception.getBody().getDetail());
    }

    @Test
    void delegatesExistenceAndValidityQueriesWithAllTimestamps() {
        Instant timestamp = Instant.parse("2026-01-02T03:04:05Z");
        when(repository.existsByUserIdAndUnitIdAndRoleIdAndValidFromBeforeAndValidToAfterOrValidFromBeforeAndValidToIsNull(
                2, 4, 6, timestamp, timestamp, timestamp
        )).thenReturn(true);
        List<UserRole> userRoles = List.of(mock(UserRole.class));
        when(repository.findByUserIdAndUnitIdAndValidFromBeforeAndValidToAfterOrValidFromBeforeAndValidToIsNull(
                2, 4, timestamp, timestamp, timestamp
        )).thenReturn(userRoles);

        assertTrue(service.exists(2, 4, 6, timestamp));
        assertSame(userRoles, service.findValidUserRoles(2, 4, timestamp));
    }

    @Test
    void savesThroughRepository() {
        UserRole userRole = mock(UserRole.class);
        when(repository.save(userRole)).thenReturn(userRole);

        assertSame(userRole, service.save(userRole));
    }
}
