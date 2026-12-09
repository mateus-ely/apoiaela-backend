package br.com.apoiaela.moderation;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountRepository;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.moderation.dto.ReviewDecisionRequest;
import br.com.apoiaela.moderation.enums.ReviewDecision;
import br.com.apoiaela.offers.Offer;
import br.com.apoiaela.offers.OfferRepository;
import br.com.apoiaela.offers.OfferVersion;
import br.com.apoiaela.offers.OfferVersionRepository;
import br.com.apoiaela.offers.enums.Modality;
import br.com.apoiaela.offers.enums.OfferStatus;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.shared.enums.ContactType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private OfferRepository offerRepository;
    @Mock
    private OfferVersionRepository versionRepository;
    @Mock
    private AccountRepository accountRepository;
    @InjectMocks
    private ReviewService service;

    @Test
    void approvalPublishesSubmittedVersionAndRecordsReviewer() {
        Account admin = account(3L, AccountType.ADMIN);
        Offer offer = offer();
        OfferVersion version = version(offer);
        when(accountRepository.findById(3L)).thenReturn(Optional.of(admin));
        when(versionRepository.findById(12L)).thenReturn(Optional.of(version));
        when(versionRepository.save(any(OfferVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(offerRepository.save(any(Offer.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
            Review review = invocation.getArgument(0);
            review.setId(23L);
            return review;
        });

        var result = service.decide(12L, new ReviewDecisionRequest(ReviewDecision.APPROVED, null), 3L);

        assertEquals(OfferStatus.APPROVED, result.status());
        assertEquals(ReviewDecision.APPROVED, result.decision());
        assertSame(version, offer.getPublishedVersion());
        assertTrue(offer.getActive());
        assertFalse(offer.getHideDuringReview());
        assertEquals(OfferStatus.APPROVED, version.getStatus());
        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewRepository).save(captor.capture());
        assertEquals(admin, captor.getValue().getReviewer());
        assertEquals(version, captor.getValue().getVersion());
    }

    @Test
    void approvalDoesNotReactivateAnOfferDeactivatedByItsOwner() {
        Account admin = account(3L, AccountType.ADMIN);
        Offer offer = offer();
        offer.setActive(false);
        OfferVersion version = version(offer);
        when(accountRepository.findById(3L)).thenReturn(Optional.of(admin));
        when(versionRepository.findById(12L)).thenReturn(Optional.of(version));
        when(versionRepository.save(any(OfferVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(offerRepository.save(any(Offer.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
            Review review = invocation.getArgument(0);
            review.setId(25L);
            return review;
        });

        service.decide(12L, new ReviewDecisionRequest(ReviewDecision.APPROVED, null), 3L);

        assertFalse(offer.getActive());
        assertSame(version, offer.getPublishedVersion());
    }

    @Test
    void returnForCorrectionRequiresReasonAndKeepsRejectedVersionUnpublished() {
        var noReason = assertThrows(ResponseStatusException.class,
                () -> service.decide(12L, new ReviewDecisionRequest(ReviewDecision.CHANGES_REQUESTED, "  "), 3L));
        assertEquals(HttpStatus.BAD_REQUEST, noReason.getStatusCode());
        verifyNoInteractions(accountRepository, versionRepository, offerRepository, reviewRepository);
    }

    @Test
    void correctionDecisionRecordsFeedbackAndDoesNotPublishReturnedVersion() {
        Account admin = account(3L, AccountType.ADMIN);
        Offer offer = offer();
        offer.setHideDuringReview(true);
        OfferVersion version = version(offer);
        when(accountRepository.findById(3L)).thenReturn(Optional.of(admin));
        when(versionRepository.findById(12L)).thenReturn(Optional.of(version));
        when(versionRepository.save(any(OfferVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(offerRepository.save(any(Offer.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
            Review review = invocation.getArgument(0);
            review.setId(24L);
            return review;
        });

        var result = service.decide(12L,
                new ReviewDecisionRequest(ReviewDecision.CHANGES_REQUESTED, "Complete os requisitos"), 3L);

        assertEquals(OfferStatus.CHANGES_REQUESTED, result.status());
        assertEquals("Complete os requisitos", result.feedback());
        assertEquals(OfferStatus.CHANGES_REQUESTED, version.getStatus());
        assertNull(offer.getPublishedVersion());
        assertFalse(offer.getHideDuringReview());
    }

    @Test
    void rejectsNonAdminAndAlreadyReviewedVersions() {
        when(accountRepository.findById(4L)).thenReturn(Optional.of(account(4L, AccountType.PROFESSIONAL)));
        var forbidden = assertThrows(ResponseStatusException.class,
                () -> service.decide(12L, new ReviewDecisionRequest(ReviewDecision.APPROVED, null), 4L));
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());
        verifyNoInteractions(versionRepository, offerRepository, reviewRepository);

        when(accountRepository.findById(3L)).thenReturn(Optional.of(account(3L, AccountType.ADMIN)));
        OfferVersion reviewed = version(offer());
        reviewed.setStatus(OfferStatus.APPROVED);
        when(versionRepository.findById(12L)).thenReturn(Optional.of(reviewed));
        var conflict = assertThrows(ResponseStatusException.class,
                () -> service.decide(12L, new ReviewDecisionRequest(ReviewDecision.APPROVED, null), 3L));
        assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());
        verifyNoInteractions(offerRepository, reviewRepository);
    }

    private Account account(Long id, AccountType type) {
        Account account = new Account();
        account.setId(id);
        account.setName("Reviewer");
        account.setEmail("reviewer@example.org");
        account.setPasswordHash("hash");
        account.setAccountType(type);
        account.setActive(true);
        return account;
    }

    private Offer offer() {
        Offer offer = new Offer();
        offer.setId(8L);
        offer.setAccount(account(7L, AccountType.NGO));
        offer.setOfferType(OfferType.SERVICE);
        offer.setActive(true);
        offer.setHideDuringReview(false);
        return offer;
    }

    private OfferVersion version(Offer offer) {
        OfferVersion version = new OfferVersion();
        version.setId(12L);
        version.setOffer(offer);
        version.setCategory(Category.LEGAL);
        version.setTitle("Legal services");
        version.setDescription("Description");
        version.setCity("Canoas");
        version.setState("RS");
        version.setModality(Modality.IN_PERSON);
        version.setContactType(ContactType.EMAIL);
        version.setContactValue("contact@example.org");
        version.setStatus(OfferStatus.PENDING);
        version.setVersionNumber(1);
        return version;
    }
}
