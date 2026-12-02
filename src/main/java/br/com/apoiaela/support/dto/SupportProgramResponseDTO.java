
package br.com.apoiaela.support.dto;

import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.enums.SupportType;
import br.com.apoiaela.support.enums.CoverageType;

public record SupportProgramResponseDTO(
        Long id,
        String title,
        String institution,
        SupportType type,
        Category category,
        String description,
        CoverageType coverageType,
        String city,
        String eligibilityCriteria,
        String accessInstructions,
        String phone,
        String whatsapp,
        String email,
        String website
) {
}
