package com.ticketbooking.catalog.service;

import com.ticketbooking.catalog.dto.EventRequest;
import com.ticketbooking.catalog.dto.EventResponse;
import com.ticketbooking.catalog.entity.Event;
import com.ticketbooking.catalog.repository.EventRepository;
import com.ticketbooking.common.dto.PageResponse;
import com.ticketbooking.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // default for the class; write methods override it
public class EventService {

    private final EventRepository eventRepository;

    public EventResponse getById(Long id) {
        return eventRepository.findById(id)
                .map(EventResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
    }

    /**
     * Sorted by title, then id as a tie-breaker: without a unique sort key, rows with equal titles
     * can swap places between page requests and show up twice (or never).
     */
    public PageResponse<EventResponse> search(String q, String city, LocalDate date, int page, int size) {
        LocalDateTime from = date == null ? null : date.atStartOfDay();
        LocalDateTime to = date == null ? null : date.plusDays(1).atStartOfDay();
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").and(Sort.by("id")));

        Page<Event> events = eventRepository.search(blankToNull(q), blankToNull(city), from, to, pageable);
        return PageResponse.from(events.map(EventResponse::from));
    }

    private static String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    @Transactional
    public EventResponse create(EventRequest request) {
        Event event = new Event(request.title().trim(), request.description(),
                request.category(), request.durationMinutes());
        return EventResponse.from(eventRepository.save(event));
    }

    /** No save() call needed: the entity is managed, so dirty checking flushes the changes on commit. */
    @Transactional
    public EventResponse update(Long id, EventRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
        event.updateDetails(request.title().trim(), request.description(),
                request.category(), request.durationMinutes());
        return EventResponse.from(event);
    }
}
