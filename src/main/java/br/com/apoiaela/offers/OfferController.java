package br.com.apoiaela.offers;

import br.com.apoiaela.accounts.AccountPrincipal;
import br.com.apoiaela.offers.dto.OfferResponseDTO;
import br.com.apoiaela.offers.dto.OfferSubmissionRequest;
import br.com.apoiaela.offers.dto.OfferSummaryDTO;
import br.com.apoiaela.offers.dto.OwnerOfferDTO;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
public class OfferController {

    private final OfferService service;

    public OfferController(OfferService service) {
        this.service = service;
    }

    @GetMapping
    public List<OfferSummaryDTO> findPublicOffers(
            @RequestParam(required = false) OfferType type,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) String city
    ) {
        return type == OfferType.SERVICE ? List.of() : service.findPublicOffers(OfferType.JOB, category, city);
    }

    @GetMapping("/mine")
    public List<OwnerOfferDTO> findMine(@AuthenticationPrincipal AccountPrincipal principal) {
        return service.findMine(principal.getId());
    }

    @GetMapping("/{id}")
    public OfferResponseDTO findPublicById(@PathVariable Long id) {
        return service.findPublicJobById(id);
    }

    @GetMapping("/services/{id}")
    public OfferResponseDTO findPublicServiceById(@PathVariable Long id) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/jobs/{id}")
    public OfferResponseDTO findPublicJobById(@PathVariable Long id) {
        return service.findPublicJobById(id);
    }

    @PostMapping
    public ResponseEntity<OwnerOfferDTO> submit(
            @Valid @RequestBody OfferSubmissionRequest request,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        requireJob(request);
        OwnerOfferDTO created = service.submit(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public OwnerOfferDTO edit(
            @PathVariable Long id,
            @Valid @RequestBody OfferSubmissionRequest request,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        requireJob(request);
        return service.edit(id, request, principal.getId());
    }

    private static void requireJob(OfferSubmissionRequest request) {
        if (request.offerType() != OfferType.JOB) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service publication is unavailable");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        service.deactivate(id, principal.getId());
        return ResponseEntity.noContent().build();
    }
}
