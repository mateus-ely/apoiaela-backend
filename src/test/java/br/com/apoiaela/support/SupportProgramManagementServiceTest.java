package br.com.apoiaela.support;

import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.dto.SupportProgramRequestDTO;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupportProgramManagementServiceTest {

    @Mock
    private SupportProgramRepository repository;
    @InjectMocks
    private SupportProgramService service;

    @Test
    void createsSupportProgramWithoutMixingItIntoOfferTypes() {
        when(repository.save(any(SupportProgram.class))).thenAnswer(invocation -> {
            SupportProgram program = invocation.getArgument(0);
            program.setId(14L);
            return program;
        });

        var created = service.create(request("Canoas", "https://support.example.org"));

        assertEquals(14L, created.id());
        assertEquals(SupportType.FREE_PROGRAM, created.type());
        assertEquals(Category.LEGAL, created.category());
        verify(repository).save(argThat(program -> program.isActive()
                && program.getType() == SupportType.FREE_PROGRAM));
    }

    @Test
    void municipalSupportRequiresCityAndAtLeastOneContactChannel() {
        var missingCity = assertThrows(ResponseStatusException.class,
                () -> service.create(request(null, "https://support.example.org")));
        assertEquals(HttpStatus.BAD_REQUEST, missingCity.getStatusCode());

        var missingContact = assertThrows(ResponseStatusException.class,
                () -> service.create(request("Canoas", null)));
        assertEquals(HttpStatus.BAD_REQUEST, missingContact.getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void deactivatesExistingProgramAndReturnsNotFoundForMissingProgram() {
        SupportProgram program = new SupportProgram();
        program.setId(14L);
        program.setActive(true);
        when(repository.findById(14L)).thenReturn(Optional.of(program));

        service.deactivate(14L);
        assertFalse(program.isActive());
        verify(repository).save(program);

        when(repository.findById(99L)).thenReturn(Optional.empty());
        var exception = assertThrows(ResponseStatusException.class, () -> service.deactivate(99L));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    private SupportProgramRequestDTO request(String city, String website) {
        return new SupportProgramRequestDTO(
                "Free legal aid", "Example institution", SupportType.FREE_PROGRAM, Category.LEGAL,
                "Free legal assistance", CoverageType.MUNICIPAL, city, "Eligibility criteria",
                "Access instructions", null, null, null, website
        );
    }
}
