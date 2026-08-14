package cl.imports.booking.dto;

import cl.imports.booking.domain.Supplier;

public record SupplierResponse(
        Long id, String name, String taxId, String country, String address, String contactEmail
) {
    public static SupplierResponse from(Supplier s) {
        return new SupplierResponse(s.getId(), s.getName(), s.getTaxId(), s.getCountry(),
                s.getAddress(), s.getContactEmail());
    }
}
