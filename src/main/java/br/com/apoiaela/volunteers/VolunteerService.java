package br.com.apoiaela.volunteers;

import br.com.apoiaela.accounts.AccountService;
import br.com.apoiaela.supportrequests.SupportArea;
import br.com.apoiaela.volunteers.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class VolunteerService {
    private final VolunteerRepository repository;
    private final AccountService accounts;

    public VolunteerService(VolunteerRepository repository, AccountService accounts) {
        this.repository = repository;
        this.accounts = accounts;
    }

    @Transactional
    public VolunteerView register(VolunteerRegistration request) {
        var account = accounts.registerVolunteer(request.name(), request.email(), request.password());
        return view(repository.save(new VolunteerProfile(account.id(), request.area(), request.registration())));
    }

    public VolunteerView profile(Long id) {
        return view(find(id));
    }

    public List<VolunteerView> pending() {
        return repository.findByStatusOrderByAccountId(VolunteerStatus.PENDING).stream().map(this::view).toList();
    }

    @Transactional
    public VolunteerView decide(Long id, Long admin, VolunteerDecision request) {
        find(id);
        var decision = VolunteerStatus.valueOf(request.decision().name());
        if (repository.decide(id, VolunteerStatus.PENDING, decision, admin, LocalDateTime.now()) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Registration already reviewed");
        }
        return profile(id);
    }

    public SupportArea approvedArea(Long id) {
        var profile = find(id);
        if (profile.getStatus() != VolunteerStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Registration is not approved");
        }
        return profile.getArea();
    }

    private VolunteerProfile find(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Volunteer profile not found"));
    }

    private VolunteerView view(VolunteerProfile profile) {
        return new VolunteerView(profile.getAccountId(), accounts.getById(profile.getAccountId()).name(),
                profile.getArea(), profile.getRegistration(), profile.getStatus());
    }
}
