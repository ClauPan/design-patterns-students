package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.campushub.domain.AgendaEntry;
import com.campushub.exception.CampusException;
import com.campushub.patterns.structural.composite.AgendaAssembler;
import com.campushub.patterns.structural.composite.AgendaNode;

public class CompositeTest {
    private final AgendaAssembler assembler = new AgendaAssembler();

    private static AgendaEntry row(long id, Long parentId, String title, Integer minutes) {
        AgendaEntry entry = new AgendaEntry(1, parentId, title, "", minutes);
        try {
            Field field = AgendaEntry.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(entry, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return entry;
    }

    @Test
    void twoLevelsOfGroupingAddUpAndKeepOrder() {
        AgendaNode root = assembler.assemble("Conference", List.of(
                row(1, null, "Keynote", 45),
                row(2, null, "Workshops", null),
                row(3, 2L, "Lab A", 35),
                row(4, 2L, "Lab B", 25),
                row(5, null, "Closing", 30)));
        assertEquals(0, root.id());
        assertEquals(135, root.durationMinutes());
        assertEquals(4, root.activityCount());
        List<String> titles = new ArrayList<>();
        for (AgendaNode child : root.children()) {
            titles.add(child.title());
        }
        assertEquals(List.of("Keynote", "Workshops", "Closing"), titles);
        assertEquals(60, root.children().get(1).durationMinutes());
        assertTrue(root.describe().contains("Lab B (25 min)"));
    }

    @Test
    void emptyAgendaAndEmptyGroupHaveZeroMinutesAndActivities() {
        AgendaNode empty = assembler.assemble("Empty", List.of());
        assertEquals(0, empty.durationMinutes());
        assertEquals(0, empty.activityCount());
        AgendaNode withEmptyGroup = assembler.assemble("T", List.of(row(1, null, "Block", null)));
        assertEquals(0, withEmptyGroup.activityCount());
        assertEquals(1, withEmptyGroup.children().size());
    }

    @Test
    void invalidParentsAreRejected() {
        try {
            assembler.assemble("T", List.of(row(1, 99L, "Orphan", 10)));
            fail("Expected CampusException");
        } catch (CampusException expected) {
            // orphan rejected, as required
        }
        try {
            assembler.assemble("T", List.of(row(1, null, "Leaf", 10), row(2, 1L, "Below leaf", 5)));
            fail("Expected CampusException");
        } catch (CampusException expected) {
            // row below a leaf rejected, as required
        }
    }
}
