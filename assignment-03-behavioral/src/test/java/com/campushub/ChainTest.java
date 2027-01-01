package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.campushub.domain.AddOn;
import com.campushub.domain.Event;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventStatus;
import com.campushub.domain.Participant;
import com.campushub.exception.CampusException;
import com.campushub.patterns.behavioral.chain.*;
import com.campushub.repository.BookingRepository;
import com.campushub.service.BookingValidation;
import com.campushub.service.ReservationContext;

public class ChainTest {
        private final Clock clock = Clock.fixed(Instant.parse("2032-04-04T10:00:00Z"), ZoneOffset.UTC);
    private final BookingRepository bookings = mock(BookingRepository.class);
    private final Event event = mock(Event.class);
    private final Participant person = mock(Participant.class);

    private BookingValidation chain() {
        return new BookingValidation(List.of(new EventCheck(clock), new ParticipationCheck(),
                new DuplicatesCheck(bookings), new AvailabilityCheck(bookings), new AddonsCheck()));
    }

    private void validRequest() {
        when(event.getId()).thenReturn(1L);
        when(person.getId()).thenReturn(3L);
        when(event.getStatus()).thenReturn(EventStatus.SCHEDULED);
        when(event.getStartsAt()).thenReturn(LocalDateTime.of(2032, 6, 1, 9, 0));
        when(event.getFormat()).thenReturn(EventFormat.PHYSICAL);
        when(event.getCapacity()).thenReturn(10);
        when(person.isEligible()).thenReturn(true);
    }

    private String codeOf(Set<AddOn> addons) {
        try {
            chain().validate(new ReservationContext(event, person, addons));
            fail("Expected CampusException");
        } catch (CampusException ex) {
            return ex.code();
        }
        return null;
    }

        @Test
    void firstFailureWinsWhenSeveralRulesFail() {
        validRequest();
        when(person.isEligible()).thenReturn(false);
        when(bookings.countByEventId(1L)).thenReturn(10L);
        assertEquals("NOT_ELIGIBLE", codeOf(Set.of()));
    }

    @Test
    void laterHandlersAreNotCalledAfterRejection() {
        validRequest();
        when(person.isEligible()).thenReturn(false);
        codeOf(Set.of());
        verifyNoInteractions(bookings);
    }
}
