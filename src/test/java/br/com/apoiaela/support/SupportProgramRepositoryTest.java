package br.com.apoiaela.support;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:supporttest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "spring.flyway.enabled=false"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class SupportProgramRepositoryTest {

    @Autowired
    private SupportProgramRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void listaSomenteAtivosEmOrdemDeTitulo() {
        persistir("Zeta", Category.LEGAL, SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", true);
        persistir("Alfa", Category.HEALTH, SupportType.OFFICIAL_CHANNEL,
                CoverageType.NATIONAL, null, true);
        persistir("Inativo", Category.LEGAL, SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", false);

        var resultado = repository.findActiveWithFilters(
                null,
                null,
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        );

        assertEquals(
                List.of("Alfa", "Zeta"),
                resultado.stream().map(SupportProgram::getTitle).toList()
        );
    }

    @Test
    void filtroDeCidadeMantemCanalNacionalOficial() {
        persistir("Apoio local", Category.LEGAL, SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", true);
        persistir("Canal nacional", Category.LEGAL,
                SupportType.OFFICIAL_CHANNEL,
                CoverageType.NATIONAL, null, true);
        persistir("Programa nacional", Category.LEGAL,
                SupportType.FREE_PROGRAM,
                CoverageType.NATIONAL, null, true);
        persistir("Outra cidade", Category.LEGAL, SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Porto Alegre", true);
        persistir("Apoio inativo", Category.LEGAL, SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", false);

        var resultado = repository.findActiveWithFilters(
                Category.LEGAL,
                "Canoas",
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        );

        assertEquals(
                List.of("Apoio local", "Canal nacional"),
                resultado.stream().map(SupportProgram::getTitle).toList()
        );
    }

    @Test
    void comparaCidadeSemDiferenciarMaiusculas() {
        persistir("Apoio de Canoas", Category.LEGAL,
                SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", true);

        var resultado = repository.findActiveWithFilters(
                Category.LEGAL,
                "canoas",
                CoverageType.NATIONAL,
                SupportType.OFFICIAL_CHANNEL
        );

        assertEquals(1, resultado.size());
        assertEquals("Apoio de Canoas", resultado.get(0).getTitle());
    }

    @Test
    void detalheSoEncontraRegistroAtivo() {
        SupportProgram ativo = persistir(
                "Ativo", Category.LEGAL, SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", true
        );
        SupportProgram inativo = persistir(
                "Inativo", Category.LEGAL, SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", false
        );

        assertTrue(repository.findByIdAndActiveTrue(ativo.getId()).isPresent());
        assertTrue(repository.findByIdAndActiveTrue(inativo.getId()).isEmpty());
    }

    private SupportProgram persistir(
            String titulo,
            Category categoria,
            SupportType tipo,
            CoverageType abrangencia,
            String cidade,
            boolean ativo
    ) {
        var programa = new SupportProgram();
        programa.setTitle(titulo);
        programa.setInstitution("Instituição exemplo");
        programa.setType(tipo);
        programa.setCategory(categoria);
        programa.setDescription("Descrição do apoio");
        programa.setCoverageType(abrangencia);
        programa.setCity(cidade);
        programa.setEligibilityCriteria("Critérios de participação");
        programa.setAccessInstructions("Orientações de acesso");
        programa.setActive(ativo);

        entityManager.persistAndFlush(programa);
        return programa;
    }
}