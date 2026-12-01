package br.com.apoiaela;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountType;
import br.com.apoiaela.categories.Category;
import br.com.apoiaela.moderation.Review;
import br.com.apoiaela.moderation.ReviewDecision;
import br.com.apoiaela.offers.Modality;
import br.com.apoiaela.offers.Offer;
import br.com.apoiaela.offers.OfferStatus;
import br.com.apoiaela.offers.OfferType;
import br.com.apoiaela.offers.OfferVersion;
import br.com.apoiaela.shared.enums.CategoryType;
import br.com.apoiaela.support.ContactType;
import br.com.apoiaela.support.CoverageType;
import br.com.apoiaela.support.SupportProgram;
import br.com.apoiaela.support.SupportType;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:apoiaela_context;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class DomainEntityPersistenceTests {

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsEntitiesEnumsAndRelationships() {
        Account account = new Account();
        account.setName("Test professional");
        account.setEmail("professional@example.test");
        account.setPasswordHash("hashed-password");
        account.setAccountType(AccountType.PROFESSIONAL);
        entityManager.persist(account);

        Category category = createCategory();

        Offer offer = new Offer();
        offer.setAccount(account);
        offer.setOfferType(OfferType.SERVICE);
        entityManager.persist(offer);

        OfferVersion version = new OfferVersion();
        version.setOffer(offer);
        version.setCategory(category);
        version.setTitle("Free consultation");
        version.setDescription("A free consultation service");
        version.setModality(Modality.ONLINE);
        version.setContactType(ContactType.WHATSAPP);
        version.setContactValue("+5551999999999");
        version.setStatus(OfferStatus.PENDING);
        version.setVersionNumber(1);
        version.setSubmittedAt(LocalDateTime.now());
        entityManager.persist(version);
        offer.setPublishedVersion(version);

        Review review = new Review();
        review.setVersion(version);
        review.setReviewer(account);
        review.setDecision(ReviewDecision.APPROVED);
        review.setReviewedAt(LocalDateTime.now());
        entityManager.persist(review);

        SupportProgram supportProgram = createSupportProgram(category);
        entityManager.persist(supportProgram);
        entityManager.flush();

        UUID accountId = account.getId();
        UUID categoryId = category.getId();
        UUID offerId = offer.getId();
        UUID versionId = version.getId();
        UUID reviewId = review.getId();
        Long supportProgramId = supportProgram.getId();
        entityManager.clear();

        assertThat(entityManager.find(Account.class, accountId).getAccountType())
                .isEqualTo(AccountType.PROFESSIONAL);
        assertThat(entityManager.find(Category.class, categoryId).getCategoryType())
                .isEqualTo(CategoryType.PSYCHOLOGICAL);
        assertThat(entityManager.find(Offer.class, offerId).getPublishedVersion().getId())
                .isEqualTo(versionId);
        assertThat(entityManager.find(OfferVersion.class, versionId).getCategory().getId())
                .isEqualTo(categoryId);
        assertThat(entityManager.find(Review.class, reviewId).getDecision())
                .isEqualTo(ReviewDecision.APPROVED);

        SupportProgram savedSupportProgram = entityManager.find(SupportProgram.class, supportProgramId);
        assertThat(savedSupportProgram.getType()).isEqualTo(SupportType.FREE_PROGRAM);
        assertThat(savedSupportProgram.getCoverageType()).isEqualTo(CoverageType.MUNICIPAL);
        assertThat(savedSupportProgram.getCategory().getId()).isEqualTo(categoryId);
        assertThat(savedSupportProgram.getCreatedAt()).isNotNull();
        assertThat(savedSupportProgram.getUpdatedAt()).isNotNull();
    }

    @Test
    void refreshesSupportProgramUpdatedAtWhenRecordChanges() {
        SupportProgram supportProgram = createSupportProgram(createCategory());
        entityManager.persist(supportProgram);
        entityManager.flush();

        LocalDateTime oldTimestamp = LocalDateTime.of(2000, 1, 1, 0, 0);
        supportProgram.setUpdatedAt(oldTimestamp);
        supportProgram.setTitle("Updated program");
        entityManager.flush();

        assertThat(supportProgram.getUpdatedAt()).isAfter(oldTimestamp);
    }

    private Category createCategory() {
        Category category = new Category();
        category.setName("Psychological support");
        category.setCategoryType(CategoryType.PSYCHOLOGICAL);
        entityManager.persist(category);
        return category;
    }

    private SupportProgram createSupportProgram(Category category) {
        SupportProgram supportProgram = new SupportProgram();
        supportProgram.setTitle("Free support program");
        supportProgram.setInstitution("Support institution");
        supportProgram.setType(SupportType.FREE_PROGRAM);
        supportProgram.setCategory(category);
        supportProgram.setDescription("Free support for women");
        supportProgram.setCoverageType(CoverageType.MUNICIPAL);
        supportProgram.setCity("Porto Alegre");
        supportProgram.setEligibilityCriteria("Open to residents");
        supportProgram.setAccessInstructions("Contact the institution");
        return supportProgram;
    }
}
