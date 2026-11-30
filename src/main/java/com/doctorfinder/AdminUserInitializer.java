// AdminUserInitializer.java
package com.doctorfinder;

import com.doctorfinder.model.Role;
import com.doctorfinder.model.User;
import com.doctorfinder.repository.RoleRepository;
import com.doctorfinder.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class AdminUserInitializer {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Read through Spring so values from .env work as well as real environment variables
    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Bean
    public CommandLineRunner initAdminUser() {
        return args -> {
            // Make sure every role the application uses exists
            for (String roleName : List.of("ADMIN", "DOCTOR", "PATIENT")) {
                if (roleRepository.findByName(roleName) == null) {
                    roleRepository.save(new Role(roleName));
                }
            }

            // Never create an admin with a default password
            if (adminEmail.isBlank() || adminPassword.isBlank()) {
                System.out.println("ADMIN_EMAIL or ADMIN_PASSWORD is not set, skipping admin creation");
                return;
            }

            // Check if an admin user already exists
            if (userRepository.findByEmail(adminEmail).isEmpty()) {

                Role adminRole = roleRepository.findByName("ADMIN");

                // Create a new admin user
                User adminUser = new User();
                adminUser.setFirstName("Admin");
                adminUser.setLastName("User");
                adminUser.setEmail(adminEmail);
                adminUser.setPassword(passwordEncoder.encode(adminPassword));
                adminUser.setRoles(Set.of(adminRole));
                adminUser.setGender("Male"); // Set gender
                adminUser.setAge(30); // Set age
                adminUser.setLocked(false); // Set locked
                adminUser.setEnabled(true); // Admin does not need email verification
                adminUser.setPhoneNumber("1234567890"); // Set phone number
                adminUser.setProfilePicture("https://i.imgur.com/4tJ2Z1e.jpg"); // Set profile picture
                adminUser.setProvince("Hawler"); // Set province



                userRepository.save(adminUser);
                System.out.println("Admin user created with email: " + adminEmail);
            }
        };
    }
}