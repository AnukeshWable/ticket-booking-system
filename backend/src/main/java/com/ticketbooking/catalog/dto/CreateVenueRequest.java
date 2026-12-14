package com.ticketbooking.catalog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateVenueRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 60) String city,
        @NotNull @Min(1) @Max(26) Integer rowCount,      // rows are labelled A–Z
        @NotNull @Min(1) @Max(50) Integer seatsPerRow
) {
}
