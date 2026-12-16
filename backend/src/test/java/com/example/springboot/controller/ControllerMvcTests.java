package com.example.springboot.controller;

import com.example.springboot.dto.UserRoleCreationDto;
import com.example.springboot.dto.UserRoleCreationMapper;
import com.example.springboot.model.Role;
import com.example.springboot.model.Unit;
import com.example.springboot.model.User;
import com.example.springboot.model.UserRole;
import com.example.springboot.service.RoleService;
import com.example.springboot.service.UnitService;
import com.example.springboot.service.UserRoleService;
import com.example.springboot.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.MediaType;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class ControllerMvcTests {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @Mock
    private UserRoleService userRoleService;

    @Mock
    private RoleService roleService;

    @Mock
    private UnitService unitService;

    @Mock
    private UserRoleCreationMapper userRoleCreationMapper;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(
                new UserController(userService, new UserModelAssembler()),
                new UserRoleController(userRoleService, userRoleCreationMapper, new UserRoleModelAssembler()),
                new RoleController(roleService, new RoleModelAssembler()),
                new UnitController(unitService, new UnitModelAssembler())
        ).build();
    }

    @Test
    void getsUsersWithHateoasRepresentation() throws Exception {
        when(userService.findAll()).thenReturn(List.of(new User("Ada")));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Ada")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/api/users")));
    }

    @Test
    void createsUserAndReturnsLocation() throws Exception {
        when(userService.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ada\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/api/users/")));

        verify(userService).save(argThat(user -> user.getVersion() == 1 && "Ada".equals(user.getName())));
    }

    @Test
    void rejectsUserUpdateWithStaleVersion() throws Exception {
        when(userService.findById(7)).thenReturn(new User(2, "Ada"));

        mockMvc.perform(put("/api/users/7")
                        .param("version", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Grace\",\"version\":1}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("does not match current version")));

        verify(userService, never()).save(any(User.class));
    }

    @Test
    void rejectsDeletingUserThatHasRoles() throws Exception {
        when(userService.findById(7)).thenReturn(new User("Ada"));
        when(userService.existsByIdAndUserRolesIsEmpty(7)).thenReturn(false);

        mockMvc.perform(delete("/api/users/7").param("version", "1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("existing user roles")));

        verify(userService, never()).deleteById(7);
    }

    @Test
    void readsRoleAndUnitById() throws Exception {
        when(roleService.findById(3)).thenReturn(new Role("Admin"));
        when(unitService.findById(11)).thenReturn(new Unit("North"));

        mockMvc.perform(get("/api/roles/3"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Admin")));
        mockMvc.perform(get("/api/units/11"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("North")));
    }

    @Test
    void rejectsUserRoleCreationWithEndBeforeStart() throws Exception {
        when(userRoleService.exists(anyInt(), anyInt(), anyInt(), any())).thenReturn(false);

        mockMvc.perform(post("/api/user-roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":1,"unitId":2,"roleId":3,
                                 "validFrom":"2026-02-02T03:04:05Z",
                                 "validTo":"2026-01-02T03:04:05Z"}
                                """))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("validTo is before validFrom")));

        verify(userRoleCreationMapper, never()).toUserRole(any(UserRoleCreationDto.class));
    }

    @Test
    void rejectsOverlappingUserRoleCreation() throws Exception {
        when(userRoleService.exists(anyInt(), anyInt(), anyInt(), any())).thenReturn(true);

        mockMvc.perform(post("/api/user-roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":1,"unitId":2,"roleId":3,
                                 "validFrom":"2026-01-02T03:04:05Z",
                                 "validTo":"2026-02-02T03:04:05Z"}
                                """))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("already exists in timeframe")));

        verify(userRoleCreationMapper, never()).toUserRole(any(UserRoleCreationDto.class));
    }

    @Test
    void createsUserRoleWhenRequestIsValid() throws Exception {
        UserRole userRole = new UserRole(
                new User("Ada"),
                new Unit("North"),
                new Role("Admin"),
                Instant.parse("2026-01-02T03:04:05Z"),
                Instant.parse("2026-02-02T03:04:05Z")
        );
        when(userRoleService.exists(anyInt(), anyInt(), anyInt(), any())).thenReturn(false);
        when(userRoleCreationMapper.toUserRole(any(UserRoleCreationDto.class))).thenReturn(userRole);
        when(userRoleService.save(userRole)).thenReturn(userRole);

        mockMvc.perform(post("/api/user-roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":1,"unitId":2,"roleId":3,
                                 "validFrom":"2026-01-02T03:04:05Z",
                                 "validTo":"2026-02-02T03:04:05Z"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/api/user-roles/")));

        verify(userRoleCreationMapper).toUserRole(any(UserRoleCreationDto.class));
    }

    @Test
    void filtersUserRolesUsingRequestedIdsAndTimestamp() throws Exception {
        Instant timestamp = Instant.parse("2026-01-02T03:04:05Z");
        when(userRoleService.findValidUserRoles(1, 2, timestamp)).thenReturn(List.of());

        mockMvc.perform(get("/api/user-roles")
                        .param("userId", "1")
                        .param("unitId", "2")
                        .param("timestamp", "2026-01-02T03:04:05Z"))
                .andExpect(status().isOk());

        verify(userRoleService).findValidUserRoles(1, 2, timestamp);
    }
}
