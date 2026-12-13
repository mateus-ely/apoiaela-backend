package br.com.apoiaela.volunteers;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

interface VolunteerRepository extends JpaRepository<VolunteerProfile, Long> {
    List<VolunteerProfile> findByStatusOrderByAccountId(VolunteerStatus status);

    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE VolunteerProfile p SET p.status = :decision, p.reviewedBy = :admin, p.reviewedAt = :now
            WHERE p.accountId = :id AND p.status = :pending
            """)
    int decide(Long id, VolunteerStatus pending, VolunteerStatus decision, Long admin, LocalDateTime now);
}
