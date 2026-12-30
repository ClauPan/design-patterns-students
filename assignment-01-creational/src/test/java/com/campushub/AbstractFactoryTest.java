package com.campushub;

import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.campushub.domain.EventFormat;
import com.campushub.domain.ResourceFamily;
import com.campushub.patterns.creational.abstractfactory.OnlineResourceFactory;
import com.campushub.patterns.creational.abstractfactory.ResourceFactories;
import com.campushub.patterns.creational.abstractfactory.ResourceFactory;

public class AbstractFactoryTest {

    @Test
    void accidentallyMixedFamilyIsCaught() {

        ResourceFactory mixed = new OnlineResourceFactory() {
            @Override public ResourceFamily.Attendance createAttendance() {
                return new ResourceFamily.Attendance(EventFormat.PHYSICAL, "On-site check-in desk");
            }
        };
        try {
            mixed.createFamily();
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {}
        try {
            new ResourceFactories(List.of(mixed)).resourcesFor(EventFormat.ONLINE);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {}
    }
}
