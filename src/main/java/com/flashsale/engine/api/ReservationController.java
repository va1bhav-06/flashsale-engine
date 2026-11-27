package com.flashsale.engine.api;

import com.flashsale.engine.domain.Booking;
import com.flashsale.engine.domain.Item;
import com.flashsale.engine.domain.ReservationHold;
import com.flashsale.engine.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    public record CreateItemRequest(String sku, String name, int totalQuantity) {}
    public record CreateHoldRequest(Long itemId, String userId, int quantity) {}
    public record ConfirmHoldRequest(String userId) {}

    @PostMapping("/items")
    public ResponseEntity<Item> createItem(@RequestBody CreateItemRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createItem(req.sku(), req.name(), req.totalQuantity()));
    }

    @GetMapping("/items/{id}")
    public Item getItem(@PathVariable("id") Long id) {
        return service.getItem(id);
    }

    @PostMapping("/holds")
    public ResponseEntity<ReservationHold> createHold(@RequestBody CreateHoldRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createHold(req.itemId(), req.userId(), req.quantity()));
    }

    @PostMapping("/holds/{holdId}/confirm")
    public Booking confirmHold(@PathVariable("holdId") Long holdId, @RequestBody ConfirmHoldRequest req) {
        return service.confirmHold(holdId, req.userId());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<?> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<?> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }
}