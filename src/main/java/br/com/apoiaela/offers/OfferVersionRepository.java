package br.com.apoiaela.offers;

import br.com.apoiaela.offers.enums.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OfferVersionRepository extends JpaRepository<OfferVersion, Long> {

    Optional<OfferVersion> findTopByOffer_IdOrderByVersionNumberDesc(Long offerId);

    List<OfferVersion> findByOffer_IdAndStatus(Long offerId, OfferStatus status);

    @Query("""
            SELECT v FROM OfferVersion v
            JOIN FETCH v.offer o
            JOIN FETCH o.account
            WHERE v.status = :status
            ORDER BY v.submittedAt ASC
            """)
    List<OfferVersion> findVersionsForReview(@Param("status") OfferStatus status);
}
