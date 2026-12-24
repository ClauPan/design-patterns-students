package com.campushub.patterns.creational.abstractfactory;

import org.springframework.stereotype.Component;

import com.campushub.domain.EventFormat;
import com.campushub.domain.ResourceFamily;

@Component
public class PhysicalResourceFactory implements ResourceFactory{
    private static final EventFormat format = EventFormat.PHYSICAL;
    private static final String venue = "Campus room";
    private static final String attendance = "On-site check-in desk";
    private static final String materials = "Printed welcome pack";

    @Override
    public EventFormat format() {
        return format;
    }
    @Override
    public ResourceFamily.Venue createVenue() {
        return new ResourceFamily.Venue(format, venue);
    }
    @Override
    public ResourceFamily.Attendance createAttendance() {
        return new ResourceFamily.Attendance(format, attendance);
    }
        @Override
    public ResourceFamily.Materials createMaterials() {
        return new ResourceFamily.Materials(format, materials);
    }
}
