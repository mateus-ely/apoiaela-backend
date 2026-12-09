package br.com.apoiaela.offers.dto;

import br.com.apoiaela.offers.enums.OfferStatus;
import br.com.apoiaela.offers.enums.OfferType;

public record OwnerOfferDTO(
        Long id,
        OfferType offerType,
        boolean active,
        boolean hideDuringReview,
        OfferStatus status,
        Integer versionNumber,
        String title,
        String latestFeedback
) {
}
