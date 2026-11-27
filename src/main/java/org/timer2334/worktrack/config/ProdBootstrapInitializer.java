package org.timer2334.worktrack.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.Role;
import org.timer2334.worktrack.repository.UserRepository;

@Component
@Profile("prod")
public class ProdBootstrapInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;

    public ProdBootstrapInitializer(UserRepository userRepository,
                                    PasswordEncoder passwordEncoder,
                                    @Value("${worktrack.bootstrap.admin-username:admin}") String adminUsername,
                                    @Value("${worktrack.bootstrap.admin-password:ChangeMe123!}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.countByRole(Role.ADMIN) > 0) {
            return;
        }
        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setFullName("System Administrator");
        admin.setEmail("admin@worktrack.local");
        admin.setDepartment("IT Administration");
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        userRepository.save(admin);
    }
}
