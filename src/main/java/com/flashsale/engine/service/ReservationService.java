package com.flashsale.engine.service;

import com.flashsale.engine.domain.Booking;
import com.flashsale.engine.domain.HoldStatus;
import com.flashsale.engine.domain.Item;
import com.flashsale.engine.domain.ReservationHold;
import com.flashsale.engine.dto.ApiDtos.BookingResponse;
import com.flashsale.engine.dto.ApiDtos.CreateHoldRequest;
import com.flashsale.engine.dto.ApiDtos.CreateItemRequest;
import com.flashsale.engine.dto.ApiDtos.HoldResponse;
import com.flashsale.engine.dto.ApiDtos.ItemResponse;
import com.flashsale.engine.repo.BookingRepository;
import com.flashsale.engine.repo.ItemRepository;
import com.flashsale.engine.repo.ReservationHoldRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ReservationService {

    private final ItemRepository itemRepository;
    private final ReservationHoldRepository holdRepository;
    private final BookingRepository bookingRepository;
    private final Clock clock;
    private final long holdTtlSeconds;

    public ReservationService(
            ItemRepository itemRepository,
            ReservationHoldRepository holdRepository,
            BookingRepository bookingRepository,
            @Value("${flashsale.hold.ttl-seconds:60}") long holdTtlSeconds
    ) {
        this.itemRepository = itemRepository;
        this.holdRepository = holdRepository;
        this.bookingRepository = bookingRepository;
        this.clock = Clock.systemUTC();
        this.holdTtlSeconds = holdTtlSeconds;
    }

    @Transactional
    public ItemResponse createItem(CreateItemRequest request) {
        Item item = new Item(request.sku(), request.name(), request.totalQuantity());
        return ItemResponse.from(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public ItemResponse getItem(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NoSuchElementException("Item not found: " + itemId));
        return ItemResponse.from(item);
    }

    @Transactional
    public HoldResponse createHold(CreateHoldRequest request) {
        Instant now = Instant.now(clock);
        Instant expiresAt = now.plusSeconds(holdTtlSeconds);

        Item item = itemRepository.findByIdForUpdate(request.itemId())
                .orElseThrow(() -> new NoSuchElementException("Item not found: " + request.itemId()));

        item.reserveStock(request.quantity());

        ReservationHold hold = new ReservationHold(
                item.getId(),
                request.userId(),
                request.quantity(),
                HoldStatus.ACTIVE,
                expiresAt
        );

        return HoldResponse.from(holdRepository.save(hold));
    }

    @Transactional
    public BookingResponse confirmHold(Long holdId) {
        Instant now = Instant.now(clock);

        ReservationHold hold = holdRepository.findByIdForUpdate(holdId)
                .orElseThrow(() -> new NoSuchElementException("Hold not found: " + holdId));

        // Idempotent retry: return existing booking without re-deducting stock
        if (hold.getStatus() == HoldStatus.CONFIRMED) {
            Booking existingBooking = bookingRepository.findByHoldId(holdId)
                    .orElseThrow(() -> new IllegalStateException("Confirmed hold missing booking record: " + holdId));
            return BookingResponse.from(existingBooking);
        }

        if (hold.getStatus() == HoldStatus.EXPIRED || hold.isExpired(now)) {
            if (hold.getStatus() == HoldStatus.ACTIVE) {
                Item item = itemRepository.findByIdForUpdate(hold.getItemId())
                        .orElseThrow(() -> new NoSuchElementException("Item not found: " + hold.getItemId()));
                hold.markExpired();
                item.releaseStock(hold.getQuantity());
            }
            throw new IllegalStateException("Hold is expired");
        }

        hold.markConfirmed();
        Booking booking = new Booking(
                hold.getId(),
                hold.getItemId(),
                hold.getUserId(),
                hold.getQuantity()
        );
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Scheduled(fixedDelayString = "${flashsale.hold.cleanup-interval-ms:5000}")
    @Transactional
    public void releaseExpiredHolds() {
        Instant now = Instant.now(clock);
        List<ReservationHold> expiredHolds = holdRepository.findExpiredHolds(HoldStatus.ACTIVE, now);

        for (ReservationHold hold : expiredHolds) {
            Item item = itemRepository.findByIdForUpdate(hold.getItemId()).orElse(null);
            ReservationHold lockedHold = holdRepository.findByIdForUpdate(hold.getId()).orElse(null);

            if (lockedHold != null && lockedHold.getStatus() == HoldStatus.ACTIVE && lockedHold.isExpired(now)) {
                lockedHold.markExpired();
                if (item != null) {
                    item.releaseStock(lockedHold.getQuantity());
                }
            }
        }
    }
}