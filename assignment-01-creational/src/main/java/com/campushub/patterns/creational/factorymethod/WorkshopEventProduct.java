package com.campushub.patterns.creational.factorymethod;

public final class WorkshopEventProduct implements EventProduct {
    public static final String TRACK = "Hands-on lab";

    @Override
    public String track() { return TRACK; }
}