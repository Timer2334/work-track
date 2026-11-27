package org.timer2334.worktrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.Role;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByRoleAndEnabledTrueOrderByFullNameAsc(Role role);

    List<User> findByEnabledTrueOrderByFullNameAsc();

    long countByRole(Role role);
}
