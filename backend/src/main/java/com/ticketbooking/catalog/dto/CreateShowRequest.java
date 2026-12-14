package com.ticketbooking.catalog.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateShowRequest(
        @NotNull Long eventId,
        @NotNull Long venueId,
        @NotNull @Future LocalDateTime startTime,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal pricePerSeat
) {
}
