package com.ticketbooking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.testcontainers.mysql.MySQLContainer;

/**
 * Smoke test: the whole Spring context starts against a throwaway MySQL container.
 * Needs Docker running.
 */
@SpringBootTest
@Import(TicketBookingApplicationTests.MySqlTestcontainer.class)
class TicketBookingApplicationTests {

    @TestConfiguration(proxyBeanMethods = false)
    static class MySqlTestcontainer {
        @Bean
        @ServiceConnection
        MySQLContainer mysqlContainer() {
            return new MySQLContainer("mysql:8.4");
        }
    }

    @Test
    void contextLoads() {
    }
}
