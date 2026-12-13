package br.com.apoiaela.supportrequests;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

interface SupportRequestRepository extends JpaRepository<SupportRequest, Long> {
    List<SupportRequest> findByApplicantIdOrderByIdDesc(Long applicantId);
    Optional<SupportRequest> findByIdAndApplicantId(Long id, Long applicantId);
    List<SupportRequest> findByAreaAndVolunteerIdIsNullOrderByCreatedAtAscIdAsc(SupportArea area);
    boolean existsByIdAndArea(Long id, SupportArea area);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE SupportRequest r SET r.volunteerId = :volunteer, r.acceptedAt = :now
            WHERE r.id = :id AND r.area = :area AND r.volunteerId IS NULL
            """)
    int accept(Long id, SupportArea area, Long volunteer, LocalDateTime now);
}
