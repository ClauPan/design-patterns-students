package com.campushub.patterns.structural.composite;

import java.util.List;

final class AgendaActivity implements AgendaNode {
    private final long id;
    private final String title;
    private final String description;
    private final int minutes;

    AgendaActivity(long id, String title, String description, int minutes) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.minutes = minutes;
    }

    @Override public long id() { return id; }
    @Override public String title() { return title; }
    @Override public String description() { return description; }
    @Override public String describe() { return title + " (" + minutes + " min)"; }
    @Override public boolean group() { return false; }
    @Override public int durationMinutes() { return minutes; }
    @Override public int activityCount() { return 1; }
    @Override public List<AgendaNode> children() { return List.of(); }
}
