package br.com.apoiaela.moderation.dto;

import br.com.apoiaela.moderation.enums.ReviewDecision;
import br.com.apoiaela.offers.enums.OfferStatus;

public record ReviewResultDTO(
        Long reviewId,
        Long offerId,
        Long versionId,
        ReviewDecision decision,
        OfferStatus status,
        String feedback
) {
}
