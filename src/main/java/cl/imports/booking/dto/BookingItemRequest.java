package cl.imports.booking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record BookingItemRequest(
                @NotBlank String sku,
                @NotBlank String description,
                @NotNull @Min(1) Integer quantity,
                @NotNull @DecimalMin(value = "0.01") BigDecimal unitPrice) {
}
