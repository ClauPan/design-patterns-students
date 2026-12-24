package com.campushub.patterns.creational.factorymethod;

public final class HackathonEventProduct implements EventProduct {
    public static final String TRACK = "Team challenge";

    @Override
    public String track() { return TRACK; }
}