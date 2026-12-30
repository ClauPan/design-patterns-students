package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.exception.CampusException;
import com.campushub.patterns.creational.builder.EventBuilder;

public class BuilderTest {
    private static final LocalDateTime START = LocalDateTime.of(2031, 1, 12, 9, 0);

    private static EventBuilder online(int capacity) {
        return new EventBuilder(EventType.WORKSHOP, EventFormat.ONLINE, " Intro ", "Society", START, capacity);
    }

    @Test
    void successfulBuildAppliesDefaults() {
        EventConfig c = online(30).build();
        assertEquals("Intro", c.title());
        assertEquals(0, c.basePrice().compareTo(BigDecimal.ZERO));
        assertEquals("0.00", c.basePrice().toString());
        assertEquals("Virtual campus", c.location());
        assertEquals("", c.description());
        assertEquals(List.of(), c.tags());
    }

     @Test
    void invalidBuildsAreRejectedWith400() {
        for (EventBuilder b : List.of(
                online(0), online(10_001),
                new EventBuilder(EventType.WORKSHOP, EventFormat.ONLINE, "  ", "O", START, 5),
                new EventBuilder(EventType.WORKSHOP, EventFormat.ONLINE, "T", null, START, 5),
                new EventBuilder(null, EventFormat.ONLINE, "T", "O", START, 5),
                new EventBuilder(EventType.WORKSHOP, EventFormat.ONLINE, "T", "O", null, 5),
                online(5).price(new BigDecimal("1.005")),
                online(5).price(new BigDecimal("-1")),
                online(5).tags(List.of("a", "b", "c", "d", "e", "f", "g", "h", "i")))) {
            try {
                b.build();
                fail("Expected CampusException");
            } catch (CampusException ex) {
                assertEquals(HttpStatus.BAD_REQUEST, ex.status());
            }
        }
    }

    @Test
    void configIsImmuneToLaterChangesOfInputsAndBuilder() {
        List<String> tags = new ArrayList<>(List.of("Java"));
        EventBuilder builder = online(5).tags(tags);
        tags.add("mutated");
        EventConfig first = builder.build();
        builder.tags(List.of("Other")).location("Elsewhere");
        EventConfig second = builder.build();
        assertEquals(List.of("Java"), first.tags());
        assertEquals("Virtual campus", first.location());
        assertEquals(List.of("Other"), second.tags());
        try {
            first.tags().add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {}
    }
}
