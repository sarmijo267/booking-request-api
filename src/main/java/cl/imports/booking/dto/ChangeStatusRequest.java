package cl.imports.booking.dto;

import cl.imports.booking.domain.BookingStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(@NotNull BookingStatus status) {}
