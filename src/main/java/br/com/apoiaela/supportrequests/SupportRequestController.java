package br.com.apoiaela.supportrequests;

import br.com.apoiaela.accounts.AccountPrincipal;
import br.com.apoiaela.supportrequests.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support-requests")
class SupportRequestController {
    private final SupportRequestService service;

    SupportRequestController(SupportRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SupportRequestView create(@AuthenticationPrincipal AccountPrincipal account,
                              @Valid @RequestBody CreateSupportRequest request) {
        return service.create(account.getId(), request);
    }

    @GetMapping
    List<SupportRequestView> mine(@AuthenticationPrincipal AccountPrincipal account) {
        return service.mine(account.getId());
    }

    @GetMapping("/{id}")
    SupportRequestView detail(@PathVariable Long id, @AuthenticationPrincipal AccountPrincipal account) {
        return service.detail(id, account.getId());
    }

    @GetMapping("/queue")
    List<QueueEntry> queue(@AuthenticationPrincipal AccountPrincipal account) {
        return service.queue(account.getId());
    }

    @PostMapping("/queue/{id}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void accept(@PathVariable Long id, @AuthenticationPrincipal AccountPrincipal account) {
        service.accept(id, account.getId());
    }
}
