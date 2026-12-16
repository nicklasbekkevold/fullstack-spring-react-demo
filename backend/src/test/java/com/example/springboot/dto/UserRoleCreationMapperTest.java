package com.example.springboot.dto;

import com.example.springboot.model.Role;
import com.example.springboot.model.Unit;
import com.example.springboot.model.User;
import com.example.springboot.model.UserRole;
import com.example.springboot.repository.RoleRepository;
import com.example.springboot.repository.UnitRepository;
import com.example.springboot.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRoleCreationMapperTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserRoleCreationMapper mapper;

    @Test
    void convertsUserRoleToDto() {
        User user = new User("Ada");
        Unit unit = new Unit("North");
        Role role = new Role("Admin");
        Instant from = Instant.parse("2026-01-02T03:04:05Z");
        Instant to = Instant.parse("2026-02-02T03:04:05Z");

        UserRoleCreationDto dto = mapper.toDto(new UserRole(user, unit, role, from, to));

        assertAll(
                () -> assertEquals(user.getId(), dto.getUserId()),
                () -> assertEquals(unit.getId(), dto.getUnitId()),
                () -> assertEquals(role.getId(), dto.getRoleId()),
                () -> assertEquals(from, dto.getValidFrom()),
                () -> assertEquals(to, dto.getValidTo())
        );
    }

    @Test
    void convertsDtoToUserRoleUsingReferencedEntities() {
        User user = new User("Ada");
        Unit unit = new Unit("North");
        Role role = new Role("Admin");
        Instant from = Instant.parse("2026-01-02T03:04:05Z");
        Instant to = Instant.parse("2026-02-02T03:04:05Z");
        UserRoleCreationDto dto = new UserRoleCreationDto(1, 2, 3, from, to);
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(unitRepository.findById(2)).thenReturn(Optional.of(unit));
        when(roleRepository.findById(3)).thenReturn(Optional.of(role));

        UserRole userRole = mapper.toUserRole(dto);

        assertAll(
                () -> assertSame(user, userRole.getUser()),
                () -> assertSame(unit, userRole.getUnit()),
                () -> assertSame(role, userRole.getRole()),
                () -> assertEquals(from, userRole.getValidFrom()),
                () -> assertEquals(to, userRole.getValidTo())
        );
    }

    @Test
    void throwsWhenReferencedEntityIsMissing() {
        UserRoleCreationDto dto = new UserRoleCreationDto(1, 2, 3, Instant.EPOCH, null);
        when(userRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> mapper.toUserRole(dto));
    }
}
