package com.ticketbooking.catalog.repository;

import com.ticketbooking.catalog.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Every filter is optional (null = ignore). City/date filter on the event's shows through an
     * EXISTS subquery rather than a JOIN, so an event with 3 matching shows still appears once
     * and the page counts stay correct.
     */
    String SEARCH_FILTER = """
            where (:q is null or lower(e.title) like lower(concat('%', :q, '%')))
              and ((:city is null and :from is null) or exists (
                    select 1 from Show s
                    where s.event = e
                      and (:city is null or lower(s.venue.city) = lower(:city))
                      and (:from is null or (s.startTime >= :from and s.startTime < :to))))
            """;

    @Query(value = "select e from Event e " + SEARCH_FILTER,
            countQuery = "select count(e) from Event e " + SEARCH_FILTER)
    Page<Event> search(@Param("q") String q,
                       @Param("city") String city,
                       @Param("from") LocalDateTime from,
                       @Param("to") LocalDateTime to,
                       Pageable pageable);
}
