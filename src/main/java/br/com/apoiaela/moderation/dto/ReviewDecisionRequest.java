package br.com.apoiaela.moderation.dto;

import br.com.apoiaela.moderation.enums.ReviewDecision;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewDecisionRequest(
        @NotNull ReviewDecision decision,
        @Size(max = 8000) String feedback
) {
}
