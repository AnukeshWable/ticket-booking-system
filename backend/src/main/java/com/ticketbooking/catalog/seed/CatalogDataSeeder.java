package com.ticketbooking.catalog.seed;

import com.ticketbooking.catalog.dto.CreateShowRequest;
import com.ticketbooking.catalog.dto.CreateVenueRequest;
import com.ticketbooking.catalog.dto.EventRequest;
import com.ticketbooking.catalog.dto.EventResponse;
import com.ticketbooking.catalog.dto.VenueResponse;
import com.ticketbooking.catalog.entity.EventCategory;
import com.ticketbooking.catalog.repository.VenueRepository;
import com.ticketbooking.catalog.service.EventService;
import com.ticketbooking.catalog.service.ShowService;
import com.ticketbooking.catalog.service.VenueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Demo data for local runs: 2 venues, 4 events, 5 upcoming shows (relative to today, so they never go stale).
 * Goes through the services so seats are generated exactly like a real admin request.
 * Runs only on an empty catalog; disable with app.seed.enabled=false.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class CatalogDataSeeder implements ApplicationRunner {

    private final VenueRepository venueRepository;
    private final VenueService venueService;
    private final EventService eventService;
    private final ShowService showService;

    @Override
    public void run(ApplicationArguments args) {
        if (venueRepository.count() > 0) {
            log.info("Catalog already has data, skipping seed");
            return;
        }

        VenueResponse arena = venueService.create(new CreateVenueRequest("Grand Arena", "Mumbai", 8, 12));
        VenueResponse theatre = venueService.create(new CreateVenueRequest("City Lights Theatre", "Pune", 6, 10));

        EventResponse movie = eventService.create(new EventRequest("Midnight Echoes",
                "A sci-fi thriller about a signal from deep space.", EventCategory.MOVIE, 150));
        EventResponse concert = eventService.create(new EventRequest("Indie Rock Night",
                "Three local bands, one loud evening.", EventCategory.CONCERT, 180));
        EventResponse comedy = eventService.create(new EventRequest("Stand-up Saturday",
                "An evening of fresh stand-up comedy.", EventCategory.COMEDY, 90));
        EventResponse play = eventService.create(new EventRequest("The Last Monsoon",
                "A family drama set in a coastal town.", EventCategory.THEATRE, 120));

        LocalDate today = LocalDate.now();
        createShow(movie, arena, today.plusDays(1), 18, "250.00");
        createShow(movie, theatre, today.plusDays(2), 21, "220.00");
        createShow(concert, arena, today.plusDays(3), 19, "799.00");
        createShow(comedy, theatre, today.plusDays(4), 20, "399.00");
        createShow(play, theatre, today.plusDays(5), 19, "450.00");

        log.info("Seeded catalog: 2 venues, 4 events, 5 shows");
    }

    private void createShow(EventResponse event, VenueResponse venue, LocalDate date, int hour, String price) {
        showService.create(new CreateShowRequest(event.id(), venue.id(),
                date.atTime(hour, 0), new BigDecimal(price)));
    }
}
