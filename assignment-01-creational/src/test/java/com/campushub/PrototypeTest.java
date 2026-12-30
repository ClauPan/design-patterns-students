package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.campushub.domain.Event;
import com.campushub.repository.EventRepository;

@SpringBootTest
@Transactional
public class PrototypeTest {
    @Autowired EventRepository events;

    private Event source() { return events.findAllByOrderByIdAsc().getFirst(); }

        @Test
    void addingTagToCopyLeavesOriginalUnchanged() {
        Event original = source();
        var before = original.getTags();
        Event copy = original.copyEdition("x");
        copy.addTag("Extra");
        assertEquals(before, original.getTags());
        assertEquals(before.size() + 1, copy.getTags().size());
    }

    @Test
    void savingCopyCreatesDistinctRow() {
        Event original = source();
        long count = events.count();
        Event saved = events.saveAndFlush(original.copyEdition("Saved copy"));
        assertNotNull(saved.getId());
        assertNotEquals(original.getId(), saved.getId());
        assertEquals(count + 1, events.count());
    }
}
