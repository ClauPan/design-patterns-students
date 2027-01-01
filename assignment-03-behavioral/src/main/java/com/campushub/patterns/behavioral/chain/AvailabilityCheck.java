package com.campushub.patterns.behavioral.chain;

import com.campushub.exception.CampusException;
import com.campushub.repository.BookingRepository;
import com.campushub.service.ReservationContext;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** Rule 4: capacity remains. */
@Component
@Order(4)
public class AvailabilityCheck implements ReservationCheck {
    private final BookingRepository bookings;

    public AvailabilityCheck(BookingRepository bookings) { this.bookings = bookings; }

    @Override
    public void check(ReservationContext context) {
        var event = context.event();
        if (bookings.countByEventId(event.getId()) >= event.getCapacity()) {
            throw CampusException.rule(HttpStatus.CONFLICT, "EVENT_FULL", "eventId", "No seats are available.");
        }
    }
}