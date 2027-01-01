package es.us.dp1.lx_xy_24_25.Rocodromo.user;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

class InitialAdminTest {

    @TempDir
    Path tempDir;

    private UserService users;
    private AuthoritiesService authorities;
    private Authorities adminRole;
    private Path credentialsFile;

    @BeforeEach
    void setUp() {
        users = mock(UserService.class);
        authorities = mock(AuthoritiesService.class);
        adminRole = new Authorities();
        adminRole.setAuthority("ADMIN");
        credentialsFile = tempDir.resolve("credentials/admin.txt");
        when(users.findAllByAuthority("ADMIN")).thenReturn(List.of());
        when(authorities.findByAuthority("ADMIN")).thenReturn(adminRole);
    }

    @Test
    void leavesExistingAdministratorAndCredentialsUntouched() throws Exception {
        when(users.findAllByAuthority("ADMIN")).thenReturn(List.of(new User()));
        initializer("").run(null);
        verify(users, never()).saveUser(any());
        assertThat(credentialsFile).doesNotExist();
    }

    @Test
    void usesConfiguredPasswordAndNextAvailableUsername() throws Exception {
        when(users.existsUser("admin1")).thenReturn(true);
        when(users.existsUser("admin2")).thenReturn(true);
        initializer("configured-test-password").run(null);
        User created = savedAdministrator();
        assertThat(created.getUsername()).isEqualTo("admin3");
        assertThat(created.getPassword()).isEqualTo("configured-test-password");
        assertThat(credentialsFile).doesNotExist();
    }

    @Test
    void generatesPasswordFileAndUsesThatPasswordForAdministrator() throws Exception {
        initializer("").run(null);
        String password = Files.readString(credentialsFile);
        assertThat(savedAdministrator().getPassword()).isEqualTo(password);
        assertThat(Base64.getUrlDecoder().decode(password)).hasSize(24);
    }

    @Test
    void reusesExistingLocalPassword() throws Exception {
        Files.createDirectories(credentialsFile.getParent());
        Files.writeString(credentialsFile, "local-test-password\n");
        initializer("").run(null);
        assertThat(savedAdministrator().getPassword()).isEqualTo("local-test-password");
        assertThat(Files.readString(credentialsFile)).isEqualTo("local-test-password\n");
    }

    @Test
    void rejectsBlankPasswordFileWithoutCreatingAdministrator() throws Exception {
        Files.createDirectories(credentialsFile.getParent());
        Files.writeString(credentialsFile, "  \n");
        assertThatThrownBy(() -> initializer("").run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("password file is empty");
        verify(users, never()).saveUser(any());
    }

    private InitialAdmin initializer(String password) {
        return new InitialAdmin(users, authorities, password, credentialsFile.toString());
    }

    private User savedAdministrator() {
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(users).saveUser(captor.capture());
        User admin = captor.getValue();
        assertThat(admin.getAuthority()).isSameAs(adminRole);
        return admin;
    }
}
