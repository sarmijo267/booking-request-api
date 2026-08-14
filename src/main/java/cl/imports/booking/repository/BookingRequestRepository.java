package cl.imports.booking.repository;

import cl.imports.booking.domain.BookingRequest;
import cl.imports.booking.domain.BookingStatus;
import cl.imports.booking.domain.FreightMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRequestRepository
        extends JpaRepository<BookingRequest, Long> {

    @Query("""
        SELECT DISTINCT b
        FROM BookingRequest b
        JOIN FETCH b.supplier s
        LEFT JOIN FETCH b.items i
        WHERE b.active = true
          AND (:taxId IS NULL OR LOWER(s.taxId) = :taxId)
          AND (:status IS NULL OR b.status = :status)
          AND (:freightMode IS NULL OR b.freightMode = :freightMode)
          AND (:dateFrom IS NULL OR b.issueDate >= :dateFrom)
          AND (:dateTo IS NULL OR b.issueDate <= :dateTo)
          AND (:bookingCode IS NULL OR LOWER(b.bookingCode) = :bookingCode)
        ORDER BY b.id DESC
        """)
    List<BookingRequest> search(
            @Param("taxId") String taxId,
            @Param("status") BookingStatus status,
            @Param("freightMode") FreightMode freightMode,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            @Param("bookingCode") String bookingCode
    );

    @Query("""
        SELECT DISTINCT b
        FROM BookingRequest b
        JOIN FETCH b.supplier
        LEFT JOIN FETCH b.items
        WHERE b.id = :id
          AND b.active = true
        """)
    Optional<BookingRequest> findActiveByIdWithDetails(
            @Param("id") Long id
    );

    boolean existsByBookingCodeIgnoreCase(String bookingCode);
}