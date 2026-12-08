package br.com.apoiaela.accounts;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class AdminAccountBootstrapTest {

    @Mock
    private AccountService accountService;

    @Test
    void doesNotProvisionAdminWhenBootstrapIsDisabled() {
        var bootstrap = new AdminAccountBootstrap(accountService, false, "", "", "");

        bootstrap.run(null);

        verifyNoInteractions(accountService);
    }

    @Test
    void delegatesProvisioningToAccountServiceWhenExplicitlyEnabled() {
        var bootstrap = new AdminAccountBootstrap(
                accountService, true, "System Admin", "admin@example.org", "server-supplied-password"
        );

        bootstrap.run(null);

        verify(accountService).provisionAdmin(
                "System Admin", "admin@example.org", "server-supplied-password"
        );
    }
}
