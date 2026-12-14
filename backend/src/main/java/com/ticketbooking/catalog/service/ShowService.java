package com.ticketbooking.catalog.service;

import com.ticketbooking.catalog.dto.CreateShowRequest;
import com.ticketbooking.catalog.dto.SeatResponse;
import com.ticketbooking.catalog.dto.ShowResponse;
import com.ticketbooking.catalog.entity.Event;
import com.ticketbooking.catalog.entity.Show;
import com.ticketbooking.catalog.entity.ShowSeat;
import com.ticketbooking.catalog.entity.Venue;
import com.ticketbooking.catalog.repository.EventRepository;
import com.ticketbooking.catalog.repository.ShowRepository;
import com.ticketbooking.catalog.repository.ShowSeatRepository;
import com.ticketbooking.catalog.repository.VenueRepository;
import com.ticketbooking.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowService {

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;

    /** Upcoming shows of an event, each with its venue. */
    public List<ShowResponse> listUpcomingByEvent(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event", eventId);
        }
        return showRepository.findUpcomingByEventIdWithVenue(eventId, LocalDateTime.now())
                .stream()
                .map(ShowResponse::from) // venue already fetched: no extra query per show
                .toList();
    }

    /** All seats of a show for the seat map, in A1, A2 ... order. */
    public List<SeatResponse> getSeats(Long showId) {
        if (!showRepository.existsById(showId)) {
            throw new ResourceNotFoundException("Show", showId);
        }
        return showSeatRepository.findByShowIdOrderByRowLabelAscSeatNumberAsc(showId)
                .stream()
                .map(SeatResponse::from)
                .toList();
    }

    /** Creates the show and its full seat inventory in one transaction: either all seats exist or none. */
    @Transactional
    public ShowResponse create(CreateShowRequest request) {
        Event event = eventRepository.findById(request.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event", request.eventId()));
        Venue venue = venueRepository.findById(request.venueId())
                .orElseThrow(() -> new ResourceNotFoundException("Venue", request.venueId()));

        Show show = showRepository.save(new Show(event, venue, request.startTime(), request.pricePerSeat()));
        showSeatRepository.saveAll(generateSeats(show, venue));
        return ShowResponse.from(show);
    }

    /** Venue grid → seats A1..A{n}, B1..B{n}, ... */
    private List<ShowSeat> generateSeats(Show show, Venue venue) {
        List<ShowSeat> seats = new ArrayList<>(venue.totalSeats());
        for (int row = 0; row < venue.getRowCount(); row++) {
            String rowLabel = String.valueOf((char) ('A' + row));
            for (int number = 1; number <= venue.getSeatsPerRow(); number++) {
                seats.add(new ShowSeat(show, rowLabel, number));
            }
        }
        return seats;
    }
}
