package mz.gov.boaneconecta.core.config;

import mz.gov.boaneconecta.roles.entity.Role;
import mz.gov.boaneconecta.roles.entity.RoleName;
import java.util.Arrays;
import mz.gov.boaneconecta.roles.entity.UserRole;
import mz.gov.boaneconecta.roles.repository.RoleRepository;
import mz.gov.boaneconecta.roles.repository.UserRoleRepository;
import mz.gov.boaneconecta.users.entity.User;
import mz.gov.boaneconecta.users.entity.UserStatus;
import mz.gov.boaneconecta.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrap implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Ensure all roles exist
        Arrays.stream(RoleName.values()).forEach(name -> {
            roleRepository.findByName(name).orElseGet(() -> {
                Role newRole = Role.builder().name(name).description(name.name() + " role").build();
                return roleRepository.save(newRole);
            });
        });

        // Create default admin user if not exists
        if (userRepository.findByEmail("admin@boane.gov.mz").isEmpty()) {
            Role superAdminRole = roleRepository.findByName(RoleName.SUPER_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Error: Role SUPER_ADMIN not found."));

            User admin = User.builder()
                    .fullName("System Administrator")
                    .email("admin@boane.gov.mz")
                    .passwordHash(passwordEncoder.encode("ChangeMe123!"))
                    .status(UserStatus.ACTIVE)
                    .emailVerified(true)
                    .build();

            userRepository.save(admin);

            UserRole userRole = UserRole.builder()
                    .user(admin)
                    .role(superAdminRole)
                    .build();
            
            userRoleRepository.save(userRole);
        }
    }
}
