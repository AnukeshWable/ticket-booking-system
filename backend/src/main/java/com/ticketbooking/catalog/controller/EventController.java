package com.ticketbooking.catalog.controller;

import com.ticketbooking.catalog.dto.EventResponse;
import com.ticketbooking.catalog.dto.ShowResponse;
import com.ticketbooking.catalog.service.EventService;
import com.ticketbooking.catalog.service.ShowService;
import com.ticketbooking.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Public browsing. Constraint annotations on @RequestParam are checked by Spring MVC's built-in
 * method validation (no @Validated needed) and surface as HandlerMethodValidationException → 400.
 */
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Events")
public class EventController {

    private final EventService eventService;
    private final ShowService showService;

    @GetMapping
    public PageResponse<EventResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        return eventService.search(q, city, date, page, size);
    }

    @GetMapping("/{eventId}")
    public EventResponse getById(@PathVariable Long eventId) {
        return eventService.getById(eventId);
    }

    @GetMapping("/{eventId}/shows")
    public List<ShowResponse> listShows(@PathVariable Long eventId) {
        return showService.listUpcomingByEvent(eventId);
    }
}
