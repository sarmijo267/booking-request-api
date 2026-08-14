package cl.imports.booking.service;

import cl.imports.booking.domain.*;
import cl.imports.booking.dto.*;
import cl.imports.booking.exception.BusinessException;
import cl.imports.booking.repository.BookingRequestRepository;
import cl.imports.booking.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class BookingRequestServiceImplTest {

    @Mock BookingRequestRepository bookingRepository;
    @Mock SupplierRepository supplierRepository;

    @InjectMocks BookingRequestServiceImpl service;

    private Supplier supplier;

    @BeforeEach
    void setUp() {
        supplier = Supplier.builder()
                .id(1L).name("Supplier").taxId("76.123.456-7")
                .country("Chile").address("Santiago").contactEmail("a@a.cl")
                .build();
    }

    @Test
    void shouldCalculateItemTotalOnCreate() {
        CreateBookingRequest request = new CreateBookingRequest(
                "BK-1", LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31),
                "USD", IncotermCode.FOB, FreightMode.SEA, "China", "Chile",
                new BigDecimal("1000"), "76.123.456-7",
                List.of(new BookingItemRequest("SKU-1", "Product", 3, new BigDecimal("10.50")))
        );

        when(bookingRepository.existsByBookingCodeIgnoreCase("BK-1")).thenReturn(false);
        when(supplierRepository.findByTaxId("76.123.456-7")).thenReturn(Optional.of(supplier));
        when(bookingRepository.save(any(BookingRequest.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        BookingResponse response = service.create(request);

        assertEquals(new BigDecimal("31.50"), response.items().get(0).totalAmount());
        assertEquals(BookingStatus.DRAFT, response.status());
        verify(bookingRepository).save(any(BookingRequest.class));
    }

    @Test
    void shouldRejectInvalidDates() {
        CreateBookingRequest request = new CreateBookingRequest(
                "BK-2", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 8, 1),
                "USD", IncotermCode.FOB, FreightMode.AIR, "China", "Chile",
                BigDecimal.TEN, "76.123.456-7",
                List.of(new BookingItemRequest("SKU-1", "Product", 1, BigDecimal.TEN))
        );

        assertThrows(BusinessException.class, () -> service.create(request));
        verifyNoInteractions(supplierRepository);
    }

    @Test
    void shouldAllowDraftToConfirmed() {
        BookingRequest booking = booking(1L, BookingStatus.DRAFT);
        when(bookingRepository.findActiveByIdWithDetails(1L)).thenReturn(Optional.of(booking));

        BookingResponse response = service.changeStatus(1L, BookingStatus.CONFIRMED);

        assertEquals(BookingStatus.CONFIRMED, response.status());
    }

    @Test
    void shouldAllowDraftToCancelled() {
        BookingRequest booking = booking(1L, BookingStatus.DRAFT);
        when(bookingRepository.findActiveByIdWithDetails(1L)).thenReturn(Optional.of(booking));

        BookingResponse response = service.changeStatus(1L, BookingStatus.CANCELLED);

        assertEquals(BookingStatus.CANCELLED, response.status());
    }

    @Test
    void shouldAllowConfirmedToCancelled() {
        BookingRequest booking = booking(1L, BookingStatus.CONFIRMED);
        when(bookingRepository.findActiveByIdWithDetails(1L)).thenReturn(Optional.of(booking));

        BookingResponse response = service.changeStatus(1L, BookingStatus.CANCELLED);

        assertEquals(BookingStatus.CANCELLED, response.status());
    }

    @Test
    void shouldRejectTransitionFromCancelled() {
        BookingRequest booking = booking(1L, BookingStatus.CANCELLED);
        when(bookingRepository.findActiveByIdWithDetails(1L)).thenReturn(Optional.of(booking));

        assertThrows(BusinessException.class,
                () -> service.changeStatus(1L, BookingStatus.DRAFT));
    }

    @Test
    void shouldRejectUpdateWhenConfirmed() {
        BookingRequest booking = booking(1L, BookingStatus.CONFIRMED);
        when(bookingRepository.findActiveByIdWithDetails(1L)).thenReturn(Optional.of(booking));

        UpdateBookingRequest request = new UpdateBookingRequest(
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 9, 1),
                BigDecimal.TEN, "USD");

        assertThrows(BusinessException.class, () -> service.update(1L, request));
    }

    private BookingRequest booking(Long id, BookingStatus status) {
        return BookingRequest.builder()
                .id(id).bookingCode("BK-" + id)
                .issueDate(LocalDate.of(2026, 8, 1))
                .expirationDate(LocalDate.of(2026, 9, 1))
                .currency("USD")
                .incotermCode(IncotermCode.FOB)
                .freightMode(FreightMode.SEA)
                .originCountry("China").destinationCountry("Chile")
                .fobValue(BigDecimal.TEN).status(status)
                .active(true).supplier(supplier)
                .items(new java.util.ArrayList<>())
                .build();
    }
}
