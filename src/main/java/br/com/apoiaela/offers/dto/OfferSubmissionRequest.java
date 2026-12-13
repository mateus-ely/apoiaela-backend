package br.com.apoiaela.offers.dto;

import br.com.apoiaela.offers.enums.Modality;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.shared.enums.ContactType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OfferSubmissionRequest(
        @NotNull OfferType offerType,
        @NotNull Category category,
        @NotBlank @Size(max = 150) String title,
        @NotBlank String description,
        @Size(max = 100) String city,
        @Pattern(regexp = "[A-Za-z]{2}") String state,
        @NotNull Modality modality,
        @Size(max = 100) String professionalRegistration,
        String requirements,
        String attendanceCriteria,
        @NotNull ContactType contactType,
        @NotBlank @Size(max = 500) String contactValue,
        Boolean hideDuringReview
) {
}
