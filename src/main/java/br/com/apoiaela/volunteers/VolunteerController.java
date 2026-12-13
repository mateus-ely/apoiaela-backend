package br.com.apoiaela.volunteers;

import br.com.apoiaela.accounts.AccountPrincipal;
import br.com.apoiaela.volunteers.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
class VolunteerController {
    private final VolunteerService service;

    VolunteerController(VolunteerService service) {
        this.service = service;
    }

    @PostMapping("/volunteers")
    @ResponseStatus(HttpStatus.CREATED)
    VolunteerView register(@Valid @RequestBody VolunteerRegistration request) {
        return service.register(request);
    }

    @GetMapping("/volunteers/me")
    VolunteerView profile(@AuthenticationPrincipal AccountPrincipal account) {
        return service.profile(account.getId());
    }

    @GetMapping("/admin/volunteers/pending")
    List<VolunteerView> pending() {
        return service.pending();
    }

    @PostMapping("/admin/volunteers/{id}/decision")
    VolunteerView decide(@PathVariable Long id, @AuthenticationPrincipal AccountPrincipal admin,
                         @Valid @RequestBody VolunteerDecision request) {
        return service.decide(id, admin.getId(), request);
    }
}
