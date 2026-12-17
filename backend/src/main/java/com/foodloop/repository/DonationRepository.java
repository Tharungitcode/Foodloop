package com.foodloop.repository;

import com.foodloop.entity.Donation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long> {

    List<Donation> findByDonorIdOrderByIdDesc(Long donorId);

    long countByDonorId(Long donorId);

    long countByDonorIdAndRemainingQuantityGreaterThan(Long donorId, int qty);

    // Donations an NGO can still request from: some quantity left, not expired.
    // (Partially-claimed donations are included on purpose - that is the point
    // of tracking remainingQuantity separately from the original quantity.)
    @Query("SELECT d FROM Donation d "
            + "WHERE d.remainingQuantity > 0 AND d.expiryOrCollectionDeadline > :now "
            + "ORDER BY d.expiryOrCollectionDeadline ASC")
    List<Donation> findAvailable(@Param("now") LocalDateTime now);

    @Query("SELECT d FROM Donation d "
            + "WHERE d.remainingQuantity > 0 AND d.expiryOrCollectionDeadline > :now "
            + "AND (LOWER(d.foodName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "  OR LOWER(d.location) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "  OR LOWER(d.foodCategory) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
            + "ORDER BY d.expiryOrCollectionDeadline ASC")
    List<Donation> searchAvailable(@Param("now") LocalDateTime now, @Param("keyword") String keyword);
}
