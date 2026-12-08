
package br.com.apoiaela.support;

import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.dto.SupportProgramRequestDTO;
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

    @Transactional
    public SupportProgramResponseDTO create(SupportProgramRequestDTO request) {
        validateRequest(request);
        SupportProgram program = new SupportProgram();
        apply(request, program);
        program.setActive(true);
        return toResponseDTO(repository.save(program));
    }

    @Transactional
    public SupportProgramResponseDTO update(Long id, SupportProgramRequestDTO request) {
        validateRequest(request);
        SupportProgram program = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Support program not found"
                ));
        apply(request, program);
        return toResponseDTO(repository.save(program));
    }

    @Transactional
    public void deactivate(Long id) {
        SupportProgram program = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Support program not found"
                ));
        program.setActive(false);
        repository.save(program);
    }

    private void validateRequest(SupportProgramRequestDTO request) {
        if (request.coverageType() == CoverageType.MUNICIPAL
                && (request.city() == null || request.city().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Municipal programs must have a city");
        }
        if (isBlank(request.phone()) && isBlank(request.whatsapp())
                && isBlank(request.email()) && isBlank(request.website())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one contact channel is required");
        }
    }

    private void apply(SupportProgramRequestDTO request, SupportProgram program) {
        program.setTitle(request.title().strip());
        program.setInstitution(request.institution().strip());
        program.setType(request.type());
        program.setCategory(request.category());
        program.setDescription(request.description().strip());
        program.setCoverageType(request.coverageType());
        program.setCity(normalizeCity(request.city()));
        program.setEligibilityCriteria(request.eligibilityCriteria().strip());
        program.setAccessInstructions(request.accessInstructions().strip());
        program.setPhone(normalizeOptional(request.phone()));
        program.setWhatsapp(normalizeOptional(request.whatsapp()));
        program.setEmail(normalizeOptional(request.email()));
        program.setWebsite(normalizeOptional(request.website()));
    }

    private String normalizeCity(String city) {
        if (city == null || city.isBlank()) {
            return null;
        }

        return city.strip();
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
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
