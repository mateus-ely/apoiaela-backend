package br.com.apoiaela.offers;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountPrincipal;
import br.com.apoiaela.accounts.AccountRepository;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.offers.dto.OfferResponseDTO;
import br.com.apoiaela.offers.dto.OfferSubmissionRequest;
import br.com.apoiaela.offers.dto.OfferSummaryDTO;
import br.com.apoiaela.offers.dto.OwnerOfferDTO;
import br.com.apoiaela.offers.enums.Modality;
import br.com.apoiaela.offers.enums.OfferStatus;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.shared.enums.ContactType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OfferService {

    private final OfferRepository offerRepository;
    private final OfferVersionRepository versionRepository;
    private final AccountRepository accountRepository;

    public OfferService(
            OfferRepository offerRepository,
            OfferVersionRepository versionRepository,
            AccountRepository accountRepository
    ) {
        this.offerRepository = offerRepository;
        this.versionRepository = versionRepository;
        this.accountRepository = accountRepository;
    }

    public List<OfferSummaryDTO> findPublicOffers(OfferType type, Category category, String city) {
        return offerRepository.findPublicOffers(
                        type, category, normalizeOptional(city), OfferStatus.APPROVED
                )
                .stream()
                .map(this::toSummaryDTO)
                .toList();
    }

    public OfferResponseDTO findPublicById(Long id) {
        Offer offer = offerRepository.findPublicById(id, null, OfferStatus.APPROVED)
                .orElseThrow(() -> notFound("Offer not found"));
        return toResponseDTO(offer);
    }

    public OfferResponseDTO findPublicServiceById(Long id) {
        return findPublicByType(id, OfferType.SERVICE, "Service not found");
    }

    public OfferResponseDTO findPublicJobById(Long id) {
        return findPublicByType(id, OfferType.JOB, "Vacancy not found");
    }

    private OfferResponseDTO findPublicByType(Long id, OfferType type, String notFoundMessage) {
        if (id == null || id < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Offer id must be positive");
        }
        Offer typedOffer = offerRepository.findPublicById(id, type, OfferStatus.APPROVED)
                .orElseThrow(() -> notFound(notFoundMessage));
        return toResponseDTO(typedOffer);
    }

    public List<OwnerOfferDTO> findMine(Long accountId) {
        return offerRepository.findAllByAccount_IdOrderByUpdatedAtDesc(accountId)
                .stream()
                .map(this::toOwnerDTO)
                .toList();
    }

    @Transactional
    public OwnerOfferDTO submit(OfferSubmissionRequest request, AccountPrincipal principal) {
        Account account = accountRepository.findById(principal.getId())
                .filter(found -> Boolean.TRUE.equals(found.getActive()))
                .orElseThrow(() -> notFound("Account not found"));
        validateForAccount(request, account.getAccountType(), null);

        Offer offer = new Offer();
        offer.setAccount(account);
        offer.setOfferType(request.offerType());
        offer.setActive(true);
        offer.setHideDuringReview(false);
        offer = offerRepository.save(offer);

        OfferVersion version = createVersion(offer, request, 1);
        versionRepository.save(version);
        return toOwnerDTO(offer, version, null);
    }

    @Transactional
    public OwnerOfferDTO edit(Long offerId, OfferSubmissionRequest request, Long accountId) {
        Offer offer = offerRepository.findById(offerId)
                .filter(found -> found.getAccount().getId().equals(accountId))
                .filter(found -> Boolean.TRUE.equals(found.getActive()))
                .orElseThrow(() -> notFound("Offer not found"));

        if (request.offerType() != offer.getOfferType()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Offer type cannot be changed");
        }
        validateForAccount(request, offer.getAccount().getAccountType(), offer.getOfferType());

        List<OfferVersion> pending = versionRepository.findByOffer_IdAndStatus(
                offerId, OfferStatus.PENDING
        );
        if (!pending.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Offer already has a pending version");
        }

        int nextVersion = versionRepository.findTopByOffer_IdOrderByVersionNumberDesc(offerId)
                .map(version -> version.getVersionNumber() + 1)
                .orElse(1);
        offer.setHideDuringReview(Boolean.TRUE.equals(request.hideDuringReview()));
        offerRepository.save(offer);
        OfferVersion version = createVersion(offer, request, nextVersion);
        versionRepository.save(version);
        return toOwnerDTO(offer, version, latestFeedback(version));
    }

    @Transactional
    public void deactivate(Long offerId, Long accountId) {
        Offer offer = offerRepository.findById(offerId)
                .filter(found -> found.getAccount().getId().equals(accountId))
                .filter(found -> Boolean.TRUE.equals(found.getActive()))
                .orElseThrow(() -> notFound("Offer not found"));
        offer.setActive(false);
        offerRepository.save(offer);
    }

    private void validateForAccount(
            OfferSubmissionRequest request,
            AccountType accountType,
            OfferType existingType
    ) {
        if (request.offerType() == OfferType.SERVICE
                && accountType != AccountType.PROFESSIONAL && accountType != AccountType.NGO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only professionals and NGOs can submit services");
        }
        if (request.offerType() == OfferType.JOB && accountType != AccountType.COMPANY) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only companies can submit job vacancies");
        }
        if (existingType != null && request.offerType() != existingType) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Offer type cannot be changed");
        }

        boolean hasCity = !isBlank(request.city());
        boolean hasState = !isBlank(request.state());
        if (request.modality() == Modality.REMOTE) {
            if (hasCity != hasState) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "City and state must be provided together");
            }
        } else if (!hasCity || !hasState) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "City and state are required for this modality");
        }

        if (request.offerType() == OfferType.JOB) {
            if (isBlank(request.requirements())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job requirements are required");
            }
            if (request.contactType() != ContactType.EMAIL && request.contactType() != ContactType.WEBSITE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job applications require an email or link");
            }
        }

        validateContact(request.contactType(), request.contactValue());
    }

    private void validateContact(ContactType type, String value) {
        if (type == ContactType.EMAIL && !value.strip().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contact email is invalid");
        }
        if (type == ContactType.WEBSITE) {
            try {
                URI uri = URI.create(value.strip());
                if (!uri.isAbsolute() || uri.getHost() == null
                        || !("http".equalsIgnoreCase(uri.getScheme())
                        || "https".equalsIgnoreCase(uri.getScheme()))) {
                    throw new IllegalArgumentException("Unsupported URL");
                }
            } catch (IllegalArgumentException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contact link must be an HTTP or HTTPS URL");
            }
        }
    }

    private OfferVersion createVersion(Offer offer, OfferSubmissionRequest request, int versionNumber) {
        OfferVersion version = new OfferVersion();
        version.setOffer(offer);
        version.setCategory(request.category());
        version.setTitle(request.title().strip());
        version.setDescription(request.description().strip());
        version.setCity(normalizeOptional(request.city()));
        version.setState(normalizeState(request.state()));
        version.setModality(request.modality());
        version.setProfessionalRegistration(normalizeOptional(request.professionalRegistration()));
        version.setRequirements(normalizeOptional(request.requirements()));
        version.setAttendanceCriteria(normalizeOptional(request.attendanceCriteria()));
        version.setContactType(request.contactType());
        version.setContactValue(request.contactValue().strip());
        version.setStatus(OfferStatus.PENDING);
        version.setVersionNumber(versionNumber);
        version.setSubmittedAt(LocalDateTime.now());
        return version;
    }

    private OfferSummaryDTO toSummaryDTO(Offer offer) {
        OfferVersion version = offer.getPublishedVersion();
        return new OfferSummaryDTO(
                offer.getId(), offer.getOfferType(), version.getCategory(), version.getTitle(),
                providerName(offer.getAccount()), version.getCity(), version.getState(), version.getModality()
        );
    }

    private OfferResponseDTO toResponseDTO(Offer offer) {
        OfferVersion version = offer.getPublishedVersion();
        return new OfferResponseDTO(
                offer.getId(), offer.getOfferType(), version.getCategory(), version.getTitle(),
                version.getDescription(), providerName(offer.getAccount()), version.getCity(),
                version.getState(), version.getModality(), version.getProfessionalRegistration(),
                version.getRequirements(), version.getAttendanceCriteria(),
                version.getContactType(), version.getContactValue()
        );
    }

    private OwnerOfferDTO toOwnerDTO(Offer offer) {
        OfferVersion latest = offer.getVersions() == null ? null : offer.getVersions().stream()
                .max(Comparator.comparing(OfferVersion::getVersionNumber))
                .orElse(null);
        return toOwnerDTO(offer, latest, latest == null ? null : latestFeedback(latest));
    }

    private OwnerOfferDTO toOwnerDTO(Offer offer, OfferVersion version, String feedback) {
        return new OwnerOfferDTO(
                offer.getId(), offer.getOfferType(), Boolean.TRUE.equals(offer.getActive()),
                Boolean.TRUE.equals(offer.getHideDuringReview()),
                version == null ? null : version.getStatus(),
                version == null ? null : version.getVersionNumber(),
                version == null ? null : version.getTitle(), feedback
        );
    }

    private String latestFeedback(OfferVersion version) {
        if (version.getReviews() == null) {
            return null;
        }
        return version.getReviews().stream()
                .max(Comparator.comparing(review -> review.getReviewedAt() == null
                        ? LocalDateTime.MIN : review.getReviewedAt()))
                .map(review -> review.getFeedback())
                .orElse(null);
    }

    private String providerName(Account account) {
        return isBlank(account.getOrganizationName()) ? account.getName() : account.getOrganizationName();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String normalizeOptional(String value) {
        return isBlank(value) ? null : value.strip();
    }

    private static String normalizeState(String value) {
        return normalizeOptional(value) == null ? null : value.strip().toUpperCase();
    }

    private static ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
