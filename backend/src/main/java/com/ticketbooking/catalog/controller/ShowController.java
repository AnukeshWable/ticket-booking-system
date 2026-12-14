package com.ticketbooking.catalog.controller;

import com.ticketbooking.catalog.dto.SeatResponse;
import com.ticketbooking.catalog.service.ShowService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
@Tag(name = "Shows")
public class ShowController {

    private final ShowService showService;

    @GetMapping("/{showId}/seats")
    public List<SeatResponse> getSeats(@PathVariable Long showId) {
        return showService.getSeats(showId);
    }
}
