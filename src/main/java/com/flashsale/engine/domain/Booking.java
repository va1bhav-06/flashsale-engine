package com.flashsale.engine.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hold_id", nullable = false, unique = true)
    private Long holdId;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "user_id", nullable = false, length = 128)
    private String userId;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Booking() {}

    public Booking(Long holdId, Long itemId, String userId, int quantity) {
        this.holdId = holdId;
        this.itemId = itemId;
        this.userId = userId;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public Long getHoldId() { return holdId; }
    public Long getItemId() { return itemId; }
    public String getUserId() { return userId; }
    public int getQuantity() { return quantity; }
    public Instant getCreatedAt() { return createdAt; }
}