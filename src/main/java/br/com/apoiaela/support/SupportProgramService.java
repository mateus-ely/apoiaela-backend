
package br.com.apoiaela.support;

import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.dto.SupportProgramResponseDTO;
import br.com.apoiaela.support.dto.SupportProgramSummaryDTO;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SupportProgramService {

    private final SupportProgramRepository repository;

    public SupportProgramService(SupportProgramRepository repository) {
        this.repository = repository;
    }

    public List<SupportProgramSummaryDTO> findAll(
            Category category,
            String city
    ) {
        String normalizedCity = normalizeCity(city);

        return repository.findActiveWithFilters(
                        category,
                        normalizedCity,
                        CoverageType.NATIONAL,
                        SupportType.OFFICIAL_CHANNEL
                )
                .stream()
                .map(this::toSummaryDTO)
                .toList();
    }

    public SupportProgramResponseDTO findById(Long id) {
        SupportProgram program = repository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Support program not found"
                ));

        return toResponseDTO(program);
    }

    private String normalizeCity(String city) {
        if (city == null || city.isBlank()) {
            return null;
        }

        return city.strip();
    }

    private SupportProgramSummaryDTO toSummaryDTO(
            SupportProgram program
    ) {
        return new SupportProgramSummaryDTO(
                program.getId(),
                program.getTitle(),
                program.getInstitution(),
                program.getType(),
                program.getCategory(),
                program.getDescription(),
                program.getCoverageType(),
                program.getCity()
        );
    }

    private SupportProgramResponseDTO toResponseDTO(
            SupportProgram program
    ) {
        return new SupportProgramResponseDTO(
                program.getId(),
                program.getTitle(),
                program.getInstitution(),
                program.getType(),
                program.getCategory(),
                program.getDescription(),
                program.getCoverageType(),
                program.getCity(),
                program.getEligibilityCriteria(),
                program.getAccessInstructions(),
                program.getPhone(),
                program.getWhatsapp(),
                program.getEmail(),
                program.getWebsite()
        );
    }
}
