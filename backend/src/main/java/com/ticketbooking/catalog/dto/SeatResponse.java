package com.ticketbooking.catalog.dto;

import com.ticketbooking.catalog.entity.SeatStatus;
import com.ticketbooking.catalog.entity.ShowSeat;

public record SeatResponse(Long id, String rowLabel, int seatNumber, SeatStatus status) {

    public static SeatResponse from(ShowSeat seat) {
        return new SeatResponse(seat.getId(), seat.getRowLabel(), seat.getSeatNumber(), seat.getStatus());
    }
}
