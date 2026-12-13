package br.com.apoiaela.moderation;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountRepository;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.moderation.dto.PendingReviewDTO;
import br.com.apoiaela.moderation.dto.ReviewDecisionRequest;
import br.com.apoiaela.moderation.dto.ReviewResultDTO;
import br.com.apoiaela.moderation.enums.ReviewDecision;
import br.com.apoiaela.offers.Offer;
import br.com.apoiaela.offers.OfferRepository;
import br.com.apoiaela.offers.OfferVersion;
import br.com.apoiaela.offers.OfferVersionRepository;
import br.com.apoiaela.offers.dto.OfferResponseDTO;
import br.com.apoiaela.offers.enums.OfferStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OfferRepository offerRepository;
    private final OfferVersionRepository versionRepository;
    private final AccountRepository accountRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            OfferRepository offerRepository,
            OfferVersionRepository versionRepository,
            AccountRepository accountRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.offerRepository = offerRepository;
        this.versionRepository = versionRepository;
        this.accountRepository = accountRepository;
    }

    public List<PendingReviewDTO> findPending() {
        return versionRepository.findVersionsForReview(OfferStatus.PENDING)
                .stream()
                .map(this::toPendingDTO)
                .toList();
    }

    @Transactional
    public ReviewResultDTO decide(Long versionId, ReviewDecisionRequest request, Long reviewerId) {
        if (request.decision() == ReviewDecision.CHANGES_REQUESTED
                && (request.feedback() == null || request.feedback().isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A reason is required when returning an offer for correction"
            );
        }

        Account reviewer = accountRepository.findById(reviewerId)
                .filter(account -> Boolean.TRUE.equals(account.getActive()))
                .filter(account -> account.getAccountType() == AccountType.ADMIN)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required"));

        OfferVersion version = versionRepository.findById(versionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offer version not found"));
        if (version.getStatus() != OfferStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Offer version is no longer pending");
        }

        Offer offer = version.getOffer();
        String feedback = request.feedback() == null || request.feedback().isBlank()
                ? null : request.feedback().strip();
        OfferStatus newStatus;
        if (request.decision() == ReviewDecision.APPROVED) {
            version.setStatus(OfferStatus.APPROVED);
            offer.setPublishedVersion(version);
            newStatus = OfferStatus.APPROVED;
        } else {
            version.setStatus(OfferStatus.CHANGES_REQUESTED);
            newStatus = OfferStatus.CHANGES_REQUESTED;
        }

        offer.setHideDuringReview(false);
        versionRepository.save(version);
        offerRepository.save(offer);

        Review review = new Review();
        review.setVersion(version);
        review.setReviewer(reviewer);
        review.setDecision(request.decision());
        review.setFeedback(feedback);
        review.setReviewedAt(LocalDateTime.now());
        review = reviewRepository.save(review);

        return new ReviewResultDTO(
                review.getId(), offer.getId(), version.getId(),
                review.getDecision(), newStatus, review.getFeedback()
        );
    }

    private PendingReviewDTO toPendingDTO(OfferVersion version) {
        Offer offer = version.getOffer();
        String providerName = offer.getAccount().getOrganizationName();
        if (providerName == null || providerName.isBlank()) {
            providerName = offer.getAccount().getName();
        }
        OfferResponseDTO details = new OfferResponseDTO(
                offer.getId(), offer.getOfferType(), version.getCategory(), version.getTitle(),
                version.getDescription(), providerName, version.getCity(), version.getState(),
                version.getModality(), version.getProfessionalRegistration(), version.getRequirements(),
                version.getAttendanceCriteria(), version.getContactType(), version.getContactValue()
        );
        return new PendingReviewDTO(
                version.getId(), offer.getId(), version.getVersionNumber(), version.getSubmittedAt(), details
        );
    }
}
