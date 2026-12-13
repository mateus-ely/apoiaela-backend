package br.com.apoiaela.moderation;

import br.com.apoiaela.accounts.AccountPrincipal;
import br.com.apoiaela.moderation.dto.PendingReviewDTO;
import br.com.apoiaela.moderation.dto.ReviewDecisionRequest;
import br.com.apoiaela.moderation.dto.ReviewResultDTO;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/reviews")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @GetMapping("/pending")
    public List<PendingReviewDTO> findPending() {
        return service.findPending();
    }

    @PostMapping("/{versionId}")
    public ReviewResultDTO decide(
            @PathVariable Long versionId,
            @Valid @RequestBody ReviewDecisionRequest request,
            @AuthenticationPrincipal AccountPrincipal principal
    ) {
        return service.decide(versionId, request, principal.getId());
    }
}
