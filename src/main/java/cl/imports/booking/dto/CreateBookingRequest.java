package cl.imports.booking.dto;

import cl.imports.booking.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateBookingRequest(
                @NotBlank String bookingCode,
                @NotNull LocalDate issueDate,
                @NotNull LocalDate expirationDate,
                @NotBlank String currency,
                @NotNull IncotermCode incotermCode,
                @NotNull FreightMode freightMode,
                @NotBlank String originCountry,
                @NotBlank String destinationCountry,
                @NotNull @DecimalMin(value = "0.00") BigDecimal fobValue,
                @NotBlank String taxId,
                @NotEmpty List<@Valid BookingItemRequest> items) {
}
