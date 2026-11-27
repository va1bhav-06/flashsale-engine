package com.flashsale.engine.service;

import com.flashsale.engine.domain.*;
import com.flashsale.engine.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.NoSuchElementException;

@Service
public class ReservationService {

    private static final Duration HOLD_TTL = Duration.ofMinutes(5);

    private final ItemRepository itemRepo;
    private final ReservationHoldRepository holdRepo;
    private final BookingRepository bookingRepo;

    public ReservationService(
            ItemRepository itemRepo,
            ReservationHoldRepository holdRepo,
            BookingRepository bookingRepo
    ) {
        this.itemRepo = itemRepo;
        this.holdRepo = holdRepo;
        this.bookingRepo = bookingRepo;
    }

    @Transactional
    public Item createItem(String sku, String name, int totalQuantity) {
        if (totalQuantity < 0) {
            throw new IllegalArgumentException("totalQuantity must be >= 0");
        }
        return itemRepo.save(new Item(sku, name, totalQuantity));
    }

    public Item getItem(Long itemId) {
        return itemRepo.findById(itemId)
                .orElseThrow(() -> new NoSuchElementException("Item not found: " + itemId));
    }

    @Transactional
    public ReservationHold createHold(Long itemId, String userId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        if (!itemRepo.existsById(itemId)) {
            throw new NoSuchElementException("Item not found: " + itemId);
        }

        int updated = itemRepo.decrementAvailableIfEnough(itemId, quantity);
        if (updated == 0) {
            throw new IllegalStateException("Insufficient available stock for item " + itemId);
        }

        Instant expiresAt = Instant.now().plus(HOLD_TTL);
        ReservationHold hold = new ReservationHold(
                itemId, userId, quantity, HoldStatus.ACTIVE, expiresAt
        );
        return holdRepo.save(hold);
    }

    @Transactional
    public Booking confirmHold(Long holdId, String userId) {
        ReservationHold hold = holdRepo.findById(holdId)
                .orElseThrow(() -> new NoSuchElementException("Hold not found: " + holdId));

        if (!hold.getUserId().equals(userId)) {
            throw new IllegalStateException("Hold does not belong to user " + userId);
        }
        if (hold.getStatus() != HoldStatus.ACTIVE) {
            throw new IllegalStateException("Hold is not ACTIVE: " + hold.getStatus());
        }
        if (Instant.now().isAfter(hold.getExpiresAt())) {
            throw new IllegalStateException("Hold has expired");
        }

        hold.setStatus(HoldStatus.CONFIRMED);
        holdRepo.save(hold);

        return bookingRepo.save(new Booking(
                hold.getId(), hold.getItemId(), hold.getUserId(), hold.getQuantity()
        ));
    }
}