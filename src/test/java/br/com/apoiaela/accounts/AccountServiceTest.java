package br.com.apoiaela.accounts;

import br.com.apoiaela.accounts.dto.AccountRegistrationRequest;
import br.com.apoiaela.accounts.enums.AccountType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository repository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private AccountService service;

    @Test
    void registerNormalizesEmailHashesPasswordAndDoesNotExposeHash() {
        when(repository.existsByEmailIgnoreCase("person@example.org")).thenReturn(false);
        when(passwordEncoder.encode("secret-password")).thenReturn("hashed-value");
        when(repository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            account.setId(17L);
            return account;
        });

        var response = service.register(new AccountRegistrationRequest(
                "  Ana Silva  ", "  ONG Exemplo ", " Person@Example.org ",
                "secret-password", AccountType.NGO
        ));

        assertEquals(17L, response.id());
        assertEquals("person@example.org", response.email());
        assertEquals("Ana Silva", response.name());
        assertEquals("ONG Exemplo", response.organizationName());
        assertFalse(response.toString().contains("hashed-value"));

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(repository).save(captor.capture());
        assertEquals("hashed-value", captor.getValue().getPasswordHash());
        assertEquals(AccountType.NGO, captor.getValue().getAccountType());
    }

    @Test
    void publicRegistrationCannotCreateAdmin() {
        var exception = assertThrows(ResponseStatusException.class, () -> service.register(
                new AccountRegistrationRequest("Admin", null, "admin@example.org", "password", AccountType.ADMIN)
        ));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verifyNoInteractions(repository, passwordEncoder);
    }

    @Test
    void duplicateEmailReturnsConflict() {
        when(repository.existsByEmailIgnoreCase("person@example.org")).thenReturn(true);

        var exception = assertThrows(ResponseStatusException.class, () -> service.register(
                new AccountRegistrationRequest("Ana", null, "Person@example.org", "password", AccountType.PROFESSIONAL)
        ));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void registrationRejectsBcryptInputLongerThanItsByteLimit() {
        var exception = assertThrows(ResponseStatusException.class, () -> service.register(
                new AccountRegistrationRequest("Ana", null, "ana@example.org", "😀".repeat(30),
                        AccountType.PROFESSIONAL)
        ));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(repository, passwordEncoder);
    }

    @Test
    void loadUserByUsernameNormalizesEmailAndMapsTheRolePrincipal() {
        Account account = account(AccountType.COMPANY, true);
        when(repository.findByEmailIgnoreCase("person@example.org")).thenReturn(Optional.of(account));

        AccountPrincipal principal = service.loadUserByUsername(" Person@Example.org ");

        assertEquals(AccountType.COMPANY, principal.getAccountType());
        assertEquals(41L, principal.getId());
        assertEquals("person@example.org", principal.getUsername());
        assertEquals(List.of(new SimpleGrantedAuthority("ROLE_COMPANY")), principal.getAuthorities());
        assertTrue(principal.isEnabled());
    }

    @Test
    void provisionAdminCreatesAccountFromServerSuppliedCredentials() {
        when(repository.findByEmailIgnoreCase("admin@example.org")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("strong-admin-password")).thenReturn("encoded-password");
        when(repository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            account.setId(52L);
            return account;
        });

        service.provisionAdmin("  System Admin  ", " ADMIN@Example.org ", "strong-admin-password");

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(repository).save(captor.capture());
        Account created = captor.getValue();
        assertEquals("System Admin", created.getName());
        assertEquals("admin@example.org", created.getEmail());
        assertEquals("encoded-password", created.getPasswordHash());
        assertEquals(AccountType.ADMIN, created.getAccountType());
        assertTrue(created.getActive());
    }

    @Test
    void provisionAdminPromotesAnExistingAccountOnlyWithItsCurrentPassword() {
        Account existing = account(AccountType.COMPANY, true);
        existing.setPasswordHash("existing-password-hash");
        when(repository.findByEmailIgnoreCase("person@example.org")).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("current-password", "existing-password-hash")).thenReturn(true);
        when(repository.save(existing)).thenReturn(existing);

        service.provisionAdmin("Ignored for existing account", "person@example.org", "current-password");

        assertEquals(AccountType.ADMIN, existing.getAccountType());
        assertEquals("existing-password-hash", existing.getPasswordHash());
        verify(repository).save(existing);
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void provisionAdminDoesNotPromoteAnExistingAccountWithWrongPassword() {
        Account existing = account(AccountType.NGO, true);
        existing.setPasswordHash("existing-password-hash");
        when(repository.findByEmailIgnoreCase("person@example.org")).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("wrong-password", "existing-password-hash")).thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> service.provisionAdmin("Admin", "person@example.org", "wrong-password"));

        assertEquals(AccountType.NGO, existing.getAccountType());
        verify(repository, never()).save(any());
    }

    @Test
    void provisionAdminRejectsMissingServerCredentialsBeforeDatabaseAccess() {
        assertThrows(IllegalStateException.class,
                () -> service.provisionAdmin("", "", ""));

        verifyNoInteractions(repository, passwordEncoder);
    }

    @Test
    void provisionAdminIsIdempotentForAnExistingAdmin() {
        Account existing = account(AccountType.ADMIN, true);
        when(repository.findByEmailIgnoreCase("person@example.org")).thenReturn(Optional.of(existing));

        service.provisionAdmin("Admin", "person@example.org", "configuration-password");

        verify(repository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void provisionAdminDoesNotReactivateAnInactiveExistingAdmin() {
        Account existing = account(AccountType.ADMIN, false);
        when(repository.findByEmailIgnoreCase("person@example.org")).thenReturn(Optional.of(existing));

        service.provisionAdmin("Admin", "person@example.org", "configuration-password");

        assertFalse(existing.getActive());
        verify(repository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void userDetailsLookupRejectsUnknownAndInactiveAccounts() {
        when(repository.findByEmailIgnoreCase("missing@example.org")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("missing@example.org"));

        when(repository.findByEmailIgnoreCase("inactive@example.org"))
                .thenReturn(Optional.of(account(AccountType.PROFESSIONAL, false)));
        assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("inactive@example.org"));
    }

    private Account account(AccountType type, boolean active) {
        Account account = new Account();
        account.setId(41L);
        account.setName("Ana");
        account.setEmail("person@example.org");
        account.setPasswordHash("stored-hash");
        account.setAccountType(type);
        account.setActive(active);
        return account;
    }
}
