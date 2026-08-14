package cl.imports.booking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateBookingRequest(
                @NotNull LocalDate issueDate,
                @NotNull LocalDate expirationDate,
                @NotNull @DecimalMin("0.00") BigDecimal fobValue,
                @NotBlank String currency) {
}
