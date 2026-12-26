package com.campushub.patterns.structural.composite;

import java.util.List;
import java.util.stream.Collectors;

final class AgendaGroup implements AgendaNode {
    private final long id;
    private final String title;
    private final String description;
    private final List<AgendaNode> children;

    AgendaGroup(long id, String title, String description, List<AgendaNode> children) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.children = List.copyOf(children);
    }

    @Override public long id() { return id; }
    @Override public String title() { return title; }
    @Override public String description() { return description; }
    @Override public boolean group() { return true; }
    @Override public List<AgendaNode> children() { return children; }

    @Override
    public int durationMinutes() {
        return children.stream().mapToInt(AgendaNode::durationMinutes).sum();
    }


    @Override
    public int activityCount() {
        return children.stream().mapToInt(AgendaNode::activityCount).sum();
    }

    @Override
    public String describe() {
        String inside = children.stream().map(AgendaNode::describe).collect(Collectors.joining("; "));
        return title + " (" + durationMinutes() + " min, " + activityCount() + " activities)"
                + (inside.isEmpty() ? "" : ": " + inside);
    }
}
