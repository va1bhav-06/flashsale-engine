package com.flashsale.engine.dto;

import com.flashsale.engine.domain.Booking;
import com.flashsale.engine.domain.HoldStatus;
import com.flashsale.engine.domain.Item;
import com.flashsale.engine.domain.ReservationHold;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class ApiDtos {

    public record CreateItemRequest(
            @NotBlank String sku,
            @NotBlank String name,
            @Min(1) int totalQuantity
    ) {}

    public record ItemResponse(
            Long id,
            String sku,
            String name,
            int totalQuantity,
            int availableQuantity
    ) {
        public static ItemResponse from(Item item) {
            return new ItemResponse(
                    item.getId(),
                    item.getSku(),
                    item.getName(),
                    item.getTotalQuantity(),
                    item.getAvailableQuantity()
            );
        }
    }

    public record CreateHoldRequest(
            @NotNull Long itemId,
            @NotBlank String userId,
            @Min(1) int quantity
    ) {}

    public record HoldResponse(
            Long holdId,
            Long itemId,
            String userId,
            int quantity,
            HoldStatus status,
            Instant expiresAt,
            Instant createdAt
    ) {
        public static HoldResponse from(ReservationHold hold) {
            return new HoldResponse(
                    hold.getId(),
                    hold.getItemId(),
                    hold.getUserId(),
                    hold.getQuantity(),
                    hold.getStatus(),
                    hold.getExpiresAt(),
                    hold.getCreatedAt()
            );
        }
    }

    public record BookingResponse(
            Long bookingId,
            Long holdId,
            Long itemId,
            String userId,
            int quantity,
            Instant createdAt
    ) {
        public static BookingResponse from(Booking booking) {
            return new BookingResponse(
                    booking.getId(),
                    booking.getHoldId(),
                    booking.getItemId(),
                    booking.getUserId(),
                    booking.getQuantity(),
                    booking.getCreatedAt()
            );
        }
    }

    public record ErrorResponse(
            int status,
            String error,
            String message,
            Instant timestamp
    ) {}
}