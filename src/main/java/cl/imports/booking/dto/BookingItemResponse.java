package cl.imports.booking.dto;

import cl.imports.booking.domain.BookingItem;
import java.math.BigDecimal;

public record BookingItemResponse(
        Long id, String sku, String description, Integer quantity,
        BigDecimal unitPrice, BigDecimal totalAmount
) {
    public static BookingItemResponse from(BookingItem i) {
        return new BookingItemResponse(i.getId(), i.getSku(), i.getDescription(),
                i.getQuantity(), i.getUnitPrice(), i.getTotalAmount());
    }
}
