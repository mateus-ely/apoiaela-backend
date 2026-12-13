package br.com.apoiaela.accounts;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountBootstrap implements ApplicationRunner {

    private final AccountService accountService;
    private final boolean enabled;
    private final String name;
    private final String email;
    private final String password;

    public AdminAccountBootstrap(
            AccountService accountService,
            @Value("${app.admin.bootstrap.enabled:false}") boolean enabled,
            @Value("${app.admin.bootstrap.name:}") String name,
            @Value("${app.admin.bootstrap.email:}") String email,
            @Value("${app.admin.bootstrap.password:}") String password
    ) {
        this.accountService = accountService;
        this.enabled = enabled;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (enabled) {
            accountService.provisionAdmin(name, email, password);
        }
    }
}
