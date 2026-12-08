package br.com.apoiaela.offers;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountPrincipal;
import br.com.apoiaela.accounts.AccountRepository;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.offers.dto.OfferSubmissionRequest;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

    @Mock
    private OfferRepository offerRepository;
    @Mock
    private OfferVersionRepository versionRepository;
    @Mock
    private AccountRepository accountRepository;
    @InjectMocks
    private OfferService service;

    @Test
    void newServiceIsSavedAsPendingAndKeepsServiceTypeSeparate() {
        Account account = account(AccountType.PROFESSIONAL);
        when(accountRepository.findById(7L)).thenReturn(Optional.of(account));
        when(offerRepository.save(any(Offer.class))).thenAnswer(invocation -> {
            Offer offer = invocation.getArgument(0);
            offer.setId(21L);
            return offer;
        });
        when(versionRepository.save(any(OfferVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var created = service.submit(serviceRequest(OfferType.SERVICE), new AccountPrincipal(account));

        assertEquals(21L, created.id());
        assertEquals(OfferType.SERVICE, created.offerType());
        assertEquals(OfferStatus.PENDING, created.status());
        assertEquals(1, created.versionNumber());
        ArgumentCaptor<OfferVersion> versionCaptor = ArgumentCaptor.forClass(OfferVersion.class);
        verify(versionRepository).save(versionCaptor.capture());
        assertEquals(OfferType.SERVICE, versionCaptor.getValue().getOffer().getOfferType());
        assertEquals("WA", versionCaptor.getValue().getState());
    }

    @Test
    void companyCannotSubmitService() {
        Account company = account(AccountType.COMPANY);
        when(accountRepository.findById(7L)).thenReturn(Optional.of(company));

        var exception = assertThrows(ResponseStatusException.class,
                () -> service.submit(serviceRequest(OfferType.SERVICE), new AccountPrincipal(company)));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verifyNoInteractions(offerRepository, versionRepository);
    }

    @Test
    void companyCanSubmitJobVacancy() {
        Account company = account(AccountType.COMPANY);
        when(accountRepository.findById(7L)).thenReturn(Optional.of(company));
        when(offerRepository.save(any(Offer.class))).thenAnswer(invocation -> {
            Offer offer = invocation.getArgument(0);
            offer.setId(23L);
            return offer;
        });
        when(versionRepository.save(any(OfferVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var created = service.submit(serviceRequest(OfferType.JOB), new AccountPrincipal(company));

        assertEquals(23L, created.id());
        assertEquals(OfferType.JOB, created.offerType());
        assertEquals(OfferStatus.PENDING, created.status());
    }

    @Test
    void adminCannotSubmitAnOfferThroughTheOfferService() {
        Account admin = account(AccountType.ADMIN);
        when(accountRepository.findById(7L)).thenReturn(Optional.of(admin));

        var exception = assertThrows(ResponseStatusException.class,
                () -> service.submit(serviceRequest(OfferType.SERVICE), new AccountPrincipal(admin)));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verifyNoInteractions(offerRepository, versionRepository);
    }

    @Test
    void jobRequiresCompanyRequirementsAndExternalApplicationChannel() {
        Account company = account(AccountType.COMPANY);
        when(accountRepository.findById(7L)).thenReturn(Optional.of(company));

        OfferSubmissionRequest invalid = new OfferSubmissionRequest(
                OfferType.JOB, Category.EMPLOYMENT, "Role", "Description", "Canoas", "rs",
                Modality.IN_PERSON, null, "Requirements", null,
                ContactType.WHATSAPP, "+5551999999999", false
        );
        var exception = assertThrows(ResponseStatusException.class,
                () -> service.submit(invalid, new AccountPrincipal(company)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(offerRepository, versionRepository);
    }

    @Test
    void remoteOfferMayOmitCityAndState() {
        Account account = account(AccountType.NGO);
        when(accountRepository.findById(7L)).thenReturn(Optional.of(account));
        when(offerRepository.save(any(Offer.class))).thenAnswer(invocation -> {
            Offer offer = invocation.getArgument(0);
            offer.setId(22L);
            return offer;
        });
        when(versionRepository.save(any(OfferVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OfferSubmissionRequest remote = new OfferSubmissionRequest(
                OfferType.SERVICE, Category.LEGAL, "Remote help", "Description", null, null,
                Modality.REMOTE, null, null, null, ContactType.EMAIL, "contact@example.org", false
        );
        var created = service.submit(remote, new AccountPrincipal(account));

        assertEquals(OfferStatus.PENDING, created.status());
        ArgumentCaptor<OfferVersion> versionCaptor = ArgumentCaptor.forClass(OfferVersion.class);
        verify(versionRepository).save(versionCaptor.capture());
        assertNull(versionCaptor.getValue().getCity());
        assertNull(versionCaptor.getValue().getState());
    }

    @Test
    void editIsOwnerScopedAndCanHidePublishedVersionWhileReviewing() {
        Account account = account(AccountType.NGO);
        Offer offer = new Offer();
        offer.setId(30L);
        offer.setAccount(account);
        offer.setOfferType(OfferType.SERVICE);
        offer.setActive(true);
        when(offerRepository.findById(30L)).thenReturn(Optional.of(offer));
        when(versionRepository.findByOffer_IdAndStatus(30L, OfferStatus.PENDING)).thenReturn(List.of());
        OfferVersion old = new OfferVersion();
        old.setVersionNumber(2);
        when(versionRepository.findTopByOffer_IdOrderByVersionNumberDesc(30L)).thenReturn(Optional.of(old));
        when(offerRepository.save(any(Offer.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(versionRepository.save(any(OfferVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OfferSubmissionRequest edit = new OfferSubmissionRequest(
                OfferType.SERVICE, Category.LEGAL, "Updated", "Description", "Canoas", "RS",
                Modality.IN_PERSON, null, null, null, ContactType.EMAIL, "contact@example.org", true
        );
        var response = service.edit(30L, edit, 7L);

        assertTrue(response.hideDuringReview());
        assertEquals(3, response.versionNumber());
        assertTrue(offer.getHideDuringReview());
    }

    @Test
    void editDoesNotAllowAnotherAccountToChangeAnOffer() {
        Account owner = account(AccountType.NGO);
        owner.setId(8L);
        Offer offer = new Offer();
        offer.setId(31L);
        offer.setAccount(owner);
        offer.setOfferType(OfferType.SERVICE);
        offer.setActive(true);
        when(offerRepository.findById(31L)).thenReturn(Optional.of(offer));

        var exception = assertThrows(ResponseStatusException.class,
                () -> service.edit(31L, serviceRequest(OfferType.SERVICE), 7L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(offerRepository, never()).save(any());
        verifyNoInteractions(versionRepository);
    }

    @Test
    void deactivateDoesNotAllowAnotherAccountToChangeOfferOwnershipOrStatus() {
        Account owner = account(AccountType.COMPANY);
        owner.setId(8L);
        Offer offer = new Offer();
        offer.setId(32L);
        offer.setAccount(owner);
        offer.setOfferType(OfferType.JOB);
        offer.setActive(true);
        when(offerRepository.findById(32L)).thenReturn(Optional.of(offer));

        var exception = assertThrows(ResponseStatusException.class,
                () -> service.deactivate(32L, 7L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(offer.getActive());
        verify(offerRepository, never()).save(any());
    }

    @Test
    void pendingVersionPreventsASecondConcurrentEdit() {
        Account account = account(AccountType.NGO);
        Offer offer = new Offer();
        offer.setId(30L);
        offer.setAccount(account);
        offer.setOfferType(OfferType.SERVICE);
        offer.setActive(true);
        when(offerRepository.findById(30L)).thenReturn(Optional.of(offer));
        when(versionRepository.findByOffer_IdAndStatus(30L, OfferStatus.PENDING))
                .thenReturn(List.of(new OfferVersion()));

        var exception = assertThrows(ResponseStatusException.class,
                () -> service.edit(30L, serviceRequest(OfferType.SERVICE), 7L));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void emptyPublicCatalogReturnsEmptyListAndHiddenOfferIsNotFound() {
        when(offerRepository.findPublicOffers(null, null, null, OfferStatus.APPROVED)).thenReturn(List.of());
        assertTrue(service.findPublicOffers(null, null, " ").isEmpty());

        when(offerRepository.findPublicById(999L, null, OfferStatus.APPROVED)).thenReturn(Optional.empty());
        var exception = assertThrows(ResponseStatusException.class, () -> service.findPublicById(999L));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void publicServiceDetailsRejectNonPositiveIds() {
        var exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findPublicServiceById(0L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(offerRepository);
    }

    @Test
    void publicServiceDetailsRequireServiceTypeAndApprovedPublication() {
        Account provider = account(AccountType.PROFESSIONAL);
        Offer offer = new Offer();
        offer.setId(42L);
        offer.setAccount(provider);
        offer.setOfferType(OfferType.SERVICE);

        OfferVersion version = new OfferVersion();
        version.setCategory(Category.LEGAL);
        version.setTitle("Legal consultation");
        version.setDescription("Public service description");
        version.setCity("Canoas");
        version.setState("RS");
        version.setModality(Modality.IN_PERSON);
        version.setContactType(ContactType.EMAIL);
        version.setContactValue("contact@example.org");
        offer.setPublishedVersion(version);

        when(offerRepository.findPublicById(42L, OfferType.SERVICE, OfferStatus.APPROVED))
                .thenReturn(Optional.of(offer));

        var details = service.findPublicServiceById(42L);

        assertEquals(42L, details.id());
        assertEquals(OfferType.SERVICE, details.offerType());
        assertEquals("Legal consultation", details.title());
        assertEquals("Provider", details.providerName());
        verify(offerRepository).findPublicById(42L, OfferType.SERVICE, OfferStatus.APPROVED);
    }

    @Test
    void publicVacancyDetailsRequireJobTypeAndApprovedPublication() {
        Account company = account(AccountType.COMPANY);
        Offer offer = new Offer();
        offer.setId(43L);
        offer.setAccount(company);
        offer.setOfferType(OfferType.JOB);

        OfferVersion version = new OfferVersion();
        version.setCategory(Category.EMPLOYMENT);
        version.setTitle("Support analyst");
        version.setDescription("Public vacancy description");
        version.setRequirements("Two years of experience");
        version.setCity("Porto Alegre");
        version.setState("RS");
        version.setModality(Modality.IN_PERSON);
        version.setContactType(ContactType.EMAIL);
        version.setContactValue("jobs@example.org");
        offer.setPublishedVersion(version);

        when(offerRepository.findPublicById(43L, OfferType.JOB, OfferStatus.APPROVED))
                .thenReturn(Optional.of(offer));

        var details = service.findPublicJobById(43L);

        assertEquals(43L, details.id());
        assertEquals(OfferType.JOB, details.offerType());
        assertEquals("Support analyst", details.title());
        assertEquals("Two years of experience", details.requirements());
        verify(offerRepository).findPublicById(43L, OfferType.JOB, OfferStatus.APPROVED);
    }

    private Account account(AccountType accountType) {
        Account account = new Account();
        account.setId(7L);
        account.setName("Provider");
        account.setEmail("provider@example.org");
        account.setPasswordHash("hash");
        account.setAccountType(accountType);
        account.setActive(true);
        return account;
    }

    private OfferSubmissionRequest serviceRequest(OfferType type) {
        return new OfferSubmissionRequest(
                type, type == OfferType.JOB ? Category.EMPLOYMENT : Category.LEGAL,
                "Legal support", "Description", "Canoas", "wa", Modality.IN_PERSON,
                null, type == OfferType.JOB ? "Experience" : null, null,
                type == OfferType.JOB ? ContactType.EMAIL : ContactType.WHATSAPP,
                type == OfferType.JOB ? "jobs@example.org" : "+5551999999999", false
        );
    }
}
