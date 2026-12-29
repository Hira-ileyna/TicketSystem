package com.ticketsystem.config;

import com.ticketsystem.entity.User;
import com.ticketsystem.entity.enums.Role;
import com.ticketsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * EN: Seeds a default SUPER_ADMIN account on first startup so the platform can be
 *     bootstrapped without direct database access. Change the password immediately after login.
 * TR: Platformun doğrudan veritabanı erişimi olmadan kurulabilmesi için ilk açılışta
 *     varsayılan bir SUPER_ADMIN hesabı oluşturur. Giriş yaptıktan hemen sonra şifreyi değiştirin.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(adminEmail)) {
            if (adminPassword.isBlank()) {
                log.warn("ADMIN_PASSWORD is not set, SUPER_ADMIN account was not created");
                return;
            }
            User superAdmin = User.builder()
                    .fullName("Platform Super Admin")
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.ROLE_SUPER_ADMIN)
                    .company(null) // EN: super admin has no single tenant / TR: super admin tek bir kiracıya bağlı değildir
                    .isActive(true)
                    .build();
            userRepository.save(superAdmin);
            log.info("Seeded SUPER_ADMIN account: {}", adminEmail);
        }
    }
}
