package br.com.apoiaela.accounts;

import br.com.apoiaela.accounts.enums.AccountType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:account-repository;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "spring.flyway.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AccountRepositoryTest {

    @Autowired
    private AccountRepository repository;

    @Test
    void looksUpAccountByEmailWithoutCaseSensitivity() {
        Account account = new Account();
        account.setName("Ana");
        account.setEmail("ana@example.org");
        account.setPasswordHash("hash");
        account.setAccountType(AccountType.PROFESSIONAL);
        account.setActive(true);
        repository.saveAndFlush(account);

        assertTrue(repository.existsByEmailIgnoreCase("ANA@example.org"));
        assertEquals(account.getId(), repository.findByEmailIgnoreCase("Ana@Example.Org")
                .orElseThrow().getId());
    }

    @Test
    void persistsTheExistingAdminAccountType() {
        Account account = new Account();
        account.setName("Administrator");
        account.setEmail("admin@example.org");
        account.setPasswordHash("hash");
        account.setAccountType(AccountType.ADMIN);
        account.setActive(true);

        Account saved = repository.saveAndFlush(account);

        assertEquals(AccountType.ADMIN, repository.findById(saved.getId()).orElseThrow().getAccountType());
    }
}
