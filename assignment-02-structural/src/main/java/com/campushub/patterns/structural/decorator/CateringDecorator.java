package com.campushub.patterns.structural.decorator;

import java.math.BigDecimal;

import com.campushub.domain.AddOn;

public class CateringDecorator extends PriceDecorator{
    CateringDecorator(BookingPrice price) {
        super(price);
    }

    @Override
    protected String description() {
        return AddOn.CATERING.label();
    }

    @Override
    protected BigDecimal amount() {
        return new BigDecimal("10.00");
    }
}