package cl.imports.booking.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "booking_requests", indexes = {
        @Index(name = "idx_booking_code", columnList = "booking_code"),
        @Index(name = "idx_booking_issue_date", columnList = "issue_date"),
        @Index(name = "idx_booking_status", columnList = "status"),
        @Index(name = "idx_booking_freight_mode", columnList = "freight_mode")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_code", nullable = false, unique = true)
    private String bookingCode;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    @Column(nullable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "incoterm_code", nullable = false)
    private IncotermCode incotermCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "freight_mode", nullable = false)
    private FreightMode freightMode;

    @Column(name = "origin_country", nullable = false)
    private String originCountry;

    @Column(name = "destination_country", nullable = false)
    private String destinationCountry;

    @Column(name = "fob_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal fobValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Boolean active;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @OneToMany(mappedBy = "bookingRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<BookingItem> items = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (createdAt == null)
            createdAt = LocalDateTime.now();
        if (active == null)
            active = true;
        if (status == null)
            status = BookingStatus.DRAFT;
    }

    public void addItem(BookingItem item) {
        items.add(item);
        item.setBookingRequest(this);
    }
}
