package br.com.apoiaela.volunteers.dto;

import br.com.apoiaela.supportrequests.SupportArea;
import jakarta.validation.constraints.*;

public record VolunteerRegistration(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 72) String password,
        @NotNull SupportArea area,
        @NotBlank @Size(max = 100) String registration
) {}
