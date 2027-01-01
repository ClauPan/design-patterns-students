package com.campushub.patterns.behavioral.chain;

import com.campushub.domain.AddOn;
import com.campushub.domain.EventFormat;
import com.campushub.exception.CampusException;
import com.campushub.service.ReservationContext;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@Order(5)
public class AddonsCheck implements ReservationCheck {
    @Override
    public void check(ReservationContext context) {
        if (context.event().getFormat() == EventFormat.ONLINE && context.addons().contains(AddOn.CATERING)) {
            throw CampusException.rule(HttpStatus.UNPROCESSABLE_ENTITY, "CATERING_ONSITE_ONLY", "addons","Catering is available only for on-campus events.");
        }
    }
}