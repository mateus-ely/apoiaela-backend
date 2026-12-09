package br.com.apoiaela.moderation.dto;

import br.com.apoiaela.offers.dto.OfferResponseDTO;
import java.time.LocalDateTime;

public record PendingReviewDTO(
        Long versionId,
        Long offerId,
        Integer versionNumber,
        LocalDateTime submittedAt,
        OfferResponseDTO offer
) {
}
