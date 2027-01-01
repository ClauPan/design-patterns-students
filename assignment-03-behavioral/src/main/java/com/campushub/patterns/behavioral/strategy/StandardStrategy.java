package com.campushub.patterns.behavioral.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

@Component
public final class StandardStrategy implements PricingStrategy{
    private static final BigDecimal discount = BigDecimal.ZERO;

    @Override 
    public String code(){ 
        return "STANDARD"; 
    }

    @Override 
    public int priority(){ 
        return 4; 
    }

    @Override
    public boolean appliesTo(Context context){ 
        return true; 
    }

    @Override
    public BigDecimal price(BigDecimal publishedBase){
        return publishedBase.multiply(BigDecimal.ONE.subtract(discount)).setScale(2, RoundingMode.HALF_UP);
    }
}
