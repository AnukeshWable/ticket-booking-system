package com.ticketbooking.catalog.service;

import com.ticketbooking.catalog.dto.CreateVenueRequest;
import com.ticketbooking.catalog.dto.VenueResponse;
import com.ticketbooking.catalog.entity.Venue;
import com.ticketbooking.catalog.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueRepository venueRepository;

    @Transactional
    public VenueResponse create(CreateVenueRequest request) {
        Venue venue = new Venue(request.name().trim(), request.city().trim(),
                request.rowCount(), request.seatsPerRow());
        return VenueResponse.from(venueRepository.save(venue));
    }
}
