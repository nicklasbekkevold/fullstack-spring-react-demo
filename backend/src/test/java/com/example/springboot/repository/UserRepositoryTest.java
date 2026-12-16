package com.example.springboot.repository;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.example.springboot.model.Role;
import com.example.springboot.model.Unit;
import com.example.springboot.model.User;
import com.example.springboot.model.UserRole;

@DataJpaTest
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
public class UserRepositoryTest {

    private final UserRepository userRepository;
    private final UnitRepository unitRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    @Autowired
    public UserRepositoryTest(UserRepository userRepository, UnitRepository unitRepository, RoleRepository roleRepository, UserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.unitRepository = unitRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }


    @Test
    void testDeleteById() {
        User user = new User("Test User");

        userRepository.save(user);

        userRepository.deleteById(user.getId());
        Optional<User> userResult = userRepository.findById(user.getId());

        Assertions.assertThat(userResult.isEmpty());
    }

    @Test
    void testExistsByIdAndUserRolesIsEmptyTrue() {
        User user = new User("Test User");
        userRepository.save(user);

        boolean userResult = userRepository.existsByIdAndUserRolesIsEmpty(user.getId());

        Assertions.assertThat(userResult).isTrue();
    }

    @Test
    @DisplayName("Test existsByIdAndUserRolesIsEmpty returns false when user has associated UserRoles")
    void testExistsByIdAndUserRolesIsEmptyFalse() {
        User user = new User("Test User");
        Unit unit = new Unit("Test Unit");
        Role role = new Role("Test Role");
        UserRole userRole = new UserRole(user, unit, role, null, null);

        userRepository.save(user);
        unitRepository.save(unit);
        roleRepository.save(role);
        userRoleRepository.save(userRole);

        boolean userResult = userRepository.existsByIdAndUserRolesIsEmpty(user.getId());

        Assertions.assertThat(userResult).isFalse();
    }
}
