package br.com.apoiaela.moderation;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountRepository;
import br.com.apoiaela.accounts.enums.AccountType;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:review-repository;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "spring.flyway.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ReviewRepositoryTest {

    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private OfferRepository offerRepository;
    @Autowired
    private OfferVersionRepository versionRepository;

    @Test
    void reviewStoresDecisionReasonAndReviewerForSubmittedVersion() {
        Account owner = saveAccount(AccountType.NGO, "owner@example.org");
        Account admin = saveAccount(AccountType.ADMIN, "admin@example.org");
        Offer offer = new Offer();
        offer.setAccount(owner);
        offer.setOfferType(OfferType.SERVICE);
        offer.setActive(true);
        offer.setHideDuringReview(false);
        offer = offerRepository.saveAndFlush(offer);

        OfferVersion version = new OfferVersion();
        version.setOffer(offer);
        version.setCategory(Category.LEGAL);
        version.setTitle("Legal aid");
        version.setDescription("Description");
        version.setCity("Canoas");
        version.setState("RS");
        version.setModality(Modality.IN_PERSON);
        version.setContactType(ContactType.WHATSAPP);
        version.setContactValue("+5551999999999");
        version.setStatus(OfferStatus.CHANGES_REQUESTED);
        version.setVersionNumber(1);
        version.setSubmittedAt(LocalDateTime.now());
        version = versionRepository.saveAndFlush(version);

        Review review = new Review();
        review.setVersion(version);
        review.setReviewer(admin);
        review.setDecision(ReviewDecision.CHANGES_REQUESTED);
        review.setFeedback("Add service conditions");
        review.setReviewedAt(LocalDateTime.now());
        reviewRepository.saveAndFlush(review);

        var saved = reviewRepository.findByVersion_IdOrderByReviewedAtDesc(version.getId());
        assertEquals(1, saved.size());
        assertEquals("Add service conditions", saved.get(0).getFeedback());
        assertEquals("admin@example.org", saved.get(0).getReviewer().getEmail());
        assertEquals(ReviewDecision.CHANGES_REQUESTED, saved.get(0).getDecision());
    }

    private Account saveAccount(AccountType type, String email) {
        Account account = new Account();
        account.setName(type.name());
        account.setEmail(email);
        account.setPasswordHash("hash");
        account.setAccountType(type);
        account.setActive(true);
        return accountRepository.saveAndFlush(account);
    }
}
