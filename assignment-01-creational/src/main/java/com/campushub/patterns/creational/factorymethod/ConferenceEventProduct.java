package com.campushub.patterns.creational.factorymethod;

public final class ConferenceEventProduct implements EventProduct {
    public static final String TRACK = "Talks and panels";

    @Override
    public String track() { return TRACK; }
}