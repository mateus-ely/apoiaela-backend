package br.com.apoiaela.accounts;

import br.com.apoiaela.accounts.dto.AccountRegistrationRequest;
import br.com.apoiaela.accounts.dto.AccountResponseDTO;
import br.com.apoiaela.accounts.enums.AccountType;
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

    private final AccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AccountResponseDTO register(AccountRegistrationRequest request) {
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
