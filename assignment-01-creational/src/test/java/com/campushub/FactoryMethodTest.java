package com.campushub;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.campushub.domain.EventType;
import com.campushub.patterns.creational.factorymethod.ConferenceEventCreator;
import com.campushub.patterns.creational.factorymethod.EventCreator;
import com.campushub.patterns.creational.factorymethod.EventCreators;
import com.campushub.patterns.creational.factorymethod.EventProduct;
import com.campushub.patterns.creational.factorymethod.HackathonEventCreator;
import com.campushub.patterns.creational.factorymethod.WorkshopEventCreator;

public class FactoryMethodTest {
        private final EventCreators registry = new EventCreators(List.of(new WorkshopEventCreator(), new ConferenceEventCreator(), new HackathonEventCreator()));

    @ParameterizedTest
    @CsvSource({"WORKSHOP,Hands-on lab", "CONFERENCE,Talks and panels", "HACKATHON,Team challenge"})
    void eachTypeProducesItsTrack(EventType type, String track) {
        assertEquals(track, registry.require(type).previewTrack());
    }

        @Test
    void newCreatorIsPickedUpWithoutChangingTheRegistry() {
        EventCreator custom = new EventCreator() {
            @Override public EventType type() { return EventType.HACKATHON; }
            @Override protected EventProduct createProduct() {
                return new EventProduct() {
                    @Override public String track() { return "Custom track"; }
                };
            }
        };
        assertEquals("Custom track", new EventCreators(List.of(custom)).require(EventType.HACKATHON).previewTrack());
    }
}
