package com.ticketbooking.catalog.repository;

import com.ticketbooking.TestcontainersConfiguration;
import com.ticketbooking.catalog.entity.Event;
import com.ticketbooking.catalog.entity.EventCategory;
import com.ticketbooking.catalog.entity.Show;
import com.ticketbooking.catalog.entity.Venue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs the real search JPQL against real MySQL (Testcontainers), not H2: LIKE/lower() and
 * date semantics differ between databases, so an in-memory DB could pass while MySQL fails.
 * Each test runs in a transaction that is rolled back afterwards.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) // keep the container, don't swap in H2
@Import(TestcontainersConfiguration.class)
class EventRepositoryTest {

    private static final LocalDate DAY = LocalDate.now().plusDays(10);
    private static final PageRequest BY_TITLE = PageRequest.of(0, 10, Sort.by("title").and(Sort.by("id")));

    @Autowired EventRepository eventRepository;
    @Autowired VenueRepository venueRepository;
    @Autowired ShowRepository showRepository;

    @BeforeEach
    void setUp() {
        Venue mumbai = venueRepository.save(new Venue("Grand Arena", "Mumbai", 5, 5));
        Venue pune = venueRepository.save(new Venue("City Lights", "Pune", 5, 5));

        Event indieRock = event("Indie Rock Night");
        Event rockLegends = event("Rock Legends Live");
        Event standUp = event("Stand-up Saturday");
        event("Midnight Echoes"); // no shows at all

        show(indieRock, mumbai, DAY, 19);
        show(indieRock, mumbai, DAY.plusDays(1), 19); // 2nd Mumbai show: must not duplicate the event
        show(rockLegends, pune, DAY, 20);
        show(standUp, mumbai, DAY.plusDays(2), 21);
    }

    @Test
    void titleSearchIsCaseInsensitivePartialMatch() {
        assertThat(titles(search("ROCK", null, null))).containsExactly("Indie Rock Night", "Rock Legends Live");
    }

    @Test
    void cityFilterReturnsEachEventOnceEvenWithSeveralMatchingShows() {
        Page<Event> result = search(null, "mumbai", null);

        assertThat(titles(result)).containsExactly("Indie Rock Night", "Stand-up Saturday");
        assertThat(result.getTotalElements()).isEqualTo(2); // count query agrees with content
    }

    @Test
    void dateFilterMatchesShowsOnThatCalendarDay() {
        assertThat(titles(search(null, null, DAY))).containsExactly("Indie Rock Night", "Rock Legends Live");
        assertThat(titles(search(null, null, DAY.plusDays(2)))).containsExactly("Stand-up Saturday");
        assertThat(search(null, null, DAY.minusDays(1))).isEmpty();
    }

    @Test
    void cityAndDateMustMatchTheSameShow() {
        // Indie Rock has a Mumbai show on DAY and on DAY+1; Rock Legends is Pune on DAY.
        assertThat(titles(search("rock", "Pune", DAY))).containsExactly("Rock Legends Live");
        assertThat(search("indie", "Pune", DAY)).isEmpty();
    }

    @Test
    void noFiltersReturnsAllEventsIncludingOnesWithoutShows() {
        assertThat(titles(search(null, null, null)))
                .containsExactly("Indie Rock Night", "Midnight Echoes", "Rock Legends Live", "Stand-up Saturday");
    }

    @Test
    void paginationReturnsRequestedSliceAndTotals() {
        Page<Event> page1 = eventRepository.search(null, null, null, null,
                PageRequest.of(1, 3, Sort.by("title").and(Sort.by("id"))));

        assertThat(titles(page1)).containsExactly("Stand-up Saturday");
        assertThat(page1.getTotalElements()).isEqualTo(4);
        assertThat(page1.getTotalPages()).isEqualTo(2);
        assertThat(page1.isLast()).isTrue();
    }

    private Page<Event> search(String q, String city, LocalDate date) {
        return eventRepository.search(q, city,
                date == null ? null : date.atStartOfDay(),
                date == null ? null : date.plusDays(1).atStartOfDay(),
                BY_TITLE);
    }

    private Event event(String title) {
        return eventRepository.save(new Event(title, null, EventCategory.CONCERT, 120));
    }

    private void show(Event event, Venue venue, LocalDate date, int hour) {
        showRepository.save(new Show(event, venue, date.atTime(hour, 0), new BigDecimal("300.00")));
    }

    private static java.util.List<String> titles(Page<Event> page) {
        return page.map(Event::getTitle).getContent();
    }
}
