package com.ticketbooking.catalog.repository;

import com.ticketbooking.catalog.entity.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    /** Seat map order: A1, A2, ... B1, ... (row labels are single letters, so string order is fine). */
    List<ShowSeat> findByShowIdOrderByRowLabelAscSeatNumberAsc(Long showId);
}
