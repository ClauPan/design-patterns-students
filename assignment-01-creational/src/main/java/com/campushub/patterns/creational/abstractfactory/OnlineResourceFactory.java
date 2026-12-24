package com.campushub.patterns.creational.abstractfactory;

import org.springframework.stereotype.Component;

import com.campushub.domain.EventFormat;
import com.campushub.domain.ResourceFamily;

@Component
public class OnlineResourceFactory implements ResourceFactory{
    private static final EventFormat format = EventFormat.ONLINE;
    private static final String venue = "Virtual meeting room";
    private static final String attendance = "Online chekc-in";
    private static final String materials = "Digital materials";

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
