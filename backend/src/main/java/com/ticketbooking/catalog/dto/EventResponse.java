package com.ticketbooking.catalog.dto;

import com.ticketbooking.catalog.entity.Event;
import com.ticketbooking.catalog.entity.EventCategory;

public record EventResponse(Long id, String title, String description, EventCategory category, int durationMinutes) {

    public static EventResponse from(Event event) {
        return new EventResponse(event.getId(), event.getTitle(), event.getDescription(),
                event.getCategory(), event.getDurationMinutes());
    }
}
