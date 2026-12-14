package com.ticketbooking.catalog.dto;

import com.ticketbooking.catalog.entity.EventCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Used for both create (POST) and full update (PUT). */
public record EventRequest(
        @NotBlank @Size(max = 150) String title,
        @Size(max = 2000) String description,
        @NotNull EventCategory category,
        @NotNull @Min(1) @Max(600) Integer durationMinutes
) {
}
