package com.ticketbooking.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** A venue with a simple rectangular seat grid: rowCount × seatsPerRow. */
@Entity
@Table(name = "venues", indexes = @Index(name = "idx_venue_city", columnList = "city"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA needs a no-arg constructor; nobody else should use it
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "city", nullable = false, length = 60)
    private String city;

    /** "ROWS" is a reserved word in MySQL 8, so the column can't be called "rows". */
    @Column(name = "row_count", nullable = false)
    private int rowCount;

    @Column(nullable = false)
    private int seatsPerRow;

    public Venue(String name, String city, int rowCount, int seatsPerRow) {
        this.name = name;
        this.city = city;
        this.rowCount = rowCount;
        this.seatsPerRow = seatsPerRow;
    }

    public int totalSeats() {
        return rowCount * seatsPerRow;
    }
}
