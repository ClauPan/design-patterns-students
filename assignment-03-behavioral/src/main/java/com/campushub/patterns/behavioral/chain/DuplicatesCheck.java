package com.campushub.patterns.behavioral.chain;

import com.campushub.exception.CampusException;
import com.campushub.repository.BookingRepository;
import com.campushub.service.ReservationContext;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class DuplicatesCheck implements ReservationCheck {
    private final BookingRepository bookings;

    public DuplicatesCheck(BookingRepository bookings) { this.bookings = bookings; }

    @Override
    public void check(ReservationContext context) {
        long eventId = context.event().getId();
        long participantId = context.participant().getId();
        if (bookings.existsByEventIdAndParticipantId(eventId, participantId)) {
            throw CampusException.rule(HttpStatus.CONFLICT, "ALREADY_BOOKED", "participantId","This participant already holds a reservation.");
        }
    }
}