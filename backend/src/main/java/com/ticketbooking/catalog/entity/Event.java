package com.ticketbooking.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** What is being performed (a movie, concert...). Where and when it happens is a {@link Show}. */
@Entity
@Table(name = "events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING) // store "CONCERT", not 1: reordering the enum can't corrupt data
    @Column(nullable = false, length = 20)
    private EventCategory category;

    @Column(nullable = false)
    private int durationMinutes;

    public Event(String title, String description, EventCategory category, int durationMinutes) {
        updateDetails(title, description, category, durationMinutes);
    }

    public void updateDetails(String title, String description, EventCategory category, int durationMinutes) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.durationMinutes = durationMinutes;
    }
}
