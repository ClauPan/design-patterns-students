package com.campushub.patterns.behavioral.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

import com.campushub.domain.ParticipantCategory;

@Component
public final class StaffStrategy implements PricingStrategy{
    private static final BigDecimal discount = new BigDecimal("0.10");

    @Override 
    public String code(){ 
        return "STAFF"; 
    }

    @Override 
    public int priority(){ 
        return 3; 
    }

    @Override
    public boolean appliesTo(Context context){ 
        return context.category() == ParticipantCategory.STAFF; 
    }

    @Override
    public BigDecimal price(BigDecimal publishedBase){
        return publishedBase.multiply(BigDecimal.ONE.subtract(discount)).setScale(2, RoundingMode.HALF_UP);
    }
}
