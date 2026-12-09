package br.com.apoiaela.accounts;

import br.com.apoiaela.accounts.dto.AccountRegistrationRequest;
import br.com.apoiaela.accounts.dto.AccountResponseDTO;
import br.com.apoiaela.accounts.enums.AccountType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AccountService implements UserDetailsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AccountResponseDTO register(AccountRegistrationRequest request) {
        if (request.accountType() == AccountType.VOLUNTEER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use volunteer registration");
        }
        return createAccount(request);
    }

    @Transactional
    public AccountResponseDTO registerVolunteer(String name, String email, String password) {
        return createAccount(new AccountRegistrationRequest(name, null, email, password, AccountType.VOLUNTEER));
    }

    private AccountResponseDTO createAccount(AccountRegistrationRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long");
        }
        if (request.accountType() == AccountType.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator accounts are assigned by the team"
            );
        }

        String email = normalizeEmail(request.email());
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        Account account = new Account();
        account.setName(request.name().strip());
        account.setOrganizationName(normalizeOptional(request.organizationName()));
        account.setEmail(email);
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        account.setAccountType(request.accountType());
        account.setActive(true);

        return toResponseDTO(repository.save(account));
    }

    @Transactional
    public void provisionAdmin(String name, String email, String password) {
        if (name == null || name.isBlank() || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "ADMIN bootstrap requires ADMIN_BOOTSTRAP_NAME, ADMIN_BOOTSTRAP_EMAIL and ADMIN_BOOTSTRAP_PASSWORD"
            );
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("ADMIN bootstrap password exceeds the supported byte limit");
        }

        String normalizedEmail = normalizeEmail(email);
        Account account = repository.findByEmailIgnoreCase(normalizedEmail).orElse(null);
        if (account == null) {
            Account admin = new Account();
            admin.setName(name.strip());
            admin.setEmail(normalizedEmail);
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setAccountType(AccountType.ADMIN);
            admin.setActive(true);
            Account created = repository.save(admin);
            LOGGER.info("Provisioned initial ADMIN account id={}", created.getId());
            return;
        }

        if (account.getAccountType() == AccountType.ADMIN) {
            return;
        }
        if (!Boolean.TRUE.equals(account.getActive())) {
            throw new IllegalStateException("Cannot provision an inactive account as ADMIN");
        }
        if (!passwordEncoder.matches(password, account.getPasswordHash())) {
            throw new IllegalStateException("ADMIN bootstrap credentials do not match the existing account");
        }

        account.setAccountType(AccountType.ADMIN);
        Account promoted = repository.save(account);
        LOGGER.info("Provisioned ADMIN role for existing account id={}", promoted.getId());
    }

    @Override
    public AccountPrincipal loadUserByUsername(String username) {
        Account account = repository.findByEmailIgnoreCase(normalizeEmail(username))
                .filter(found -> Boolean.TRUE.equals(found.getActive()))
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
        return new AccountPrincipal(account);
    }

    public AccountResponseDTO getById(Long accountId) {
        return repository.findById(accountId)
                .filter(account -> Boolean.TRUE.equals(account.getActive()))
                .map(this::toResponseDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private AccountResponseDTO toResponseDTO(Account account) {
        return new AccountResponseDTO(
                account.getId(), account.getName(), account.getOrganizationName(),
                account.getEmail(), account.getAccountType()
        );
    }

    private static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

}
