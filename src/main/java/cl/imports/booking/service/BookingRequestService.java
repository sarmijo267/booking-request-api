package cl.imports.booking.service;

import cl.imports.booking.domain.*;
import cl.imports.booking.dto.*;

import java.time.LocalDate;
import java.util.List;

public interface BookingRequestService {
    List<BookingResponse> search(String taxId, BookingStatus status, FreightMode freightMode,
                                 LocalDate dateFrom, LocalDate dateTo, String bookingCode);
    BookingResponse findById(Long id);
    BookingResponse create(CreateBookingRequest request);
    BookingResponse update(Long id, UpdateBookingRequest request);
    BookingResponse changeStatus(Long id, BookingStatus newStatus);
    void softDelete(Long id);
}
