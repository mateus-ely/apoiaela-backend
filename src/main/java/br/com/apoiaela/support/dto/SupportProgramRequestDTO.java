package br.com.apoiaela.support.dto;

import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SupportProgramRequestDTO(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 150) String institution,
        @NotNull SupportType type,
        @NotNull Category category,
        @NotBlank String description,
        @NotNull CoverageType coverageType,
        @Size(max = 100) String city,
        @NotBlank String eligibilityCriteria,
        @NotBlank String accessInstructions,
        @Size(max = 20) String phone,
        @Size(max = 20) String whatsapp,
        @Email @Size(max = 150) String email,
        @Size(max = 500) String website
) {
}
