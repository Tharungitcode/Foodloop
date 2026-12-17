package com.foodloop.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Record created when an NGO collects the food.
 * Relationship: one collection record <-> one request (@OneToOne).
 */
@Entity
@Table(name = "collection_history")
public class CollectionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private FoodRequest request;

    @Column(nullable = false)
    private LocalDateTime collectionDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CollectionStatus collectionStatus = CollectionStatus.COLLECTED;

    public CollectionHistory() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public FoodRequest getRequest() { return request; }
    public void setRequest(FoodRequest request) { this.request = request; }

    public LocalDateTime getCollectionDate() { return collectionDate; }
    public void setCollectionDate(LocalDateTime collectionDate) { this.collectionDate = collectionDate; }

    public CollectionStatus getCollectionStatus() { return collectionStatus; }
    public void setCollectionStatus(CollectionStatus collectionStatus) { this.collectionStatus = collectionStatus; }
}
