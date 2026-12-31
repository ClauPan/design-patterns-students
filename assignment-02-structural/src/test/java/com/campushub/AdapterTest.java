package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.campushub.domain.Channel;
import com.campushub.patterns.structural.adapter.EmailAdapter;
import com.campushub.patterns.structural.adapter.NotificationPort.DeliveryReceipt;
import com.campushub.patterns.structural.adapter.NotificationPort.Notice;
import com.campushub.patterns.structural.adapter.SimulatedEmailProvider;
import com.campushub.patterns.structural.adapter.SimulatedEmailProvider.EmailDraft;
import com.campushub.patterns.structural.adapter.SimulatedEmailProvider.EmailTicket;
import com.campushub.patterns.structural.adapter.SimulatedSmsProvider;
import com.campushub.patterns.structural.adapter.SmsAdapter;

public class AdapterTest {
        private final Notice notice = new Notice("ababa@campus.edu", "+40777777777", "Confirmed", "See you there");

    @Test
    void emailAdapterPassesInboxSubjectAndBodyAndReturnsTicketId() {
        SimulatedEmailProvider provider = mock(SimulatedEmailProvider.class);
        when(provider.submit(new EmailDraft("ababa@campus.edu", "Confirmed", "See you there")))
                .thenReturn(new EmailTicket("mail-7"));
        DeliveryReceipt receipt = new EmailAdapter(provider).deliver(notice);
        assertEquals(new DeliveryReceipt(Channel.EMAIL, "mail-7"), receipt);
    }

    @Test
    void smsAdapterSendsToPhoneWithSubjectInText() {
        SimulatedSmsProvider provider = mock(SimulatedSmsProvider.class);
        when(provider.push("+40777777777", "Confirmed: See you there")).thenReturn(42L);
        DeliveryReceipt receipt = new SmsAdapter(provider).deliver(notice);
        verify(provider).push("+40777777777", "Confirmed: See you there");
        assertEquals(new DeliveryReceipt(Channel.SMS, "sms-42"), receipt);
    }
}
