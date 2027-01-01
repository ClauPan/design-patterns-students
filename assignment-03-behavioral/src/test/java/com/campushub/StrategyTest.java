package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.campushub.domain.AddOn;
import com.campushub.domain.Event;
import com.campushub.domain.Participant;
import com.campushub.domain.ParticipantCategory;
import com.campushub.patterns.behavioral.strategy.EarlyBirdStrategy;
import com.campushub.patterns.behavioral.strategy.PricingStrategySelector;
import com.campushub.patterns.behavioral.strategy.StaffStrategy;
import com.campushub.patterns.behavioral.strategy.StandardStrategy;
import com.campushub.patterns.behavioral.strategy.StudentStrategy;
import com.campushub.patterns.behavioral.strategy.PricingStrategySelector.BaseQuote;
import com.campushub.patterns.structural.decorator.OptionalServices;

public class StrategyTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2032-04-04T10:00:00Z"), ZoneOffset.UTC);
    private final PricingStrategySelector selector = new PricingStrategySelector(
            List.of(new StandardStrategy(), new StaffStrategy(), new EarlyBirdStrategy(), new StudentStrategy()), CLOCK);

    private static final LocalDateTime SOON = LocalDateTime.of(2032, 4, 10, 9, 0);   // 6 days away
    private static final LocalDateTime EARLY = LocalDateTime.of(2032, 4, 18, 9, 0);  // 14 days away

    private BaseQuote quote(String base, ParticipantCategory category, LocalDateTime start) {
        Event event = mock(Event.class);
        Participant person = mock(Participant.class);
        when(event.getBasePrice()).thenReturn(new BigDecimal(base));
        when(event.getStartsAt()).thenReturn(start);
        when(person.getCategory()).thenReturn(category);
        return selector.price(event, person);
    }

    private void assertQuote(BaseQuote quote, String policy, String amount) {
        assertEquals(policy, quote.policy());
        assertEquals(amount, quote.amount().toPlainString());
    }

    @Test
    void eachPolicyAppliesItsOwnRate() {
        assertQuote(quote("100.00", ParticipantCategory.STUDENT, SOON), "STUDENT", "80.00");
        assertQuote(quote("100.00", ParticipantCategory.STAFF, SOON), "STAFF", "90.00");
        assertQuote(quote("100.00", ParticipantCategory.GUEST, SOON), "STANDARD", "100.00");
        assertQuote(quote("100.00", ParticipantCategory.GUEST, EARLY), "EARLY BIRD", "85.00");
    }

    @Test
    void fourteenDayBoundaryIsInclusive() {
        assertQuote(quote("100.00", ParticipantCategory.GUEST, EARLY), "EARLY BIRD", "85.00");
        assertQuote(quote("100.00", ParticipantCategory.GUEST, EARLY.minusDays(1)), "STANDARD", "100.00");
        // time of day does not matter, only the UTC calendar date
        assertQuote(quote("100.00", ParticipantCategory.GUEST, LocalDateTime.of(2032, 4, 18, 0, 5)),
                "EARLY BIRD", "85.00");
    }
    
     @Test
    void addOnsAreNotDiscounted() {
        BaseQuote base = quote("100.00", ParticipantCategory.STUDENT, EARLY);
        var total = new OptionalServices().price(base.amount(), Set.of(AddOn.CERTIFICATE, AddOn.CATERING)).total();
        assertEquals(0, new BigDecimal("95.00").compareTo(total));
    }
}
