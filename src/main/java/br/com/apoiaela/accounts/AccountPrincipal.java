package br.com.apoiaela.accounts;

import br.com.apoiaela.accounts.dto.AccountResponseDTO;
import br.com.apoiaela.accounts.enums.AccountType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public final class AccountPrincipal implements UserDetails {

    private final Long id;
    private final String name;
    private final String organizationName;
    private final String email;
    private final String passwordHash;
    private final AccountType accountType;
    private final boolean active;

    public AccountPrincipal(Account account) {
        this.id = account.getId();
        this.name = account.getName();
        this.organizationName = account.getOrganizationName();
        this.email = account.getEmail();
        this.passwordHash = account.getPasswordHash();
        this.accountType = account.getAccountType();
        this.active = Boolean.TRUE.equals(account.getActive());
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public AccountResponseDTO toResponseDTO() {
        return new AccountResponseDTO(id, name, organizationName, email, accountType);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + accountType.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
