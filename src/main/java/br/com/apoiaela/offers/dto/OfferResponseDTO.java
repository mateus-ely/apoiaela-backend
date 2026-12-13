package br.com.apoiaela.offers.dto;

import br.com.apoiaela.offers.enums.Modality;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.shared.enums.ContactType;

public record OfferResponseDTO(
        Long id,
        OfferType offerType,
        Category category,
        String title,
        String description,
        String providerName,
        String city,
        String state,
        Modality modality,
        String professionalRegistration,
        String requirements,
        String attendanceCriteria,
        ContactType contactType,
        String contactValue
) {
}
