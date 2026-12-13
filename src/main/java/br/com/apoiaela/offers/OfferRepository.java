package br.com.apoiaela.offers;

import br.com.apoiaela.offers.enums.OfferStatus;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {

    @Query("""
            SELECT DISTINCT o FROM Offer o
            JOIN FETCH o.account a
            JOIN FETCH o.publishedVersion pv
            WHERE o.active = true
              AND o.hideDuringReview = false
              AND pv.status = :approved
              AND (:type IS NULL OR o.offerType = :type)
              AND (:category IS NULL OR pv.category = :category)
              AND (
                  CAST(:city AS String) IS NULL
                  OR LOWER(pv.city) = LOWER(CAST(:city AS String))
              )
            ORDER BY pv.title ASC
            """)
    List<Offer> findPublicOffers(
            @Param("type") OfferType type,
            @Param("category") Category category,
            @Param("city") String city,
            @Param("approved") OfferStatus approved
    );

    @Query("""
            SELECT o FROM Offer o
            JOIN FETCH o.account a
            JOIN FETCH o.publishedVersion pv
            WHERE o.id = :id
              AND (:type IS NULL OR o.offerType = :type)
              AND o.active = true
              AND o.hideDuringReview = false
              AND pv.status = :approved
            """)
    Optional<Offer> findPublicById(
            @Param("id") Long id,
            @Param("type") OfferType type,
            @Param("approved") OfferStatus approved
    );

    List<Offer> findAllByAccount_IdOrderByUpdatedAtDesc(Long accountId);
}
