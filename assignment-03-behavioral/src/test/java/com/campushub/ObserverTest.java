package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.campushub.domain.Channel;
import com.campushub.domain.Event;
import com.campushub.domain.Participant;
import com.campushub.domain.Subscription;
import com.campushub.patterns.behavioral.observer.EventChange;
import com.campushub.patterns.behavioral.observer.EventChange.Kind;
import com.campushub.patterns.behavioral.observer.SubscriptionSubject;
import com.campushub.repository.SubscriptionRepository;
import com.campushub.service.NotificationService;

public class ObserverTest {
    private final SubscriptionRepository repo = mock(SubscriptionRepository.class);
    private final NotificationService delivery = mock(NotificationService.class);
    private final SubscriptionSubject subject = new SubscriptionSubject(repo, delivery);

    private final Event event = mock(Event.class);
    private final Participant noor = mock(Participant.class);

    private Subscription registration(Event e, Participant p, Channel c) {
        Subscription s = mock(Subscription.class);
        when(s.getEvent()).thenReturn(e);
        when(s.getParticipant()).thenReturn(p);
        when(s.getChannel()).thenReturn(c);
        return s;
    }

    @Test
    void unsubscribeRemovesOnlyThatRegistrationAndLaterPublishSkipsIt() {
        when(event.getId()).thenReturn(3L);
        when(noor.getId()).thenReturn(7L);
        Subscription sms = registration(event, noor, Channel.SMS);
        when(repo.findByEventIdAndParticipantIdAndChannel(3L, 7L, Channel.SMS)).thenReturn(Optional.of(sms));

        subject.unsubscribe(event, noor, Channel.SMS);
        verify(repo).delete(sms);
        verify(repo, never()).deleteAll();

        when(repo.findByEventIdOrderByIdAsc(3L)).thenReturn(List.of());
        assertEquals(0, subject.publish(new EventChange(3L, "Hackathon", Kind.CANCELLED, "x")));
        verifyNoInteractions(delivery);
    }
}
