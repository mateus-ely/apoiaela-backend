package br.com.apoiaela.accounts.dto;

import br.com.apoiaela.accounts.enums.AccountType;

public record AccountResponseDTO(
        Long id,
        String name,
        String organizationName,
        String email,
        AccountType accountType
) {
}
