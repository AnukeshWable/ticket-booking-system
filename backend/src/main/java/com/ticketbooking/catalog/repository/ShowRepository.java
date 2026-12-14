package com.ticketbooking.catalog.repository;

import com.ticketbooking.catalog.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {

    /**
     * JOIN FETCH loads each show's venue in the same SQL statement. A plain derived query here
     * caused N+1: 1 select for shows + 1 select per venue when ShowResponse read venue name/city.
     */
    @Query("""
            select s from Show s
            join fetch s.venue
            where s.event.id = :eventId and s.startTime > :now
            order by s.startTime
            """)
    List<Show> findUpcomingByEventIdWithVenue(@Param("eventId") Long eventId, @Param("now") LocalDateTime now);
}
