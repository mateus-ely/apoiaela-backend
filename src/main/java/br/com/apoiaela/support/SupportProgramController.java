
package br.com.apoiaela.support;

import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.dto.SupportProgramRequestDTO;
import br.com.apoiaela.support.dto.SupportProgramResponseDTO;
import br.com.apoiaela.support.dto.SupportProgramSummaryDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support")
public class SupportProgramController {

    private final SupportProgramService service;

    public SupportProgramController(SupportProgramService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<SupportProgramSummaryDTO>> findAll(
            @RequestParam(name = "category", required = false) Category category,
            @RequestParam(name = "city", required = false) String city
    ) {
        return ResponseEntity.ok(service.findAll(category, city));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupportProgramResponseDTO> findById(
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<SupportProgramResponseDTO> create(
            @Valid @RequestBody SupportProgramRequestDTO request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public SupportProgramResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody SupportProgramRequestDTO request
    ) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
