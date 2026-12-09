package br.com.apoiaela.accounts.dto;

import br.com.apoiaela.accounts.enums.AccountType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AccountRegistrationRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 200) String organizationName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 72) String password,
        @NotNull AccountType accountType
) {
}
