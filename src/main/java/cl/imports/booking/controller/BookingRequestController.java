package cl.imports.booking.controller;

import cl.imports.booking.domain.*;
import cl.imports.booking.dto.*;
import cl.imports.booking.service.BookingRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingRequestController {

    private final BookingRequestService service;

    @GetMapping
    public ResponseEntity<List<BookingResponse>> search(
            @RequestParam(required = false) String taxId,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) FreightMode freightMode,
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) String bookingCode) {

        return ResponseEntity.ok(service.search(
                taxId, status, freightMode, dateFrom, dateTo, bookingCode));
    }


    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<BookingResponse> create(
            @Valid @RequestBody CreateBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }


    @PatchMapping("/{id}")
    public ResponseEntity<BookingResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBookingRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    
    @PatchMapping("/{id}/status")
    public ResponseEntity<BookingResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest request) {
        return ResponseEntity.ok(service.changeStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
