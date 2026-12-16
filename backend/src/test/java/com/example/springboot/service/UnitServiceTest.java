package com.example.springboot.service;

import com.example.springboot.exceptions.ResourceNotFoundException;
import com.example.springboot.model.Unit;
import com.example.springboot.repository.UnitRepository;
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
class UnitServiceTest {

    @Mock
    private UnitRepository repository;

    @InjectMocks
    private UnitService service;

    @Test
    void findAllReturnsRepositoryResults() {
        List<Unit> units = List.of(new Unit("North"));
        when(repository.findAll()).thenReturn(units);

        assertSame(units, service.findAll());
    }

    @Test
    void findByIdReturnsMatchingUnit() {
        Unit unit = new Unit("North");
        when(repository.findById(11)).thenReturn(Optional.of(unit));

        assertSame(unit, service.findById(11));
    }

    @Test
    void findByIdThrowsWhenUnitDoesNotExist() {
        when(repository.findById(11)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.findById(11));

        assertEquals("Unit with ID 11 could not be found", exception.getBody().getDetail());
    }
}
