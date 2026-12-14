package com.digitalcomp.config;

import com.digitalcomp.entity.User;
import com.digitalcomp.enums.Role;
import com.digitalcomp.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminBootstrapTest {
    private final UserRepository users = mock(UserRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final String password = "test-only-password-0123";

    @Test
    void noBootstrapWithoutExplicitCredentials() {
        new AdminBootstrap(users, encoder, "", "").run(null);
        verifyNoInteractions(users);
    }

    @Test
    void storesHashedPasswordAndCreatesAnAdminOnlyOnFirstRun() {
        new AdminBootstrap(users, encoder, "Admin@Example.net", password).run(null);
        ArgumentCaptor<User> account = ArgumentCaptor.forClass(User.class);
        verify(users).save(account.capture());
        assertEquals(Role.ADMIN, account.getValue().getRole());
        assertEquals("admin@example.net", account.getValue().getEmail());
        assertNotEquals(password, account.getValue().getPassword());
        assertTrue(encoder.matches(password, account.getValue().getPassword()));
        when(users.existsByRole(Role.ADMIN)).thenReturn(true);
        new AdminBootstrap(users, encoder, "other@example.net", password).run(null);
        verify(users, times(1)).save(any(User.class));
    }

    @Test
    void neverPromotesAnExistingUser() {
        when(users.existsByEmail("user@example.net")).thenReturn(true);
        assertThrows(IllegalStateException.class,
                () -> new AdminBootstrap(users, encoder, "user@example.net", password).run(null));
        verify(users, never()).save(any(User.class));
    }
}
