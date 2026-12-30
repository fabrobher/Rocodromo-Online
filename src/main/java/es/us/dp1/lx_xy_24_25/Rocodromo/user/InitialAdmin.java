package es.us.dp1.lx_xy_24_25.Rocodromo.user;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
class InitialAdmin implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(InitialAdmin.class);

    private final UserService users;
    private final AuthoritiesService authorities;
    private final String password;
    private final Path credentialsFile;

    InitialAdmin(UserService users, AuthoritiesService authorities,
            @Value("${ROCODROMO_ADMIN_PASSWORD:}") String password,
            @Value("${rocodromo.admin.credentials-file:target/rocodromo-admin-password.txt}") String credentialsFile) {
        this.users = users;
        this.authorities = authorities;
        this.password = password;
        this.credentialsFile = Path.of(credentialsFile).toAbsolutePath().normalize();
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (users.findAllByAuthority("ADMIN").iterator().hasNext()) {
            return;
        }

        int suffix = 1;
        String username = "admin" + suffix;
        while (users.existsUser(username)) {
            username = "admin" + ++suffix;
        }

        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(password.isBlank() ? loadOrCreateLocalPassword() : password);
        admin.setAuthority(authorities.findByAuthority("ADMIN"));
        users.saveUser(admin);
        logger.info("Initial administrator created: {}", username);
    }

    private String loadOrCreateLocalPassword() throws IOException {
        Files.createDirectories(credentialsFile.getParent());
        if (!Files.exists(credentialsFile)) {
            byte[] random = new byte[24];
            new SecureRandom().nextBytes(random);
            String generated = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
            Files.writeString(credentialsFile, generated, StandardOpenOption.CREATE_NEW);
        }
        String localPassword = Files.readString(credentialsFile).trim();
        if (localPassword.isBlank()) {
            throw new IllegalStateException("The initial administrator password file is empty: " + credentialsFile);
        }
        logger.info("Initial administrator password is available at {}", credentialsFile);
        return localPassword;
    }
}
