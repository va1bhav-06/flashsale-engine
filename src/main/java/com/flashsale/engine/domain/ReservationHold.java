package com.flashsale.engine.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reservation_holds")
public class ReservationHold {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "user_id", nullable = false, length = 128)
    private String userId;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HoldStatus status;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected ReservationHold() {}

    public ReservationHold(Long itemId, String userId, int quantity, HoldStatus status, Instant expiresAt) {
        this.itemId = itemId;
        this.userId = userId;
        this.quantity = quantity;
        this.status = status;
        this.expiresAt = expiresAt;
    }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }

    public void markExpired() {
        this.status = HoldStatus.EXPIRED;
    }

    public void markConfirmed() {
        this.status = HoldStatus.CONFIRMED;
    }

    public Long getId() { return id; }
    public Long getItemId() { return itemId; }
    public String getUserId() { return userId; }
    public int getQuantity() { return quantity; }
    public HoldStatus getStatus() { return status; }
    public void setStatus(HoldStatus status) { this.status = status; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
}