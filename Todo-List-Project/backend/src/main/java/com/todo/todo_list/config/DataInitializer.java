package com.todo.todo_list.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.todo.todo_list.entity.User;
import com.todo.todo_list.repository.UserRepository;

/**
 * Runs once on startup.
 * Creates the default admin account if no ROLE_ADMIN user exists yet.
 * Credentials are configured in application.properties under admin.*
 */
@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${admin.name:Admin}")
    private String adminName;

    @Value("${admin.email:admin@todoflow.com}")
    private String adminEmail;

    @Value("${admin.password:Admin@123}")
    private String adminPassword;

    @Value("${admin.mobile:9999999999}")
    private String adminMobile;

    @Override
    public void run(ApplicationArguments args) {
        // Check if any admin already exists
        boolean adminExists = userRepository.findAll()
                .stream()
                .anyMatch(u -> "ROLE_ADMIN".equals(u.getRole()));

        if (!adminExists) {
            // Check if the admin email is already registered (but as a regular user)
            User existing = userRepository.findByEmailId(adminEmail);
            if (existing != null) {
                // Promote existing user to admin
                existing.setRole("ROLE_ADMIN");
                userRepository.save(existing);
                System.out.println("✅ Existing user promoted to Admin: " + adminEmail);
            } else {
                // Create a brand-new admin account
                User admin = new User();
                admin.setName(adminName);
                admin.setEmailId(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setMobileNumber(adminMobile);
                admin.setRole("ROLE_ADMIN");
                userRepository.save(admin);
                System.out.println("✅ Admin account auto-created:");
                System.out.println("   Name     : " + adminName);
                System.out.println("   Email    : " + adminEmail);
                System.out.println("   Password : " + adminPassword);
                System.out.println("   (Change these in application.properties → admin.*)");
            }
        } else {
            System.out.println("ℹ️  Admin account already exists — skipping auto-creation.");
        }
    }
}
