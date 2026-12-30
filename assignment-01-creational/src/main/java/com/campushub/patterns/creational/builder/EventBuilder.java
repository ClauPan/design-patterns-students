package com.campushub.patterns.creational.builder;

import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.exception.CampusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class EventBuilder {
    private static final int MIN_CAPACITY = 1;
    private static final int MAX_CAPACITY = 10_000;
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private final EventType type;
    private final EventFormat format;
    private final String title;
    private final String organizer;
    private final LocalDateTime startsAt;
    private final int capacity;
    private BigDecimal basePrice;
    private String location;
    private String description;
    private List<String> tags;

    public EventBuilder(EventType type, EventFormat format, String title, String organizer,
                        LocalDateTime startsAt, int capacity) {
        this.type = type;
        this.format = format;
        this.title = title;
        this.organizer = organizer;
        this.startsAt = startsAt;
        this.capacity = capacity;
    }

    public EventBuilder price(BigDecimal value) { basePrice = value; return this; }
    public EventBuilder location(String value) { location = value; return this; }
    public EventBuilder description(String value) { description = value; return this; }
    public EventBuilder tags(List<String> value) {
        // Snapshot the incoming collection as part of A1-BU-01.
        if(value == null){
            tags = null;
        }else{
            tags = new ArrayList<>(value);
        }
        
        return this;
    }

    public EventConfig build() {
        // Optional naming idea (not a requirement): "EventDraftBuilder".
        // Optional naming idea (not a requirement): "normalizeEventDraft".
        // Optional naming idea (not a requirement): "freezeEditionSettings".
        // Earlier design notes used "draftMetadata".
        // Earlier design notes used "edition setup handshake".
        // TODO [A1-BU-01] Build a validated configuration, never a partially valid JPA entity.
        // Keep required fields required and apply the documented currency, location and tag defaults.
        // Criteria: validate non-HTTP callers too, and make earlier configurations immune to later
        // changes to the builder or input collection. Why should validation happen at the boundary?
        //throw CampusException.incomplete("A1-BU-01");

        checkMandatory();
        return new EventConfig(type, format, text("title", title, 120), text("organizer", organizer, 100), startsAt, capacity, resolvePrice(), resolveLocation(), resolveDescription(), resolveTags());
    }

    private void checkMandatory() {
        if (type == null) throw CampusException.invalid("type", "An event type is required");
        if (format == null) throw CampusException.invalid("format", "An event format is required");
        if (startsAt == null) throw CampusException.invalid("startsAt", "A start date and time is required");
        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY) {
            throw CampusException.invalid("capacity", "Capacity must be from " + MIN_CAPACITY + " to " + MAX_CAPACITY);
        }
    }

    private BigDecimal resolvePrice() {
        BigDecimal price = basePrice;
        if (price == null) { 
            price = BigDecimal.ZERO;
        }
        boolean outOfRange = price.signum() < 0 || price.compareTo(MAX_PRICE) > 0;
        boolean decimal = price.stripTrailingZeros().scale() > 2;
        if (outOfRange || decimal) throw CampusException.invalid("basePrice", "Price must be between 0 and "+ MAX_PRICE+" with max 2 decimals.");
        return price.setScale(2);
    }

    private String resolveLocation() {
        if (location == null || location.isBlank()) {
            if (format == EventFormat.ONLINE){
                return "Virtual campus";
            } else { return "Main campus";}
        }
        return text("location", location, 150);
    }
    private String resolveDescription() {
        String value = description;
        if (value == null) {
            value = "";
        }
        if (value.length() > 1000) throw CampusException.invalid("description", "Description is limited to 1000 characters");
        return value;
    }
    private List<String> resolveTags() {
        Set<String> unique = new LinkedHashSet<>();
        if (tags != null) {
            for (String tag : tags) {
                unique.add(text("tags", tag, 32));
            }
        }
        if (unique.size() > 8) throw CampusException.invalid("tags", "At most eight tags are allowed");
        return List.copyOf(unique);
    }
    private static String text(String field, String value, int max) {
        String clean = "";
        if (value != null){
            clean = value.strip();
        }
        if (clean.isEmpty()) throw CampusException.invalid(field, "Value for " + field + " must not be blank");
        if (clean.length() > max) throw CampusException.invalid(field, "Value for " + field + " is limited to " + max + " characters");
        return clean;
    }
}
