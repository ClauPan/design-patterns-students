package com.campushub.patterns.behavioral.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

@Component
public final class EarlyBirdStrategy implements PricingStrategy{
    private static final BigDecimal discount = new BigDecimal("0.15");

    @Override
    public String code() {
        return "EARLY BIRD";
    }

    @Override public int priority(){
        return 2;
    }

    @Override
    public boolean appliesTo(Context context){
        return ChronoUnit.DAYS.between(context.bookedOn(), context.eventDay()) >= 14;
    }

    @Override
    public BigDecimal price(BigDecimal base){
        return base.multiply(BigDecimal.ONE.subtract(discount)).setScale(2, RoundingMode.HALF_UP);
    }
    
}
