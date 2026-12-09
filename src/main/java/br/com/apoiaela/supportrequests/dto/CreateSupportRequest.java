package br.com.apoiaela.supportrequests.dto;

import br.com.apoiaela.supportrequests.SupportArea;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSupportRequest(@NotNull SupportArea area, @Size(max = 100) String city) {}
