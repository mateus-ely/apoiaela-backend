
package br.com.apoiaela.support;

import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupportProgramRepository
        extends JpaRepository<SupportProgram, Long> {

    List<SupportProgram> findAllByActiveTrue();

    Optional<SupportProgram> findByIdAndActiveTrue(Long id);

    @Query("""
            SELECT sp FROM SupportProgram sp
            WHERE sp.active = true
            AND (CAST(:category AS String) IS NULL OR sp.category = :category)
            AND (
                CAST(:city AS String) IS NULL
                OR LOWER(sp.city) = LOWER(CAST(:city AS String))
                OR (
                    sp.coverageType = :nationalCoverage
                    AND sp.type = :officialType
                )
            )
            ORDER BY sp.title ASC
            """)
    List<SupportProgram> findActiveWithFilters(
            @Param("category") Category category,
            @Param("city") String city,
            @Param("nationalCoverage") CoverageType nationalCoverage,
            @Param("officialType") SupportType officialType
    );
}

