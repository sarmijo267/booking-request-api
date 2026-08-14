package cl.imports.booking.dto;

import cl.imports.booking.domain.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long id, String bookingCode, LocalDate issueDate, LocalDate expirationDate,
        String currency, IncotermCode incotermCode, FreightMode freightMode,
        String originCountry, String destinationCountry, BigDecimal fobValue,
        BookingStatus status, LocalDateTime createdAt, Boolean active,
        SupplierResponse supplier, List<BookingItemResponse> items
) {
    public static BookingResponse from(BookingRequest b) {
        return new BookingResponse(
                b.getId(), b.getBookingCode(), b.getIssueDate(), b.getExpirationDate(),
                b.getCurrency(), b.getIncotermCode(), b.getFreightMode(),
                b.getOriginCountry(), b.getDestinationCountry(), b.getFobValue(),
                b.getStatus(), b.getCreatedAt(), b.getActive(),
                SupplierResponse.from(b.getSupplier()),
                b.getItems().stream().map(BookingItemResponse::from).toList()
        );
    }
}
