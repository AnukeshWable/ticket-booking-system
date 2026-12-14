package com.ticketbooking.catalog.dto;

import com.ticketbooking.catalog.entity.Venue;

public record VenueResponse(Long id, String name, String city, int rowCount, int seatsPerRow, int totalSeats) {

    public static VenueResponse from(Venue venue) {
        return new VenueResponse(venue.getId(), venue.getName(), venue.getCity(),
                venue.getRowCount(), venue.getSeatsPerRow(), venue.totalSeats());
    }
}
