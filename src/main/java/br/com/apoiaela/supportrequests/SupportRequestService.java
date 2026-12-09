package br.com.apoiaela.supportrequests;

import br.com.apoiaela.accounts.AccountService;
import br.com.apoiaela.supportrequests.dto.*;
import br.com.apoiaela.volunteers.VolunteerService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
class SupportRequestService {
    private final SupportRequestRepository repository;
    private final VolunteerService volunteers;
    private final AccountService accounts;

    SupportRequestService(SupportRequestRepository repository, VolunteerService volunteers, AccountService accounts) {
        this.repository = repository;
        this.volunteers = volunteers;
        this.accounts = accounts;
    }

    @Transactional
    public SupportRequestView create(Long applicant, CreateSupportRequest request) {
        return view(repository.save(new SupportRequest(applicant, request.area(), request.city())));
    }

    public List<SupportRequestView> mine(Long applicant) {
        return repository.findByApplicantIdOrderByIdDesc(applicant).stream().map(this::view).toList();
    }

    public SupportRequestView detail(Long id, Long applicant) {
        return repository.findByIdAndApplicantId(id, applicant).map(this::view)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Support request not found"));
    }

    public List<QueueEntry> queue(Long volunteer) {
        return repository.findByAreaAndVolunteerIdIsNullOrderByCreatedAtAscIdAsc(volunteers.approvedArea(volunteer))
                .stream().map(r -> new QueueEntry(r.getId(), r.getArea(), r.getCity(), r.getCreatedAt())).toList();
    }

    @Transactional
    public void accept(Long id, Long volunteer) {
        var area = volunteers.approvedArea(volunteer);
        if (!repository.existsByIdAndArea(id, area)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Support request not found");
        }
        if (repository.accept(id, area, volunteer, LocalDateTime.now()) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Support request already accepted");
        }
    }

    private SupportRequestView view(SupportRequest request) {
        Long volunteer = request.getVolunteerId();
        var status = volunteer == null ? SupportRequestView.Status.WAITING : SupportRequestView.Status.ACCEPTED;
        String name = volunteer == null ? null : accounts.getById(volunteer).name();
        return new SupportRequestView(request.getId(), request.getArea(), request.getCity(),
                request.getCreatedAt(), status, name);
    }
}
