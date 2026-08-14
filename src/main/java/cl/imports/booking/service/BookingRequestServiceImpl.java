package cl.imports.booking.service;

import cl.imports.booking.domain.*;
import cl.imports.booking.dto.*;
import cl.imports.booking.exception.*;
import cl.imports.booking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingRequestServiceImpl implements BookingRequestService {

    private final BookingRequestRepository bookingRepository;
    private final SupplierRepository supplierRepository;

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> search(String taxId, BookingStatus status, FreightMode freightMode,
                                        LocalDate dateFrom, LocalDate dateTo, String bookingCode) {
        if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) {
            throw new BusinessException("dateFrom must be less than or equal to dateTo");
        }
        return bookingRepository.search(taxId, status, freightMode, dateFrom, dateTo, bookingCode)
                .stream().map(BookingResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse findById(Long id) {
        return BookingResponse.from(getActiveBooking(id));
    }

    @Override
    public BookingResponse create(CreateBookingRequest request) {
        validateDates(request.issueDate(), request.expirationDate());

        if (bookingRepository.existsByBookingCodeIgnoreCase(request.bookingCode())) {
            throw new BusinessException("bookingCode already exists: " + request.bookingCode());
        }

        Supplier supplier = supplierRepository.findByTaxId(request.taxId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supplier not found for taxId: " + request.taxId()));

        BookingRequest booking = BookingRequest.builder()
                .bookingCode(request.bookingCode())
                .issueDate(request.issueDate())
                .expirationDate(request.expirationDate())
                .currency(request.currency())
                .incotermCode(request.incotermCode())
                .freightMode(request.freightMode())
                .originCountry(request.originCountry())
                .destinationCountry(request.destinationCountry())
                .fobValue(request.fobValue())
                .status(BookingStatus.DRAFT)
                .active(true)
                .supplier(supplier)
                .build();

        request.items().forEach(itemRequest -> {
            BookingItem item = BookingItem.builder()
                    .sku(itemRequest.sku())
                    .description(itemRequest.description())
                    .quantity(itemRequest.quantity())
                    .unitPrice(itemRequest.unitPrice())
                    .totalAmount(itemRequest.unitPrice()
                            .multiply(java.math.BigDecimal.valueOf(itemRequest.quantity())))
                    .build();
            booking.addItem(item);
        });

        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Override
    public BookingResponse update(Long id, UpdateBookingRequest request) {
        BookingRequest booking = getActiveBooking(id);

        if (booking.getStatus() != BookingStatus.DRAFT) {
            throw new BusinessException("Only DRAFT bookings can be updated");
        }

        validateDates(request.issueDate(), request.expirationDate());

        booking.setIssueDate(request.issueDate());
        booking.setExpirationDate(request.expirationDate());
        booking.setFobValue(request.fobValue());
        booking.setCurrency(request.currency());

        return BookingResponse.from(booking);
    }

    @Override
    public BookingResponse changeStatus(Long id, BookingStatus newStatus) {
        BookingRequest booking = getActiveBooking(id);
        BookingStatus current = booking.getStatus();

        if (!isValidTransition(current, newStatus)) {
            throw new BusinessException(
                    "Invalid status transition: " + current + " -> " + newStatus);
        }

        booking.setStatus(newStatus);
        return BookingResponse.from(booking);
    }

    @Override
    public void softDelete(Long id) {
        BookingRequest booking = getActiveBooking(id);

        if (booking.getStatus() != BookingStatus.DRAFT &&
                booking.getStatus() != BookingStatus.CANCELLED) {
            throw new BusinessException(
                    "Only DRAFT or CANCELLED bookings can be deleted");
        }

        booking.setActive(false);
    }

    private BookingRequest getActiveBooking(Long id) {
        return bookingRepository.findActiveByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking request not found: " + id));
    }

    private void validateDates(LocalDate issueDate, LocalDate expirationDate) {
        if (issueDate.isAfter(expirationDate)) {
            throw new BusinessException(
                    "issueDate must be less than or equal to expirationDate");
        }
    }

    boolean isValidTransition(BookingStatus current, BookingStatus target) {
        return (current == BookingStatus.DRAFT &&
                    (target == BookingStatus.CONFIRMED || target == BookingStatus.CANCELLED))
                || (current == BookingStatus.CONFIRMED &&
                    target == BookingStatus.CANCELLED);
    }
}
