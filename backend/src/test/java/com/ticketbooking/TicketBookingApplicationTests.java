package com.ticketbooking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Smoke test: the whole Spring context (incl. the seeder) starts against a throwaway MySQL container. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TicketBookingApplicationTests {

    @Test
    void contextLoads() {
    }
}
