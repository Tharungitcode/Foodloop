package com.foodloop.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A surplus-food donation published by a donor.
 *
 * quantity          - the total amount originally offered (fixed once set).
 * remainingQuantity - how much is still unclaimed. Decremented the instant a
 *                     request is created (quantity is reserved, not just
 *                     promised) and increased back if that request is
 *                     rejected. This is what allows TWO DIFFERENT NGOs to
 *                     each claim part of the same donation.
 */
@Entity
@Table(name = "donations")
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String foodName;

    @Column(nullable = false, length = 60)
    private String foodCategory;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int remainingQuantity;

    @Column(nullable = false, length = 255)
    private String location;

    @Column(nullable = false)
    private LocalDateTime preparedTime;

    @Column(nullable = false)
    private LocalDateTime expiryOrCollectionDeadline;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority = Priority.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DonationStatus status = DonationStatus.AVAILABLE;

    @ManyToOne(optional = false)
    @JoinColumn(name = "donor_id", nullable = false)
    private User donor;

    @OneToMany(mappedBy = "donation", cascade = CascadeType.REMOVE)
    private List<FoodRequest> requests = new ArrayList<>();

    public Donation() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public String getFoodCategory() { return foodCategory; }
    public void setFoodCategory(String foodCategory) { this.foodCategory = foodCategory; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getRemainingQuantity() { return remainingQuantity; }
    public void setRemainingQuantity(int remainingQuantity) { this.remainingQuantity = remainingQuantity; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDateTime getPreparedTime() { return preparedTime; }
    public void setPreparedTime(LocalDateTime preparedTime) { this.preparedTime = preparedTime; }

    public LocalDateTime getExpiryOrCollectionDeadline() { return expiryOrCollectionDeadline; }
    public void setExpiryOrCollectionDeadline(LocalDateTime expiryOrCollectionDeadline) {
        this.expiryOrCollectionDeadline = expiryOrCollectionDeadline;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public DonationStatus getStatus() { return status; }
    public void setStatus(DonationStatus status) { this.status = status; }

    public User getDonor() { return donor; }
    public void setDonor(User donor) { this.donor = donor; }

    public List<FoodRequest> getRequests() { return requests; }
    public void setRequests(List<FoodRequest> requests) { this.requests = requests; }
}
