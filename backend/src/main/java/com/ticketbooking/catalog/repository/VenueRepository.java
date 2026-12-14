package com.ticketbooking.catalog.repository;

import com.ticketbooking.catalog.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}
