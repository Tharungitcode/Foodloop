package com.foodloop.repository;

import com.foodloop.entity.CollectionHistory;
import com.foodloop.entity.CollectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CollectionHistoryRepository extends JpaRepository<CollectionHistory, Long> {

    Optional<CollectionHistory> findByRequestId(Long requestId);

    long countByCollectionStatus(CollectionStatus status);
}
