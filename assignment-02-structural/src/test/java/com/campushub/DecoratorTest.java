package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.campushub.domain.AddOn;
import com.campushub.patterns.structural.decorator.OptionalServices;

public class DecoratorTest {
    private final OptionalServices services = new OptionalServices();
    private final BigDecimal base = new BigDecimal("40.00");

    private void assertTotal(String expected, Set<AddOn> selected) {
        assertEquals(0, new BigDecimal(expected).compareTo(services.price(base, selected).total()));
    }

    @Test
    void emptySelectionKeepsBasePriceAndHasNoLines() {
        assertTotal("40.00", Set.of());
        assertEquals(List.of(), services.price(base, Set.of()).addons());
    }

    @Test
    void stackedServicesAddEachAmountOnce() {
        assertTotal("48.00", Set.of(AddOn.CERTIFICATE, AddOn.MATERIALS));
        assertTotal("58.00", EnumSet.allOf(AddOn.class));
    }
}
