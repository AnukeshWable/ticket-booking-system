package com.ticketbooking.catalog.controller;

import com.ticketbooking.catalog.dto.EventResponse;
import com.ticketbooking.catalog.entity.EventCategory;
import com.ticketbooking.catalog.service.EventService;
import com.ticketbooking.catalog.service.ShowService;
import com.ticketbooking.catalog.service.VenueService;
import com.ticketbooking.common.dto.PageResponse;
import com.ticketbooking.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer slice: controllers + GlobalExceptionHandler + validation + JSON, with services mocked.
 * No database, no full context, so it runs in about a second.
 */
@WebMvcTest(controllers = {EventController.class, AdminCatalogController.class})
class CatalogControllerTest {

    @Autowired MockMvc mockMvc;

    @MockitoBean EventService eventService;
    @MockitoBean ShowService showService;
    @MockitoBean VenueService venueService;

    @Test
    void searchPassesParsedFiltersToServiceAndReturnsPage() throws Exception {
        given(eventService.search("rock", "Mumbai", LocalDate.of(2027, 1, 10), 0, 10))
                .willReturn(new PageResponse<>(
                        List.of(new EventResponse(1L, "Indie Rock Night", null, EventCategory.CONCERT, 180)),
                        0, 10, 1, 1, true));

        mockMvc.perform(get("/api/events").param("q", "rock").param("city", "Mumbai").param("date", "2027-01-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Indie Rock Night"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void unknownEventReturns404ProblemDetail() throws Exception {
        given(eventService.getById(99L)).willThrow(new ResourceNotFoundException("Event", 99L));

        mockMvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Event 99 not found"));
    }

    @Test
    void pageSizeAboveLimitIsRejectedBeforeReachingService() throws Exception {
        mockMvc.perform(get("/api/events").param("size", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.size").value("must be less than or equal to 50"));

        verifyNoInteractions(eventService);
    }

    @Test
    void malformedDateReturns400() throws Exception {
        mockMvc.perform(get("/api/events").param("date", "tomorrow"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidVenueReturns400WithEveryFieldError() throws Exception {
        String body = """
                {"name": "", "city": "Pune", "rowCount": 30, "seatsPerRow": 0}
                """;

        mockMvc.perform(post("/api/admin/venues").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("must not be blank"))
                .andExpect(jsonPath("$.errors.rowCount").value("must be less than or equal to 26"))
                .andExpect(jsonPath("$.errors.seatsPerRow").value("must be greater than or equal to 1"));

        verifyNoInteractions(venueService);
    }

    @Test
    void unknownCategoryReturns400() throws Exception {
        String body = """
                {"title": "X", "category": "OPERA", "durationMinutes": 100}
                """;

        mockMvc.perform(post("/api/admin/events").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
