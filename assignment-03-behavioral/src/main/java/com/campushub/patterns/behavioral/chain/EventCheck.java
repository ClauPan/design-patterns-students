package com.campushub.patterns.behavioral.chain;

import com.campushub.domain.EventStatus;
import com.campushub.exception.CampusException;
import com.campushub.service.ReservationContext;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.LocalDateTime;

@Component
@Order(1)
public class EventCheck implements ReservationCheck {
    private final Clock clock;

    public EventCheck(Clock clock) { this.clock = clock; }

    @Override
    public void check(ReservationContext context) {
        var event = context.event();
        if (event.getStatus() != EventStatus.SCHEDULED || !event.getStartsAt().isAfter(LocalDateTime.now(clock))) {
            throw CampusException.rule(HttpStatus.CONFLICT, "EVENT_CLOSED", "eventId", "This event is closed for booking.");
        }
    }
}