package com.library;

import com.library.model.Role;
import com.library.model.User;
import com.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class LibraryManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryManagementApplication.class, args);
    }

    /**
     * Creates a default admin user (username: admin, password: admin123)
     * on first startup if no admin exists yet.
     */
    @Bean
    public CommandLineRunner createDefaultAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("Bhanu").isEmpty()) {
                User admin = new User();
                admin.setUsername("Bhanu");
                admin.setPassword(passwordEncoder.encode("Bh@nu789"));
                admin.setFullName("Bhanu");
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
                System.out.println(">>> Default admin created. username=Bhanu password=Bh@nu789");
            }
        };
    }
}
