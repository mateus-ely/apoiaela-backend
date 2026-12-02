
package br.com.apoiaela.support;

import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.dto.SupportProgramResponseDTO;
import br.com.apoiaela.support.dto.SupportProgramSummaryDTO;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupportProgramServiceTest {

    @Mock
    private SupportProgramRepository repository;

    @InjectMocks
    private SupportProgramService service;

    private SupportProgram program;

    @BeforeEach
    void setUp() {
        program = new SupportProgram();

        program.setTitle("Free legal assistance");
        program.setInstitution("Example institution");
        program.setType(SupportType.FREE_PROGRAM);
        program.setCategory(Category.LEGAL);
        program.setDescription("Free legal assistance for women");
        program.setCoverageType(CoverageType.MUNICIPAL);
        program.setCity("Canoas");
        program.setEligibilityCriteria("Women over 18");
        program.setAccessInstructions("Contact the institution");
        program.setPhone("51999999999");
        program.setEmail("contact@example.org");
        program.setActive(true);
    }

    @Test
    @DisplayName("CT01 - Should list support programs without filters")
    void shouldListProgramsWithoutFilters() {

        when(repository.findActiveWithFilters(
                null,
                null,
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        )).thenReturn(List.of(program));

        List<SupportProgramSummaryDTO> result =
                service.findAll(null, null);

        assertEquals(1, result.size());
        assertEquals(program.getTitle(), result.get(0).title());
        assertEquals(Category.LEGAL, result.get(0).category());

        verify(repository).findActiveWithFilters(
                null,
                null,
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        );
    }

    @Test
    @DisplayName("CT02 - Should filter programs by category")
    void shouldFilterByCategory() {

        when(repository.findActiveWithFilters(
                Category.LEGAL,
                null,
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        )).thenReturn(List.of(program));

        List<SupportProgramSummaryDTO> result =
                service.findAll(Category.LEGAL, null);

        assertEquals(1, result.size());
        assertEquals(Category.LEGAL, result.get(0).category());

        verify(repository).findActiveWithFilters(
                Category.LEGAL,
                null,
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        );
    }

    @Test
    @DisplayName("CT03 - Should filter programs by city")
    void shouldFilterByCity() {

        when(repository.findActiveWithFilters(
                null,
                "Canoas",
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        )).thenReturn(List.of(program));

        List<SupportProgramSummaryDTO> result =
                service.findAll(null, "Canoas");

        assertEquals(1, result.size());
        assertEquals("Canoas", result.get(0).city());

        verify(repository).findActiveWithFilters(
                null,
                "Canoas",
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        );
    }

    @Test
    @DisplayName("CT04 - Should filter programs by category and city")
    void shouldFilterByCategoryAndCity() {

        when(repository.findActiveWithFilters(
                Category.LEGAL,
                "Canoas",
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        )).thenReturn(List.of(program));

        List<SupportProgramSummaryDTO> result =
                service.findAll(Category.LEGAL, "Canoas");

        assertEquals(1, result.size());
        assertEquals(Category.LEGAL, result.get(0).category());
        assertEquals("Canoas", result.get(0).city());

        verify(repository).findActiveWithFilters(
                Category.LEGAL,
                "Canoas",
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        );
    }

    @Test
    @DisplayName("CT05 - Should ignore blank city filter")
    void shouldIgnoreBlankCity() {

        when(repository.findActiveWithFilters(
                null,
                null,
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        )).thenReturn(List.of(program));

        service.findAll(null, "   ");

        verify(repository).findActiveWithFilters(
                null,
                null,
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        );
    }

    @Test
    @DisplayName("CT06 - Should remove extra spaces from city")
    void shouldNormalizeCity() {

        when(repository.findActiveWithFilters(
                null,
                "Canoas",
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        )).thenReturn(List.of(program));

        service.findAll(null, "  Canoas  ");

        verify(repository).findActiveWithFilters(
                null,
                "Canoas",
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        );
    }

    @Test
    @DisplayName("CT07 - Should return empty list when no programs are found")
    void shouldReturnEmptyList() {

        when(repository.findActiveWithFilters(
                Category.PSYCHOLOGICAL,
                "Canoas",
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        )).thenReturn(List.of());

        List<SupportProgramSummaryDTO> result =
                service.findAll(Category.PSYCHOLOGICAL, "Canoas");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("CT08 - Should return support program details")
    void shouldReturnProgramDetails() {

        when(repository.findByIdAndActiveTrue(1L))
                .thenReturn(Optional.of(program));

        SupportProgramResponseDTO result =
                service.findById(1L);

        assertEquals(program.getTitle(), result.title());
        assertEquals(program.getInstitution(), result.institution());
        assertEquals(program.getDescription(), result.description());
        assertEquals(program.getCategory(), result.category());
        assertEquals(program.getType(), result.type());
        assertEquals(program.getCoverageType(), result.coverageType());
        assertEquals(program.getCity(), result.city());
        assertEquals(program.getEligibilityCriteria(),
                result.eligibilityCriteria());
        assertEquals(program.getAccessInstructions(),
                result.accessInstructions());
        assertEquals(program.getPhone(), result.phone());
        assertEquals(program.getEmail(), result.email());

        verify(repository).findByIdAndActiveTrue(1L);
    }

    @Test
    @DisplayName("CT09 - Should throw 404 when program does not exist")
    void shouldThrowExceptionWhenProgramNotFound() {

        when(repository.findByIdAndActiveTrue(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findById(999L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Support program not found", exception.getReason());
    }

    @Test
    @DisplayName("CT10 - Should throw 404 when program is inactive")
    void shouldThrowExceptionWhenProgramIsInactive() {

        when(repository.findByIdAndActiveTrue(2L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findById(2L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
