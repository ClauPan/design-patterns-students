package com.campushub.patterns.behavioral.observer;

import com.campushub.domain.Subscription;
import com.campushub.service.NotificationService;

/** The callback for one registration: it sends through A2's NotificationService, which picks the adapter. */
class SubscriberObserver implements EventObserver {
    private final NotificationService delivery;
    private final Subscription subscription;

    SubscriberObserver(NotificationService delivery, Subscription subscription) {
        this.delivery = delivery;
        this.subscription = subscription;
    }

    @Override
    public void onChange(EventChange change) {
        delivery.send(subscription.getEvent().getId(), subscription.getParticipant(), subscription.getChannel(),
                change.subject(), change.eventTitle() + ": " + change.detail());
    }
}