package com.campushub.patterns.behavioral.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

import com.campushub.domain.ParticipantCategory;

@Component
public final class StudentStrategy implements PricingStrategy{
    private static final BigDecimal discount = new BigDecimal("0.20");

    @Override 
    public String code(){ 
        return "STUDENT"; 
    }

    @Override 
    public int priority(){ 
        return 1; 
    }

    @Override
    public boolean appliesTo(Context context){ 
        return context.category() == ParticipantCategory.STUDENT; 
    }

    @Override
    public BigDecimal price(BigDecimal publishedBase){
        return publishedBase.multiply(BigDecimal.ONE.subtract(discount)).setScale(2, RoundingMode.HALF_UP);
    }
}
