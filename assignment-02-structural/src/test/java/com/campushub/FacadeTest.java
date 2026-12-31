package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.http.HttpStatus;

import com.campushub.domain.AddOn;
import com.campushub.domain.Booking;
import com.campushub.domain.Channel;
import com.campushub.domain.Event;
import com.campushub.domain.Notification;
import com.campushub.domain.Participant;
import com.campushub.dto.BookingContracts.BookingRequest;
import com.campushub.dto.BookingContracts.PriceBreakdown;
import com.campushub.exception.CampusException;
import com.campushub.patterns.structural.facade.ReservationFacade;
import com.campushub.repository.EventRepository;
import com.campushub.repository.ParticipantRepository;
import com.campushub.service.BookingLedger;
import com.campushub.service.BookingPricingService;
import com.campushub.service.BookingValidation;
import com.campushub.service.NotificationService;
import com.campushub.service.ReservationContext;

public class FacadeTest {
    private final EventRepository events = mock(EventRepository.class);
    private final ParticipantRepository participants = mock(ParticipantRepository.class);
    private final BookingValidation validation = mock(BookingValidation.class);
    private final BookingPricingService pricing = mock(BookingPricingService.class);
    private final BookingLedger ledger = mock(BookingLedger.class);
    private final NotificationService notifications = mock(NotificationService.class);
    private final Clock clock = Clock.fixed(Instant.parse("2031-01-01T00:00:00Z"), ZoneOffset.UTC);
    private final ReservationFacade facade =
            new ReservationFacade(events, participants, validation, pricing, ledger, notifications, clock);

    private final Event event = mock(Event.class);
    private final Participant participant = mock(Participant.class);
    private final BookingRequest request = new BookingRequest(2L, 3L, Set.of(AddOn.CERTIFICATE), Channel.SMS);

    private void givenEventAndParticipantExist() {
        when(events.lockById(2L)).thenReturn(Optional.of(event));
        when(participants.findById(3L)).thenReturn(Optional.of(participant));
        when(event.getTitle()).thenReturn("Lab");
        when(event.getId()).thenReturn(2L);
        when(participant.getId()).thenReturn(3L);
    }

    @Test
    void reserveRunsLockValidatePriceNotifyRecordInThatOrder() {
        givenEventAndParticipantExist();
        when(pricing.quote(any(), any(), any())).thenReturn(
                new PriceBreakdown("STANDARD", BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, List.of(), new BigDecimal("15.00")));
        when(notifications.send(any(), any(), any(), anyString(), anyString())).thenReturn(
                new Notification(2L, "Ababa", Channel.SMS, "s", "m", "sms-1", clock.instant()));
        Booking saved = mock(Booking.class);
        when(saved.getId()).thenReturn(1L);
        when(saved.getEvent()).thenReturn(event);
        when(saved.getParticipant()).thenReturn(participant);
        when(saved.getAddons()).thenReturn(Set.of(AddOn.CERTIFICATE));
        when(saved.getTotal()).thenReturn(new BigDecimal("15.00"));
        when(saved.getChannel()).thenReturn(Channel.SMS);
        when(saved.getConfirmationReference()).thenReturn("sms-1");
        when(ledger.record(any(Booking.class))).thenReturn(saved);

        var view = facade.reserve(request);

        assertEquals("sms-1", view.confirmationReference());
        assertEquals(new BigDecimal("15.00"), view.total());

        InOrder order = inOrder(events, validation, pricing, notifications, ledger);
        order.verify(events).lockById(2L);
        order.verify(validation).validate(any(ReservationContext.class));
        order.verify(pricing).quote(any(), any(), any());
        order.verify(notifications).send(any(), any(), any(), anyString(), anyString());
        order.verify(ledger).record(any(Booking.class));
    }

    @Test
    void rejectedRequestStoresAndSendsNothing() {
        givenEventAndParticipantExist();
        doThrow(CampusException.rule(HttpStatus.CONFLICT, "ALREADY_BOOKED", "participantId", "x"))
                .when(validation).validate(any(ReservationContext.class));

        try {
            facade.reserve(request);
            fail("Expected CampusException");
        } catch (CampusException ex) {
            assertEquals(HttpStatus.CONFLICT, ex.status());
        }

        verifyNoInteractions(notifications, ledger);
        org.mockito.Mockito.verify(pricing, never()).quote(any(), any(), any());
    }
}
