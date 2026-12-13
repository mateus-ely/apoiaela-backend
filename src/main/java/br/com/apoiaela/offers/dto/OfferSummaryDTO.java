package br.com.apoiaela.offers.dto;

import br.com.apoiaela.offers.enums.Modality;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;

public record OfferSummaryDTO(
        Long id,
        OfferType offerType,
        Category category,
        String title,
        String providerName,
        String city,
        String state,
        Modality modality
) {
}
