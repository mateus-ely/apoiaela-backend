package br.com.apoiaela.offers;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountRepository;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.offers.enums.Modality;
import br.com.apoiaela.offers.enums.OfferStatus;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.shared.enums.ContactType;
import br.com.apoiaela.support.SupportProgram;
import br.com.apoiaela.support.SupportProgramRepository;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:offer-repository;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "spring.flyway.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OfferRepositoryTest {

    @Autowired
    private OfferRepository offerRepository;
    @Autowired
    private OfferVersionRepository versionRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private SupportProgramRepository supportRepository;
    @Autowired
    private TestEntityManager entityManager;

    @Test
    void publicCatalogExposesOnlyApprovedActiveVisibleOffersAndRemainsSeparateFromSupport() {
        Account professional = account(AccountType.PROFESSIONAL, "Ana");
        Account company = account(AccountType.COMPANY, "Empresa");
        Offer service = offer(professional, OfferType.SERVICE, "Apoio jurídico", "Canoas", "RS",
                OfferStatus.APPROVED, true, false);
        Offer job = offer(company, OfferType.JOB, "Vaga remota", null, null,
                OfferStatus.APPROVED, true, false, Modality.REMOTE);
        offer(professional, OfferType.SERVICE, "Pendente", "Canoas", "RS",
                OfferStatus.PENDING, true, false);
        offer(professional, OfferType.SERVICE, "Oculta", "Canoas", "RS",
                OfferStatus.APPROVED, true, true);
        offer(professional, OfferType.SERVICE, "Inativa", "Canoas", "RS",
                OfferStatus.APPROVED, false, false);
        SupportProgram support = new SupportProgram();
        support.setTitle("Canal oficial");
        support.setInstitution("Órgão público");
        support.setType(SupportType.OFFICIAL_CHANNEL);
        support.setCategory(Category.LEGAL);
        support.setDescription("Descrição");
        support.setCoverageType(CoverageType.NATIONAL);
        support.setEligibilityCriteria("Livre acesso");
        support.setAccessInstructions("Acesse o site");
        support.setWebsite("https://example.org");
        support.setActive(true);
        supportRepository.saveAndFlush(support);
        entityManager.flush();

        List<Offer> results = offerRepository.findPublicOffers(
                null, null, null, OfferStatus.APPROVED
        );
        assertEquals(List.of("Apoio jurídico", "Vaga remota"),
                results.stream().map(offer -> offer.getPublishedVersion().getTitle()).toList());

        List<Offer> filtered = offerRepository.findPublicOffers(
                OfferType.SERVICE, Category.LEGAL, "canoas", OfferStatus.APPROVED
        );
        assertEquals(List.of("Apoio jurídico"),
                filtered.stream().map(offer -> offer.getPublishedVersion().getTitle()).toList());
        assertTrue(offerRepository.findPublicById(
                service.getId(), OfferType.SERVICE, OfferStatus.APPROVED).isPresent());
        assertTrue(offerRepository.findPublicById(
                job.getId(), OfferType.SERVICE, OfferStatus.APPROVED).isEmpty());
        assertTrue(offerRepository.findPublicById(
                job.getId(), OfferType.JOB, OfferStatus.APPROVED).isPresent());
        assertEquals(List.of("Pendente"), versionRepository.findVersionsForReview(OfferStatus.PENDING)
                .stream().map(OfferVersion::getTitle).toList());
    }

    @Test
    void missingOrHiddenPublicOfferIsNotReturnedByDetailLookup() {
        Account professional = account(AccountType.PROFESSIONAL, "Ana");
        Offer hidden = offer(professional, OfferType.SERVICE, "Oculta", "Canoas", "RS",
                OfferStatus.APPROVED, true, true);

        assertTrue(offerRepository.findPublicById(
                hidden.getId(), OfferType.SERVICE, OfferStatus.APPROVED).isEmpty());
        assertTrue(offerRepository.findPublicById(
                999L, OfferType.SERVICE, OfferStatus.APPROVED).isEmpty());
    }

    private Account account(AccountType type, String name) {
        Account account = new Account();
        account.setName(name);
        account.setEmail(name.toLowerCase().replace(" ", "") + "@example.org");
        account.setPasswordHash("hash");
        account.setAccountType(type);
        account.setActive(true);
        return accountRepository.saveAndFlush(account);
    }

    private Offer offer(
            Account account,
            OfferType type,
            String title,
            String city,
            String state,
            OfferStatus status,
            boolean active,
            boolean hidden
    ) {
        return offer(account, type, title, city, state, status, active, hidden, Modality.IN_PERSON);
    }

    private Offer offer(
            Account account,
            OfferType type,
            String title,
            String city,
            String state,
            OfferStatus status,
            boolean active,
            boolean hidden,
            Modality modality
    ) {
        Offer offer = new Offer();
        offer.setAccount(account);
        offer.setOfferType(type);
        offer.setActive(active);
        offer.setHideDuringReview(hidden);
        offer = offerRepository.saveAndFlush(offer);

        OfferVersion version = new OfferVersion();
        version.setOffer(offer);
        version.setCategory(type == OfferType.JOB ? Category.EMPLOYMENT : Category.LEGAL);
        version.setTitle(title);
        version.setDescription("Description");
        version.setCity(city);
        version.setState(state);
        version.setModality(modality);
        version.setContactType(type == OfferType.JOB ? ContactType.EMAIL : ContactType.WHATSAPP);
        version.setContactValue(type == OfferType.JOB ? "jobs@example.org" : "+5551999999999");
        version.setStatus(status);
        version.setVersionNumber(1);
        version.setSubmittedAt(java.time.LocalDateTime.now());
        version = entityManager.persistFlushFind(version);
        offer.setPublishedVersion(status == OfferStatus.APPROVED ? version : null);
        return offerRepository.saveAndFlush(offer);
    }
}
