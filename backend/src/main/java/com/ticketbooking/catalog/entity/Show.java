package com.ticketbooking.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One performance of an {@link Event} at a {@link Venue} at a given time. */
@Entity
@Table(name = "shows", // "SHOW" is a reserved word in MySQL
        indexes = @Index(name = "idx_show_start_time", columnList = "start_time"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // LAZY: @ManyToOne defaults to EAGER, which silently loads the parent on every query.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false, precision = 10, scale = 2) // money: BigDecimal, never double
    private BigDecimal pricePerSeat;

    public Show(Event event, Venue venue, LocalDateTime startTime, BigDecimal pricePerSeat) {
        this.event = event;
        this.venue = venue;
        this.startTime = startTime;
        this.pricePerSeat = pricePerSeat;
    }
}
