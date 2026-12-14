package com.ticketbooking.catalog.dto;

import com.ticketbooking.catalog.entity.Show;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Flattened view of a show. The caller must have the venue loaded (JOIN FETCH or same transaction). */
public record ShowResponse(Long id, Long eventId, Long venueId, String venueName, String city,
                           LocalDateTime startTime, BigDecimal pricePerSeat, int totalSeats) {

    public static ShowResponse from(Show show) {
        var venue = show.getVenue();
        return new ShowResponse(show.getId(), show.getEvent().getId(), venue.getId(), venue.getName(),
                venue.getCity(), show.getStartTime(), show.getPricePerSeat(), venue.totalSeats());
    }
}
