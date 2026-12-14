package com.ticketbooking.catalog.controller;

import com.ticketbooking.catalog.dto.CreateShowRequest;
import com.ticketbooking.catalog.dto.CreateVenueRequest;
import com.ticketbooking.catalog.dto.EventRequest;
import com.ticketbooking.catalog.dto.EventResponse;
import com.ticketbooking.catalog.dto.ShowResponse;
import com.ticketbooking.catalog.dto.VenueResponse;
import com.ticketbooking.catalog.service.EventService;
import com.ticketbooking.catalog.service.ShowService;
import com.ticketbooking.catalog.service.VenueService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Admin catalog management. Open for now; restricted to ADMIN in Phase 2. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin: catalog")
public class AdminCatalogController {

    private final VenueService venueService;
    private final EventService eventService;
    private final ShowService showService;

    @PostMapping("/venues")
    @ResponseStatus(HttpStatus.CREATED)
    public VenueResponse createVenue(@Valid @RequestBody CreateVenueRequest request) {
        return venueService.create(request);
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse createEvent(@Valid @RequestBody EventRequest request) {
        return eventService.create(request);
    }

    @PutMapping("/events/{id}")
    public EventResponse updateEvent(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return eventService.update(id, request);
    }

    @PostMapping("/shows")
    @ResponseStatus(HttpStatus.CREATED)
    public ShowResponse createShow(@Valid @RequestBody CreateShowRequest request) {
        return showService.create(request);
    }
}
