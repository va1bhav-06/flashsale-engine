package com.flashsale.engine.api;

import com.flashsale.engine.dto.ApiDtos.BookingResponse;
import com.flashsale.engine.dto.ApiDtos.CreateHoldRequest;
import com.flashsale.engine.dto.ApiDtos.CreateItemRequest;
import com.flashsale.engine.dto.ApiDtos.HoldResponse;
import com.flashsale.engine.dto.ApiDtos.ItemResponse;
import com.flashsale.engine.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/api/items")
    public ResponseEntity<ItemResponse> createItem(@Valid @RequestBody CreateItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.createItem(request));
    }

    @GetMapping("/api/items/{itemId}")
    public ResponseEntity<ItemResponse> getItem(@PathVariable("itemId") Long itemId) {
        return ResponseEntity.ok(reservationService.getItem(itemId));
    }

    @PostMapping("/holds")
    public ResponseEntity<HoldResponse> createHold(@Valid @RequestBody CreateHoldRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.createHold(request));
    }

    @PostMapping("/holds/{holdId}/confirm")
    public ResponseEntity<BookingResponse> confirmHold(@PathVariable("holdId") Long holdId) {
        return ResponseEntity.ok(reservationService.confirmHold(holdId));
    }
}