package br.com.apoiaela.volunteers.dto;

import jakarta.validation.constraints.NotNull;

public record VolunteerDecision(@NotNull Decision decision) {
    public enum Decision { APPROVED, REJECTED }
}
